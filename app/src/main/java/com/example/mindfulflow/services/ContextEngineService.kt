package com.example.mindfulflow.services

import android.Manifest
import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.example.mindfulflow.AppCategory
import com.example.mindfulflow.AlertType
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.OcularHealthStatus
import com.example.mindfulflow.R
import com.example.mindfulflow.repository.AppCategoryRepository
import com.example.mindfulflow.repository.ThresholdMinutes
import com.example.mindfulflow.ui.screens.BlinkAnalyzer
import com.google.firebase.firestore.FirebaseFirestore
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.facemesh.FaceMeshDetection
import com.google.mlkit.vision.facemesh.FaceMeshDetectorOptions
import kotlinx.coroutines.CoroutineScope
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

    // Threshold alert state
    private var thresholdMinutes = ThresholdMinutes(distractionMinutes = 30, totalMinutes = 180)
    private var quietHoursStart = 22
    private var quietHoursEnd = 7
    private var nudgeCap = 5
    private var dailyNudgeCount = 0
    private var lastNudgeDate = ""
    private var lastThresholdAlertTime = 0L

    override fun onCreate() {
        super.onCreate()
        usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager
        appCategoryRepo = AppCategoryRepository(this, FirebaseFirestore.getInstance())
        powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        
        // Acquire a partial wake lock to keep CPU running during tracking
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MindfulFlow:ContextEngineLock")
        wakeLock.acquire(10*60*1000L /*10 minutes timeout*/)

        // Initialize total distraction time from DataStore
        lifecycleScope.launch {
            appCategoryRepo.getDistractionTime().collect { time ->
                totalDistractionTimeMinutes = time
                InterventionManager.updateDistractionTime(time.toInt())
            }
        }

        // Load threshold configuration
        lifecycleScope.launch {
            thresholdMinutes = appCategoryRepo.getThresholdMinutes().first()
            val (start, end) = appCategoryRepo.getQuietHours().first()
            quietHoursStart = start
            quietHoursEnd = end
            nudgeCap = appCategoryRepo.getNudgeCap().first()
            Log.d("ContextEngine", "Thresholds loaded: $thresholdMinutes, Quiet: $quietHoursStart-$quietHoursEnd, Cap: $nudgeCap")
        }
        
        // Create threshold alert notification channel
        createThresholdAlertChannel()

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
                    val categoryStr = appCategoryRepo.getCategory(currentPackageName)
                    val category = AppCategory.valueOf(categoryStr)

                    // 3. Update Intervention Manager
                    InterventionManager.updateAppState(category)

                    // 4. Handle Distraction Timer
                    if (category == AppCategory.DISTRACTION) {
                        if (distractionStartTime == 0L) {
                            distractionStartTime = System.currentTimeMillis()
                        } else {
                            val now = System.currentTimeMillis()
                            val elapsedMillis = now - distractionStartTime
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
                    }

                    // 5. Check threshold alerts
                    checkThresholdAlerts()

                    // 6. Trigger Blink Analysis Logic
                    val now = System.currentTimeMillis()
                    val interval = if (category == AppCategory.DISTRACTION) distractionCheckInterval else normalCheckInterval
                    
                    if (now - lastBlinkCheckTime > interval) {
                        // Temporarily set lastBlinkCheckTime to avoid immediate re-triggering while analysis runs
                        lastBlinkCheckTime = now 
                        analyzeBlinks()
                    }

                } catch (e: Exception) {
                    Log.e("ContextEngine", "Error in tracking loop", e)
                }
                
                delay(5000) // Poll every 5 seconds
            }
        }
    }

    // --- Threshold Alert Logic ---
    
    private fun checkThresholdAlerts() {
        // Reset daily counter at midnight
        val today = Calendar.getInstance().get(Calendar.DAY_OF_YEAR).toString()
        if (lastNudgeDate != today) {
            dailyNudgeCount = 0
            lastNudgeDate = today
        }
        
        // Respect nudge cap
        if (dailyNudgeCount >= nudgeCap) return
        
        // Respect quiet hours
        if (isInQuietHours()) return
        
        // Check if enough time has passed since last alert (min 5 minutes between alerts)
        val now = System.currentTimeMillis()
        if (now - lastThresholdAlertTime < 5 * 60 * 1000L) return
        
        // Check distraction threshold
        if (totalDistractionTimeMinutes >= thresholdMinutes.distractionMinutes) {
            // Trigger haptic alert for overlay
            InterventionManager.triggerAlert(AlertType.THRESHOLD_EXCEEDED)
            
            sendThresholdNotification(
                title = "Time for a mindful break",
                text = "You've spent ${totalDistractionTimeMinutes}m on distraction apps today."
            )
            dailyNudgeCount++
            lastThresholdAlertTime = now
        }
    }
    
    private fun isInQuietHours(): Boolean {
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

    private fun analyzeBlinks() {
        // Skip blink analysis if camera permission is not granted
        val hasCameraPermission = ContextCompat.checkSelfPermission(
            this, Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        
        if (!hasCameraPermission) {
            Log.d("ContextEngine", "Camera permission not granted — skipping blink analysis")
            InterventionManager.updateOcularStatus(OcularHealthStatus.UNKNOWN, 0)
            return
        }
        
        lifecycleScope.launch(Dispatchers.IO) {
            try {
                val cameraProvider = ProcessCameraProvider.getInstance(this@ContextEngineService).get()
                
                // Camera binding must happen on Main Thread
                lifecycleScope.launch(Dispatchers.Main) {
                    try {
                        Log.d("ContextEngine", "Starting blink analysis sampling...")
                        val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA
                        
                        val imageAnalysis = ImageAnalysis.Builder()
                            .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                            .build()

                        val executor: ExecutorService = Executors.newSingleThreadExecutor()
                        var blinkCount = 0
                        val sampleDuration = 15000L // 15 seconds
                        
                        // Use the existing BlinkAnalyzer logic from the project
                        val blinkAnalyzer = BlinkAnalyzer {
                            blinkCount++
                        }
                        
                        imageAnalysis.setAnalyzer(executor, blinkAnalyzer)

                        // Bind use cases (Must be on Main Thread)
                        cameraProvider.bindToLifecycle(this@ContextEngineService, cameraSelector, imageAnalysis)

                        // Run analysis for sampleDuration (Keep this delay on Main Thread for now to keep camera active)
                        delay(sampleDuration)
                        
                        cameraProvider.unbindAll()
                        executor.shutdown()
                        
                        // Calculate BPM: Blinks per minute
                        val bpm = (blinkCount * 4).toInt() // 15 seconds is 1/4 of a minute
                        val status = if (bpm < 12) OcularHealthStatus.STRAINED else OcularHealthStatus.HEALTHY
                        
                        // Trigger haptic eye break reminder when strained
                        if (status == OcularHealthStatus.STRAINED) {
                            InterventionManager.triggerAlert(AlertType.EYE_BREAK_REMINDER)
                        }
                        
                        Log.d("ContextEngine", "Blink analysis complete. Count: $blinkCount, BPM: $bpm, Status: $status")
                        InterventionManager.updateOcularStatus(status, bpm)
                        
                        // Log next sample time based on current category
                        val category = InterventionManager.state.value.currentCategory
                        val interval = if (category == AppCategory.DISTRACTION) distractionCheckInterval else normalCheckInterval
                        val nextSampleTime = System.currentTimeMillis() + interval
                        Log.d("ContextEngine", "Next sample scheduled in ${interval/1000}s (at $nextSampleTime)")
                        
                    } catch (e: Exception) {
                        Log.e("ContextEngine", "Camera binding failed", e)
                        InterventionManager.updateOcularStatus(OcularHealthStatus.UNKNOWN, 0)
                    }
                }
            } catch (e: Exception) {
                Log.e("ContextEngine", "Camera provider initialization failed", e)
                InterventionManager.updateOcularStatus(OcularHealthStatus.UNKNOWN, 0)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        trackingJob?.cancel()
        blinkJob?.cancel()
        if (wakeLock.isHeld) wakeLock.release()
    }

    private fun createNotification(): Notification {
        val channelId = "context_engine"
        val channel = NotificationChannel(channelId, "Context Engine", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("MindfulFlow Tracking")
            .setContentText("Monitoring app usage and eye health...")
            .setSmallIcon(R.drawable.ic_launcher_foreground) // Replace with actual icon if available
            .build()
    }
    
    override fun onBind(intent: Intent): IBinder? {
        super.onBind(intent)
        return null
    }
}
