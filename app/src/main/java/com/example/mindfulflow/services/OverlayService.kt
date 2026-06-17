package com.example.mindfulflow.services

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import android.view.*
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.platform.ViewCompositionStrategy
import androidx.core.app.NotificationCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleRegistry
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.SavedStateRegistry
import androidx.savedstate.SavedStateRegistryController
import androidx.savedstate.SavedStateRegistryOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.example.mindfulflow.AlertType
import com.example.mindfulflow.ui.components.MatrixInterventionOverlay
import com.example.mindfulflow.ui.theme.MindfulFlowV2Theme
import com.example.mindfulflow.ui.components.MindfulBubble
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.MainActivity
import com.example.mindfulflow.repository.AppCategoryRepository
import com.example.mindfulflow.ui.components.MindfulBubble
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlin.math.abs

class OverlayService : Service(), ViewModelStoreOwner, SavedStateRegistryOwner {
    private lateinit var windowManager: WindowManager
    private lateinit var bubbleView: ComposeView
    private lateinit var matrixView: ComposeView
    private lateinit var params: WindowManager.LayoutParams
    
    private val lifecycleRegistry = LifecycleRegistry(this)
    override val lifecycle: Lifecycle get() = lifecycleRegistry
    
    override val viewModelStore: ViewModelStore get() = ViewModelStore()
    
    private val savedStateRegistryController = SavedStateRegistryController.create(this)
    override val savedStateRegistry: SavedStateRegistry get() = savedStateRegistryController.savedStateRegistry

    // State for snooze and alerts
    @Volatile private var isSnoozed = false
    @Volatile private var isAlerting = false
    private var snoozeJob: Job? = null
    private var foregroundCheckJob: Job? = null
    private var saveJob: Job? = null
    private var serviceScope = CoroutineScope(Dispatchers.Main)
    
    // Fullscreen app package names (auto-minimize list)
    private val fullscreenApps = setOf(
        "com.google.android.youtube",
        "com.netflix.mediaclient",
        "com.disney.disneyplus",
        "com.amazon.avod.thirdpartyclient",
        "com.google.android.play.games",
        "com.roblox.client",
        "com.miHoYo.GenshinImpact",
        "com.ea.gp.fifamobile",
        "com.supercell.clashofclans",
        "com.supercell.brawlstars",
        "com.tencent.ig",
        "com.activision.callofduty.shooter"
    )

    override fun onCreate() {
        super.onCreate()
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        savedStateRegistryController.performRestore(null)
        lifecycleRegistry.currentState = Lifecycle.State.CREATED

        val displayMetrics = resources.displayMetrics
        val screenWidth = displayMetrics.widthPixels
        val density = displayMetrics.density
        val bubbleSize = (60 * density).toInt()

        params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = 0
            y = 100
        }

