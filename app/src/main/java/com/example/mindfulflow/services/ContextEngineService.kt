package com.example.mindfulflow.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.os.IBinder
import android.os.PowerManager
import android.util.Log
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.core.app.NotificationCompat
import androidx.lifecycle.LifecycleService
import androidx.lifecycle.lifecycleScope
import com.example.mindfulflow.AppCategory
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.OcularHealthStatus
import com.example.mindfulflow.R
import com.example.mindfulflow.repository.AppCategoryRepository
import com.example.mindfulflow.ui.screens.BlinkAnalyzer
import com.google.firebase.firestore.FirebaseFirestore
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.facemesh.FaceMeshDetection
import com.google.mlkit.vision.facemesh.FaceMeshDetectorOptions
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class ContextEngineService : LifecycleService() {

    private lateinit var usageStatsManager: android.app.usage.UsageStatsManager
    private lateinit var appCategoryRepo: AppCategoryRepository
    private lateinit var powerManager: PowerManager
    private lateinit var wakeLock: PowerManager.WakeLock

    private var trackingJob: Job? = null
    private var blinkJob: Job? = null

    // Analytics variables
    private var lastBlinkCheckTime = 0L
    private val distractionCheckInterval = 2 * 60 * 1000L // 2 minutes in ms
    private val normalCheckInterval = 5 * 60 * 1000L // 5 minutes in ms

    override fun onCreate() {
        super.onCreate()
        usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as android.app.usage.UsageStatsManager
        appCategoryRepo = AppCategoryRepository(this, FirebaseFirestore.getInstance())
        powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        
        // Acquire a partial wake lock to keep CPU running during tracking
        wakeLock = powerManager.newWakeLock(PowerManager.PARTIAL_WAKE_LOCK, "MindfulFlow:ContextEngineLock")
        wakeLock.acquire(10*60*1000L /*10 minutes timeout*/)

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
                        InterventionManager.incrementDistractionTime()
                    }

                    // 5. Trigger Blink Analysis Logic
                    val now = System.currentTimeMillis()
                    val interval = if (category == AppCategory.DISTRACTION) distractionCheckInterval else normalCheckInterval
                    
                    if (now - lastBlinkCheckTime > interval) {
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

    private fun analyzeBlinks() {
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
