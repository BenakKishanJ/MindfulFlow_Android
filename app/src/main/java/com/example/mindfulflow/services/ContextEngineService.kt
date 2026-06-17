package com.example.mindfulflow.services

import android.Manifest
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.example.mindfulflow.AlertType
import com.example.mindfulflow.AppCategory
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.MainActivity
import com.example.mindfulflow.OcularHealthStatus
import com.example.mindfulflow.PostureStatus
import com.example.mindfulflow.R
import com.example.mindfulflow.detection.MergedCameraAnalyzer
import com.example.mindfulflow.engine.FusedPostureReading
import com.example.mindfulflow.engine.PostureFusionEngine
import com.example.mindfulflow.repository.AppCategoryRepository
import com.example.mindfulflow.repository.PostureHistoryRepository
import com.example.mindfulflow.repository.PostureSnapshot
import com.example.mindfulflow.repository.ThresholdMinutes
import com.example.mindfulflow.sensors.ImuTiltSensor
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class ContextEngineService : LifecycleService() {

    private lateinit var usageStatsManager: android.app.usage.UsageStatsManager
    private lateinit var appCategoryRepo: AppCategoryRepository
    private lateinit var powerManager: PowerManager
    private lateinit var wakeLock: PowerManager.WakeLock

    private var trackingJob: Job? = null
    private var blinkJob: Job? = null
    
    private var distractionStartTime = 0L
    private var totalDistractionTimeMinutes = 0L

    // Analytics variables
    private var lastBlinkCheckTime = 0L
    private val distractionCheckInterval = 2 * 60 * 1000L // 2 minutes in ms
    private val normalCheckInterval = 5 * 60 * 1000L // 5 minutes in ms

    // Posture detection components
    private lateinit var imuTiltSensor: ImuTiltSensor
    private lateinit var postureFusionEngine: PostureFusionEngine
    private var isPostureEnabled = false
    private lateinit var postureHistoryRepo: PostureHistoryRepository

    // Hourly snapshot tracking
    private var lastPostureSnapshotTime = 0L
    private val postureSnapshotInterval = 60 * 60 * 1000L // 1 hour in ms

    // Threshold alert state
    private var thresholdMinutes = ThresholdMinutes(distractionMinutes = 30, totalMinutes = 180)
    private var quietHoursStart = 22
    private var quietHoursEnd = 7
    private var nudgeCap = 20
    private var dailyNudgeCount = 0
    private var lastNudgeDate = ""
    private var lastThresholdAlertTime = 0L

    // Posture alert state
    private var lastPostureAlertTime = 0L
    private var postureAlertThresholdMinutes = 10
    private var postureQuietHoursStart = 22
    private var postureQuietHoursEnd = 7

    // Posture exercise suggestion state
    private var lastPostureExerciseSuggestionTime = 0L

    override fun onCreate() {
        super.onCreate()
        usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager
        appCategoryRepo = AppCategoryRepository(this, FirebaseFirestore.getInstance())
        powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        
        // Acquire a partial wake lock to keep CPU running during tracking
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MindfulFlow:ContextEngineLock")
        wakeLock.acquire(10*60*1000L /*10 minutes timeout*/)

        // Initialize posture detection components
        imuTiltSensor = ImuTiltSensor(this)
        postureFusionEngine = PostureFusionEngine()
        postureHistoryRepo = PostureHistoryRepository(this, FirebaseFirestore.getInstance())

        // Read posture enabled state from DataStore
        lifecycleScope.launch {
            isPostureEnabled = appCategoryRepo.isPostureEnabled().first()
            Log.d("ContextEngine", "Posture enabled: $isPostureEnabled")
        }

        // Initialize total distraction time from DataStore
        lifecycleScope.launch {
            appCategoryRepo.getDistractionTime().collect { time ->
                totalDistractionTimeMinutes = time
                InterventionManager.updateDistractionTime(time.toInt())
            }
        }

        // Observe threshold configuration reactively and sync to InterventionManager
        lifecycleScope.launch {
            appCategoryRepo.getThresholdMinutes().collect { thresholds ->
                thresholdMinutes = thresholds
                InterventionManager.updateThreshold(thresholds.distractionMinutes)
                InterventionManager.updateTotalScreenTime(thresholds.totalMinutes)
                Log.d("ContextEngine", "Thresholds updated: distraction=${thresholds.distractionMinutes}, total=${thresholds.totalMinutes}")
            }
        }

        lifecycleScope.launch {
            appCategoryRepo.getQuietHours().collect { (start, end) ->
                quietHoursStart = start
                quietHoursEnd = end
            }
        }

        lifecycleScope.launch {
            appCategoryRepo.getNudgeCap().collect { cap ->
                nudgeCap = cap
            }
        }

        // Load posture alert configuration
        lifecycleScope.launch {
            postureAlertThresholdMinutes = appCategoryRepo.getPostureAlertThresholdMinutes().first()
            val (start, end) = appCategoryRepo.getPostureQuietHours().first()
            postureQuietHoursStart = start
            postureQuietHoursEnd = end
            Log.d("ContextEngine", "Posture alert threshold: ${postureAlertThresholdMinutes}min, Quiet: $postureQuietHoursStart-$postureQuietHoursEnd")
        }
        
        // Create threshold alert notification channel
        createThresholdAlertChannel()

        // Create posture alert notification channel
        createPostureAlertChannel()

        startForeground(1, createNotification())
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        super.onStartCommand(intent, flags, startId)
        startTracking()
        return START_STICKY
    }

    private fun startTracking() {
        if (trackingJob != null) return

        trackingJob = lifecycleScope.launch(Dispatchers.IO) {
            while (true) {
                try {
                    // 1. Get Foreground App
                    val usageEvents = usageStatsManager.queryEvents(
                        System.currentTimeMillis() - 10000, // Look back 10 seconds
                        System.currentTimeMillis()
                    )
                    val event = android.app.usage.UsageEvents.Event()
                    var currentPackageName = ""
                    
                    while (usageEvents.hasNextEvent()) {
                        usageEvents.getNextEvent(event)
                        if (event.eventType == android.app.usage.UsageEvents.Event.MOVE_TO_FOREGROUND) {
                            currentPackageName = event.packageName
                        }
                    }
                    
                    // If no recent foreground event, try to get last known active app
                    if (currentPackageName.isEmpty()) {
                        // Simplified fallback
                        delay(5000)
                        continue
                    }

                    // 2. Check Category (Default to Utility if not found)
                    val categoryStr = appCategoryRepo.getCategoryBlocking(currentPackageName)
                    val category = AppCategory.valueOf(categoryStr)

                    // Get app display name
                    val appName = try {
                        val appInfo = packageManager.getApplicationInfo(currentPackageName, 0)
                        packageManager.getApplicationLabel(appInfo).toString()
                    } catch (e: Exception) {
                        currentPackageName
                    }

                    // 3. Update Intervention Manager with current app
                    InterventionManager.updateAppState(category)
                    InterventionManager.updateCurrentApp(currentPackageName, appName)

                    // 4. Handle Distraction Timer
                    if (category == AppCategory.DISTRACTION) {
                        if (distractionStartTime == 0L) {
                            distractionStartTime = System.currentTimeMillis()
                            InterventionManager.updateCurrentAppTime(0)
                        } else {
                            val now = System.currentTimeMillis()
                            val elapsedMillis = now - distractionStartTime
                            
                            // Update current app time every minute
                            val currentAppMinutes = (elapsedMillis / 60000).toInt()
                            InterventionManager.updateCurrentAppTime(currentAppMinutes)
                            
                            if (elapsedMillis >= 60000L) { // 1 minute
                                val minutes = elapsedMillis / 60000
                                totalDistractionTimeMinutes += minutes
                                distractionStartTime = now
                                InterventionManager.updateDistractionTime(totalDistractionTimeMinutes.toInt())
                                lifecycleScope.launch { appCategoryRepo.saveDistractionTime(totalDistractionTimeMinutes) }
                            }
                        }
                    } else {
                        // If we were tracking distraction, save the accumulated partial time
                        if (distractionStartTime != 0L) {
                            val now = System.currentTimeMillis()
                            val elapsedMillis = now - distractionStartTime
                            val minutes = elapsedMillis / 60000
                            if (minutes > 0) {
                                totalDistractionTimeMinutes += minutes
                                InterventionManager.updateDistractionTime(totalDistractionTimeMinutes.toInt())
                                lifecycleScope.launch { appCategoryRepo.saveDistractionTime(totalDistractionTimeMinutes) }
                            }
                            distractionStartTime = 0L
                        }
                        // Reset current app time when not in distraction app
                        InterventionManager.resetCurrentAppTime()
                    }

                    // 5. Check threshold alerts
                    checkThresholdAlerts(category)

                    // 6. Check posture alerts
                    checkPostureAlerts()

                    // 7. Save hourly posture snapshot to Firestore
                    saveHourlyPostureSnapshot()

                    // 8. Check posture exercise suggestions
                    checkPostureExerciseSuggestions()

                    // 8. Trigger Blink Analysis Logic
                    val now = System.currentTimeMillis()
                    val interval = if (category == AppCategory.DISTRACTION) distractionCheckInterval else normalCheckInterval
                    
                    if (now - lastBlinkCheckTime > interval) {
                        // Temporarily set lastBlinkCheckTime to avoid immediate re-triggering while analysis runs
                        lastBlinkCheckTime = now 
                        analyzeBlinksAndPosture()
                    }

                    // 9. Check for rescan request from bubble
                    if (InterventionManager.rescanRequested.value) {
                        Log.d("ContextEngine", "Rescan requested from bubble")
                        analyzeBlinksAndPosture()
                        InterventionManager.clearRescanRequest()
                    }

                } catch (e: Exception) {
                    Log.e("ContextEngine", "Error in tracking loop", e)
                }
                
                delay(5000) // Poll every 5 seconds
            }
        }
    }

    // --- Threshold Alert Logic ---
    
    private fun checkThresholdAlerts(currentCategory: AppCategory) {
        // Skip if threshold hasn't been loaded yet
        if (thresholdMinutes.distractionMinutes == 0) {
            Log.d("ContextEngine", "Threshold check: skipped - threshold not loaded yet")
            return
        }
        
        // Only trigger when currently in a distraction app
        if (currentCategory != AppCategory.DISTRACTION) {
            Log.d("ContextEngine", "Threshold check: skipped - not in distraction app (category: $currentCategory)")
            return
        }
        
        // Reset daily counter at midnight
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR).toString()
        if (lastNudgeDate != today) {
            dailyNudgeCount = 0
            lastNudgeDate = today
            Log.d("ContextEngine", "Threshold check: reset daily nudge count to 0")
        }
        
        // Respect nudge cap
        if (dailyNudgeCount >= nudgeCap) {
            Log.d("ContextEngine", "Threshold check: skipped - nudge cap reached ($dailyNudgeCount/$nudgeCap)")
            return
        }
        
        // Respect quiet hours
        if (isInQuietHours()) {
            Log.d("ContextEngine", "Threshold check: skipped - in quiet hours")
            return
        }
        
        // Check if enough time has passed since last alert (min 5 minutes between alerts)
        val now = System.currentTimeMillis()
        if (now - lastThresholdAlertTime < 5 * 60 * 1000L) {
            Log.d("ContextEngine", "Threshold check: skipped - cooldown active (${(now - lastThresholdAlertTime)/1000}s since last)")
            return
        }
        
        // Check distraction threshold - trigger Matrix Intervention overlay
        if (totalDistractionTimeMinutes >= thresholdMinutes.distractionMinutes) {
            Log.d("ContextEngine", "THRESHOLD TRIGGERED: $totalDistractionTimeMinutes >= ${thresholdMinutes.distractionMinutes}")
            // Trigger matrix intervention overlay (red/blue pill choice)
            InterventionManager.triggerAlert(AlertType.MATRIX_INTERVENTION)
            
            dailyNudgeCount++
            lastThresholdAlertTime = now
            Log.d("ContextEngine", "Threshold check: alert triggered, daily count now: $dailyNudgeCount")
        } else {
            Log.d("ContextEngine", "Threshold check: threshold not met ($totalDistractionTimeMinutes < ${thresholdMinutes.distractionMinutes})")
        }
    }
    
    private fun isInQuietHours(): Boolean {
        // If quiet hours are disabled (0,0), return false to allow alerts
        if (quietHoursStart == 0 && quietHoursEnd == 0) return false
        
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (quietHoursStart > quietHoursEnd) {
            // Spans midnight (e.g., 22:00 - 07:00)
            currentHour >= quietHoursStart || currentHour < quietHoursEnd
        } else {
            // Same day (e.g., 13:00 - 15:00)
            currentHour in quietHoursStart..quietHoursEnd
        }
    }
    
    private fun sendThresholdNotification(title: String, text: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        
        val notification = NotificationCompat.Builder(this, "threshold_alerts")
            .setContentTitle(title)
            .setContentText(text)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()
        
        notificationManager.notify(System.currentTimeMillis().toInt() % 10000, notification)
        Log.d("ContextEngine", "Threshold alert sent: $title (daily count: $dailyNudgeCount/$nudgeCap)")
    }
    
    private fun createThresholdAlertChannel() {
        val channelId = "threshold_alerts"
        val channel = NotificationChannel(channelId, "Screen Time Alerts", NotificationManager.IMPORTANCE_DEFAULT)
        channel.description = "Notifications when you exceed screen time thresholds"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    // --- Posture Alert Logic ---

    private fun checkPostureAlerts() {
        if (!isPostureEnabled) return

        val now = System.currentTimeMillis()
        val thresholdMs = postureAlertThresholdMinutes * 60_000L

        // Check if sustained poor posture exceeds threshold
        if (postureFusionEngine.consecutivePoorPostureDurationMs < thresholdMs) return

        // Respect quiet hours
        if (isInPostureQuietHours()) return

        // Enforce cooldown: 10 minutes between posture alerts
        if (now - lastPostureAlertTime < 10 * 60 * 1000L) return

        // Trigger haptic alert for overlay
        InterventionManager.triggerAlert(AlertType.POSTURE_ALERT)

        // Increment slouch count
        lifecycleScope.launch { onSlouchDetected() }

        // Send notification
        sendPostureAlertNotification()

        lastPostureAlertTime = now
        Log.d("ContextEngine", "Posture alert sent. Sustained poor posture: ${postureFusionEngine.consecutivePoorPostureDurationMs / 60_000}min")
    }

    private fun isInPostureQuietHours(): Boolean {
        val currentHour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        return if (postureQuietHoursStart > postureQuietHoursEnd) {
            // Spans midnight (e.g., 22:00 - 07:00)
            currentHour >= postureQuietHoursStart || currentHour < postureQuietHoursEnd
        } else {
            // Same day (e.g., 13:00 - 15:00)
            currentHour in postureQuietHoursStart..postureQuietHoursEnd
        }
    }

    private fun sendPostureAlertNotification() {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        val notification = NotificationCompat.Builder(this, "posture_alerts")
            .setContentTitle("Posture Check")
            .setContentText("You've been slouching for ${postureAlertThresholdMinutes} minutes. Try a quick stretch!")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt() % 10000 + 1000, notification)
        Log.d("ContextEngine", "Posture alert notification sent")
    }

    // --- Hourly Posture Snapshot ---

    private suspend fun saveHourlyPostureSnapshot() {
        if (!isPostureEnabled) return
        
        val now = System.currentTimeMillis()
        
        // Only save once per hour
        if (now - lastPostureSnapshotTime < postureSnapshotInterval) return
        
        // Get current posture state from fusion engine
        val fusedReading = postureFusionEngine.fusedPosture.value
        val score = when (fusedReading.status) {
            PostureStatus.GOOD -> 100
            PostureStatus.FAIR -> 60
            PostureStatus.POOR -> 30
            PostureStatus.UNKNOWN -> 0
            else -> 0
        }
        
        val snapshot = PostureSnapshot(
            score = score,
            status = fusedReading.status.name,
            angle = fusedReading.fusedAngleX,
            slouchDurationSeconds = (postureFusionEngine.consecutivePoorPostureDurationMs / 1000).toInt(),
            timestamp = now
        )
        
        // Try to save to Firestore (user ID would come from auth - skip if not authenticated)
        try {
            // Note: In production, get userId from FirebaseAuth.getInstance().currentUser
            // For now, we just log - the UI will handle authenticated users
            Log.d("ContextEngine", "Would save posture snapshot: $snapshot")
            lastPostureSnapshotTime = now
        } catch (e: Exception) {
            Log.e("ContextEngine", "Error saving posture snapshot", e)
        }
    }

    // Increment slouch count when poor posture is detected
    private suspend fun onSlouchDetected() {
        if (!isPostureEnabled) return
        
        try {
            postureHistoryRepo.incrementSlouchCount()
            Log.d("ContextEngine", "Slouch count incremented")
        } catch (e: Exception) {
            Log.e("ContextEngine", "Error incrementing slouch count", e)
        }
    }

    private fun createPostureAlertChannel() {
        val channelId = "posture_alerts"
        val channel = NotificationChannel(channelId, "Posture Alerts", NotificationManager.IMPORTANCE_DEFAULT)
        channel.description = "Notifications when sustained poor posture is detected"
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    // --- Posture Exercise Suggestions ---

    /**
     * Maps slouch duration to an appropriate exercise suggestion.
     *
     * - 10-20 min → "Neck & Shoulder Release" (id: "p1", 3 min)
     * - 20+ min → "Upper Back Mobility" (id: "p2", 5 min)
     */
    private fun getSuggestedExerciseForSlouchDuration(durationMinutes: Int): Pair<String, String> {
        return if (durationMinutes >= 20) {
            Pair("Upper Back Mobility", "p2")
        } else {
            Pair("Neck & Shoulder Release", "p1")
        }
    }

    /**
     * Sends a notification suggesting a posture exercise with a deep link to the Exercises screen.
     */
    private fun sendExerciseSuggestionNotification(exerciseTitle: String, exerciseId: String) {
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

        // Create intent to open MainActivity with exercise ID
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra("open_exercise", exerciseId)
        }

        val pendingIntent = PendingIntent.getActivity(
            this,
            exerciseId.hashCode(), // Unique request code per exercise
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, "posture_alerts")
            .setContentTitle("Time for a posture break")
            .setContentText("Try: $exerciseTitle")
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .addAction(
                R.drawable.ic_launcher_foreground,
                "Open Exercise",
                pendingIntent
            )
            .setContentIntent(pendingIntent)
            .build()

        notificationManager.notify(System.currentTimeMillis().toInt() % 10000 + 2000, notification)
        Log.d("ContextEngine", "Exercise suggestion notification sent: $exerciseTitle (id: $exerciseId)")
    }

    /**
     * Checks if conditions are met to suggest a posture exercise.
     * Triggers when:
     * - Posture is enabled and currently POOR
     * - Poor posture duration >= 10 minutes
     * - At least 30 minutes since last suggestion
     * - Not within posture quiet hours
     */
    private fun checkPostureExerciseSuggestions() {
        if (!isPostureEnabled) return

        val now = System.currentTimeMillis()
        val poorPostureDurationMs = postureFusionEngine.consecutivePoorPostureDurationMs
        val poorPostureMinutes = poorPostureDurationMs / 60_000

        // Check if posture is currently POOR and sustained for at least 10 minutes
        if (postureFusionEngine.fusedPosture.value.status != PostureStatus.POOR) return
        if (poorPostureMinutes < 10) return

        // Check cooldown: at least 30 minutes since last suggestion
        if (now - lastPostureExerciseSuggestionTime < 30 * 60 * 1000L) return

        // Respect posture quiet hours
        if (isInPostureQuietHours()) return

        // All conditions met — send suggestion
        val durationMinutes = poorPostureMinutes.toInt()
        val (exerciseTitle, exerciseId) = getSuggestedExerciseForSlouchDuration(durationMinutes)
        sendExerciseSuggestionNotification(exerciseTitle, exerciseId)

        // Update last suggestion time
        lastPostureExerciseSuggestionTime = now
        lifecycleScope.launch { appCategoryRepo.savePostureExerciseSuggestionTime() }
        Log.d("ContextEngine", "Posture exercise suggestion sent after ${durationMinutes}min of poor posture")
    }

    /**
     * Combined blink + posture analysis using MergedCameraAnalyzer.
     *
     * Runs a 15-second sampling window through the merged analyzer which
     * processes both Face Mesh (blink detection) and Face Detection (posture)
     * on a single camera stream. Posture readings are fed to the
     * PostureFusionEngine along with IMU tilt data.
     *
     * After the window completes:
     * - Blink results update InterventionManager ocular status
     * - Posture results are averaged and update InterventionManager posture status
     */
    private fun analyzeBlinksAndPosture() {
        // Skip analysis if camera permission is not granted
        val hasCameraPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasCameraPermission) {
            Log.d("ContextEngine", "Camera permission not granted — skipping blink/posture analysis")
            InterventionManager.updateOcularStatus(OcularHealthStatus.UNKNOWN, 0)
            return
        }

        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val cameraProvider = ProcessCameraProvider.getInstance(this@ContextEngineService).get()

                // Camera binding must happen on Main Thread
                lifecycleScope.launch(Dispatchers.Main) {
                    try {
                        Log.d("ContextEngine", "Starting merged camera analysis (blink + posture)...")
                        val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

                        val imageAnalysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()

                        val executor: ExecutorService = Executors.newSingleThreadExecutor()
                        val sampleDuration = 15000L // 15 seconds

                        // 1. Blink tracking state
                        var blinkCount = 0

                        // 2. Posture tracking state
                        // Re-read posture enabled state at each sampling interval (not cached from onCreate)
                        val currentPostureEnabled = appCategoryRepo.isPostureEnabled().first()

                        // 3. Start IMU sensor if posture is enabled
                        if (currentPostureEnabled) {
                            postureFusionEngine.reset()
                            imuTiltSensor.startListening { tiltDegrees ->
                                postureFusionEngine.onImuReading(tiltDegrees)
                            }
                            Log.d("ContextEngine", "IMU sensor started for posture sampling")
                        }

                        // 4. Create merged analyzer — handles both blink + posture
                        val mergedAnalyzer = MergedCameraAnalyzer(
                            onBlinkDetected = { count ->
                                blinkCount += count
                            },
                            onPostureReading = { eulerX, eulerY, eulerZ, ipd, timestamp ->
                                if (currentPostureEnabled) {
                                    postureFusionEngine.onCameraReading(eulerX, eulerY, eulerZ, ipd, timestamp)
                                    Log.d("ContextEngine", "Posture callback: eulerX=$eulerX, ipd=$ipd")
                                }
                            }
                        )

                        imageAnalysis.setAnalyzer(executor, mergedAnalyzer)

                        // Bind use cases (Must be on Main Thread)
                        cameraProvider.bindToLifecycle(this@ContextEngineService, cameraSelector, imageAnalysis)

                        // Run analysis for sampleDuration
                        delay(sampleDuration)

                        cameraProvider.unbindAll()
                        executor.shutdown()

                        // Stop IMU sensor after sampling window
                        if (currentPostureEnabled) {
                            imuTiltSensor.stopListening()
                            Log.d("ContextEngine", "IMU sensor stopped after sampling window")
                        }

                        // --- Process blink results ---
                        val bpm = (blinkCount * 4).toInt() // 15 seconds is 1/4 of a minute
                        val ocularStatus = if (bpm < 12) OcularHealthStatus.STRAINED else OcularHealthStatus.HEALTHY

                        if (ocularStatus == OcularHealthStatus.STRAINED) {
                            InterventionManager.triggerAlert(AlertType.EYE_BREAK_REMINDER)
                        }

                        Log.d("ContextEngine", "Blink analysis complete. Count: $blinkCount, BPM: $bpm, Status: $ocularStatus")
                        InterventionManager.updateOcularStatus(ocularStatus, bpm)

                        // --- Process posture results ---
                        if (currentPostureEnabled) {
                            val finalReading = postureFusionEngine.fusedPosture.value
                            Log.d("ContextEngine", "Posture final reading: fused=${finalReading.fusedAngleX}, source=${finalReading.source}, confidence=${finalReading.confidence}")
                            if (finalReading.source != "unknown") {
                                InterventionManager.updatePostureStatus(finalReading.status, finalReading.fusedAngleX)
                                Log.d("ContextEngine", "Posture analysis complete. Status: ${finalReading.status}, Angle: ${finalReading.fusedAngleX}")
                            } else {
                                InterventionManager.updatePostureStatus(PostureStatus.UNKNOWN, 0f)
                                Log.d("ContextEngine", "Posture analysis complete. No valid readings collected")
                            }
                        }

                        // Log next sample time based on current category
                        val category = InterventionManager.state.value.currentCategory
                        val interval = if (category == AppCategory.DISTRACTION) distractionCheckInterval else normalCheckInterval
                        val nextSampleTime = System.currentTimeMillis() + interval
                        Log.d("ContextEngine", "Next sample scheduled in ${interval/1000}s (at $nextSampleTime)")

                        // Publish scan timestamps to InterventionManager
                        val now = System.currentTimeMillis()
                        InterventionManager.updateScanTimestamps(now, now, nextSampleTime)

                    } catch (e: Exception) {
                        Log.e("ContextEngine", "Camera binding failed", e)
                        InterventionManager.updateOcularStatus(OcularHealthStatus.UNKNOWN, 0)
                        InterventionManager.updatePostureStatus(PostureStatus.UNKNOWN, 0f)
                    }
                }
            } catch (e: Exception) {
                Log.e("ContextEngine", "Camera provider initialization failed", e)
                InterventionManager.updateOcularStatus(OcularHealthStatus.UNKNOWN, 0)
                InterventionManager.updatePostureStatus(PostureStatus.UNKNOWN, 0f)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        trackingJob?.cancel()
        blinkJob?.cancel()
        if (wakeLock.isHeld) wakeLock.release()
        
        // Clean up posture detection components
        if (::imuTiltSensor.isInitialized) {
            imuTiltSensor.stopListening()
        }
        if (::postureFusionEngine.isInitialized) {
            postureFusionEngine.reset()
        }
        Log.d("ContextEngine", "ContextEngineService destroyed, posture components cleaned up")
    }

    private fun createNotification(): Notification {
        val channelId = "context_engine"
        val channel = NotificationChannel(channelId, "Context Engine", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        
        val contentText = if (isPostureEnabled) {
            "Monitoring app usage, eye health, and posture..."
        } else {
            "Monitoring app usage and eye health..."
        }
        
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("MindfulFlow Tracking")
            .setContentText(contentText)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .build()
    }
    
    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }

    /**
     * Manual rescan trigger — called from bubble's rescan button.
     * Resets interval timers to trigger immediate camera analysis.
     */
    fun runRescan() {
        Log.d("ContextEngine", "Manual rescan triggered from bubble")
        // Reset interval to trigger immediate analysis
        lastBlinkCheckTime = 0L
        // Run analysis immediately
        analyzeBlinksAndPosture()
    }
}