        bubbleView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@OverlayService)
            setViewTreeViewModelStoreOwner(this@OverlayService)
            setViewTreeSavedStateRegistryOwner(this@OverlayService)
            
            setContent {
                MindfulFlowV2Theme {
                    MindfulBubble(
                        onClose = {
                            stopSelf()
                        },
                        onDrag = { dx, dy ->
                            params.x += dx.toInt()
                            params.y += dy.toInt()

                            // Edge snapping
                            if (abs(params.x) < 20) params.x = 0
                            else if (abs(params.x + bubbleSize - screenWidth) < 20) params.x = screenWidth - bubbleSize

                            windowManager.updateViewLayout(bubbleView, params)

                            // Save position (debounced 500ms)
                            saveJob?.cancel()
                            saveJob = serviceScope.launch(Dispatchers.IO) {
                                delay(500)
                                val repo = AppCategoryRepository(this@OverlayService, FirebaseFirestore.getInstance())
                                repo.saveBubblePosition(params.x, params.y)
                            }
                        },
                        onSnooze = { snoozeOverlay(30) },
                        onOpenExercises = {
                            val intent = Intent(this@OverlayService, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                            }
                            startActivity(intent)
                        },
                        onExpandCollapse = { triggerExpandCollapseHaptic() },
                        onRescan = { InterventionManager.requestRescan() },
                        isSnoozed = isSnoozed,
                        isAlerting = isAlerting
                    )
                }
            }
        }

        windowManager.addView(bubbleView, params)

        // Restore saved bubble position
        serviceScope.launch(Dispatchers.IO) {
            val repo = AppCategoryRepository(this@OverlayService, FirebaseFirestore.getInstance())
            val (savedX, savedY) = repo.getBubblePosition()
            params.x = savedX
            params.y = savedY
            if (::bubbleView.isInitialized) {
                windowManager.updateViewLayout(bubbleView, params)
            }
        }
        
        // Start foreground app checker for auto-minimize
        startForegroundAppChecker()
        
        // Listen for threshold exceeded events from InterventionManager
        startAlertListener()
    }

    private fun snoozeOverlay(durationMinutes: Int) {
        isSnoozed = true
        bubbleView.visibility = View.GONE
        
        // Save snooze end time to DataStore
        val snoozeEndTime = System.currentTimeMillis() + (durationMinutes * 60 * 1000L)
        serviceScope.launch(Dispatchers.IO) {
            val repo = AppCategoryRepository(this@OverlayService, FirebaseFirestore.getInstance())
            repo.saveSnoozeEndTime(snoozeEndTime)
        }
        
        // Reappear after snooze duration
        snoozeJob = serviceScope.launch {
            delay(durationMinutes * 60 * 1000L)
            isSnoozed = false
            bubbleView.visibility = View.VISIBLE
        }
    }

    private fun startForegroundAppChecker() {
        foregroundCheckJob = serviceScope.launch {
            val usageStatsManager = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            
            while (true) {
                try {
                    val events = usageStatsManager.queryEvents(
                        System.currentTimeMillis() - 5000,
                        System.currentTimeMillis()
                    )
                    val event = android.app.usage.UsageEvents.Event()
                    var foregroundPackage = ""
                    
                    while (events.hasNextEvent()) {
                        events.getNextEvent(event)
                        if (event.eventType == android.app.usage.UsageEvents.Event.MOVE_TO_FOREGROUND) {
                            foregroundPackage = event.packageName
                        }
                    }
                    
                    val isFullscreen = foregroundPackage in fullscreenApps
                    
                    if (isFullscreen && bubbleView.visibility == View.VISIBLE && !isSnoozed) {
                        bubbleView.visibility = View.GONE
                    } else if (!isFullscreen && bubbleView.visibility == View.GONE && !isSnoozed) {
                        bubbleView.visibility = View.VISIBLE
                    }
                } catch (e: Exception) {
                    // Ignore errors during foreground check
                }
                
                delay(3000) // Check every 3 seconds
            }
        }
    }

    private fun triggerHapticPattern(alertType: AlertType) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
        when (alertType) {
            AlertType.MATRIX_INTERVENTION -> {
                // Three sharp pulses for Matrix intervention: [wait 0, buzz 100, pause 50, buzz 100, pause 50, buzz 100]
                vibrator.vibrate(VibrationEffect.createWaveform(
                    longArrayOf(0, 100, 50, 100, 50, 100),
                    intArrayOf(0, 255, 0, 255, 0, 255),
                    -1
                ))
            }
            AlertType.THRESHOLD_EXCEEDED -> {
                // Two sharp buzzes: [wait 0, buzz 200, pause 100, buzz 200]
                vibrator.vibrate(VibrationEffect.createWaveform(
                    longArrayOf(0, 200, 100, 200),
                    intArrayOf(0, 255, 0, 255),
                    -1
                ))
            }
            AlertType.EYE_BREAK_REMINDER -> {
                // Gentle triple tap: [wait 0, buzz 100, pause 50, buzz 100, pause 50, buzz 100]
                vibrator.vibrate(VibrationEffect.createWaveform(
                    longArrayOf(0, 100, 50, 100, 50, 100),
                    intArrayOf(0, 180, 0, 180, 0, 180),
                    -1
                ))
            }
            AlertType.DAILY_SUMMARY -> {
                // Single long buzz: [wait 0, buzz 300]
                vibrator.vibrate(VibrationEffect.createWaveform(
                    longArrayOf(0, 300),
                    intArrayOf(0, 200),
                    -1
                ))
            }
            AlertType.POSTURE_ALERT -> {
                // Corrective nudge: gentle rising pattern [wait 0, buzz 100, pause 100, buzz 150, pause 100, buzz 200]
                vibrator.vibrate(VibrationEffect.createWaveform(
                    longArrayOf(0, 100, 100, 150, 100, 200),
                    intArrayOf(0, 150, 0, 180, 0, 220),
                    -1
                ))
            }
            AlertType.WEEKLY_POSTURE_REPORT -> {
                // Single long buzz (same as daily summary)
                vibrator.vibrate(VibrationEffect.createWaveform(
                    longArrayOf(0, 300),
                    intArrayOf(0, 200),
                    -1
                ))
            }
            AlertType.NONE -> { /* no vibration */ }
        }
    }

    private fun triggerExpandCollapseHaptic() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
        vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
    }

    private fun startAlertListener() {
        serviceScope.launch {
            // Monitor InterventionManager for alert type changes
            InterventionManager.state.collect { state ->
                Log.d("OverlayService", "Alert listener received state: alertType=${state.alertType}, isAlerting=$isAlerting")
                if (state.alertType != AlertType.NONE && !isAlerting) {
                    isAlerting = true
                    triggerHapticPattern(state.alertType)
                    
                    // Show Matrix intervention overlay
                    if (state.alertType == AlertType.MATRIX_INTERVENTION) {
                        Log.d("OverlayService", "Showing Matrix intervention overlay")
                        showMatrixInterventionOverlay()
                    }
                    
                    delay(3000)
                    isAlerting = false
                    InterventionManager.clearAlert()
                }
            }
        }
    }
    
    private fun showMatrixInterventionOverlay() {
        // Hide the bubble first
        if (::bubbleView.isInitialized) {
            bubbleView.visibility = View.GONE
        }
        
        // Create Matrix overlay view (same pattern as bubble)
        matrixView = ComposeView(this).apply {
            setViewCompositionStrategy(ViewCompositionStrategy.DisposeOnViewTreeLifecycleDestroyed)
            setViewTreeLifecycleOwner(this@OverlayService)
            setViewTreeViewModelStoreOwner(this@OverlayService)
            setViewTreeSavedStateRegistryOwner(this@OverlayService)
            
            setContent {
                MindfulFlowV2Theme {
                    MatrixInterventionOverlay(
                        onContinue = {
                            // User chose to continue - state update only, dismissal handled by onDismiss
                        },
                        onSeekWisdom = {
                            // Open chatbot - state update only, dismissal handled by onDismiss
                            val intent = Intent(this@OverlayService, MainActivity::class.java).apply {
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
                                putExtra("open_screen", "chat")
                            }
                            startActivity(intent)
                        },
                        onDismiss = {
                            // Close the Matrix overlay and show bubble again
                            dismissMatrixAndShowBubble()
                        }
                    )
                }
            }
        }
        
        val matrixParams = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = android.view.Gravity.CENTER
            x = 0
            y = 0
        }
        
        try {
            windowManager.addView(matrixView, matrixParams)
            Log.d("OverlayService", "Matrix overlay added successfully")
        } catch (e: Exception) {
            Log.e("OverlayService", "Error showing Matrix overlay: ${e.message}")
            // Fallback: show bubble again on error
            if (::bubbleView.isInitialized) {
                bubbleView.visibility = View.VISIBLE
            }
        }
    }
    
    private fun dismissMatrixAndShowBubble() {
        // Dismiss Matrix overlay and show bubble again
        if (::matrixView.isInitialized) {
            try {
                windowManager.removeView(matrixView)
            } catch (e: Exception) {
                Log.e("OverlayService", "Error removing Matrix: ${e.message}")
            }
        }
        if (::bubbleView.isInitialized) {
            bubbleView.visibility = View.VISIBLE
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        lifecycleRegistry.currentState = Lifecycle.State.STARTED
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(1, createNotification(), ServiceInfo.FOREGROUND_SERVICE_TYPE_DATA_SYNC)
        } else {
            startForeground(1, createNotification())
        }
        return START_STICKY
    }

    override fun onDestroy() {
        super.onDestroy()
        lifecycleRegistry.currentState = Lifecycle.State.DESTROYED
        if (::bubbleView.isInitialized) windowManager.removeView(bubbleView)
        snoozeJob?.cancel()
        foregroundCheckJob?.cancel()
        saveJob?.cancel()
        serviceScope.cancel()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    private fun createNotification(): Notification {
        val channelId = "overlay_service"
        val channel = NotificationChannel(channelId, "Mindful Overlay", NotificationManager.IMPORTANCE_LOW)
        getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        return NotificationCompat.Builder(this, channelId)
            .setContentTitle("Mindful Flow Active")
            .build()
    }
}
