package com.example.mindfulflow.ui.screens

import android.app.Application
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.repository.AppCategoryRepository
import com.example.mindfulflow.repository.ThresholdMinutes
import com.example.mindfulflow.services.ContextEngineService
import com.example.mindfulflow.services.OverlayService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val repo = AppCategoryRepository(application, FirebaseFirestore.getInstance())

    // Holds the fetched user data
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    // Holds UI loading/success states
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _updateMessage = MutableStateFlow<String?>(null)
    val updateMessage: StateFlow<String?> = _updateMessage.asStateFlow()
    
    // Tracking toggle state (Persistent)
    private val _isTrackingEnabled = MutableStateFlow(true)
    val isTrackingEnabled: StateFlow<Boolean> = _isTrackingEnabled.asStateFlow()

    // Posture tracking toggle state (Persistent)
    private val _isPostureEnabled = MutableStateFlow(false)
    val isPostureEnabled: StateFlow<Boolean> = _isPostureEnabled.asStateFlow()

    // Scan settings
    private val _scanDuration = MutableStateFlow(15)
    val scanDuration: StateFlow<Int> = _scanDuration.asStateFlow()

    private val _scanIntervalDistraction = MutableStateFlow(120)
    val scanIntervalDistraction: StateFlow<Int> = _scanIntervalDistraction.asStateFlow()

    private val _scanIntervalNormal = MutableStateFlow(300)
    val scanIntervalNormal: StateFlow<Int> = _scanIntervalNormal.asStateFlow()

    init {
        fetchUserData()
        // Load persistent tracking state
        viewModelScope.launch {
            repo.isTrackingEnabled().collect { enabled ->
                _isTrackingEnabled.value = enabled
            }
        }
        // Load persistent posture tracking state
        viewModelScope.launch {
            repo.isPostureEnabled().collect { enabled ->
                _isPostureEnabled.value = enabled
            }
        }
        // Load scan settings
        viewModelScope.launch {
            repo.getScanDuration().collect { _scanDuration.value = it }
        }
        viewModelScope.launch {
            repo.getScanIntervalDistraction().collect { _scanIntervalDistraction.value = it }
        }
        viewModelScope.launch {
            repo.getScanIntervalNormal().collect { _scanIntervalNormal.value = it }
        }
    }

    private fun fetchUserData() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val profile = document.toObject(UserProfile::class.java)
                    _userProfile.value = profile
                }
                _isLoading.value = false
            }
            .addOnFailureListener { e ->
                Log.e("ProfileVM", "Error fetching profile", e)
                _isLoading.value = false
            }
    }

    fun updateProfile(newUsername: String, newBirthYear: Int, newGender: String) {
        val uid = auth.currentUser?.uid ?: return
        _isLoading.value = true

        val updates = mapOf(
            "username" to newUsername,
            "birthYear" to newBirthYear,
            "gender" to newGender
        )

        db.collection("users").document(uid)
            .update(updates)
            .addOnSuccessListener {
                // Update our local state so the UI refreshes instantly
                _userProfile.value = _userProfile.value?.copy(
                    username = newUsername,
                    birthYear = newBirthYear,
                    gender = newGender
                )
                _updateMessage.value = "Profile updated successfully!"
                _isLoading.value = false
            }
            .addOnFailureListener { e ->
                _updateMessage.value = "Failed to update: ${e.message}"
                _isLoading.value = false
            }
    }
    
    fun toggleTracking(context: Context, isEnabled: Boolean) {
        viewModelScope.launch {
            repo.setTrackingEnabled(isEnabled)
        }
        _isTrackingEnabled.value = isEnabled
        val engineIntent = Intent(context, ContextEngineService::class.java)
        val overlayIntent = Intent(context, OverlayService::class.java)
        if (isEnabled) {
            context.startService(engineIntent)
        } else {
            context.stopService(engineIntent)
            context.stopService(overlayIntent)
        }
    }

    fun togglePostureTracking(context: Context, isEnabled: Boolean) {
        viewModelScope.launch {
            repo.setPostureEnabled(isEnabled)
        }
        _isPostureEnabled.value = isEnabled
    }

    fun clearMessage() {
        _updateMessage.value = null
    }

    fun setScanDuration(seconds: Int) {
        viewModelScope.launch {
            repo.saveScanDuration(seconds)
        }
    }

    fun setScanIntervalDistraction(seconds: Int) {
        viewModelScope.launch {
            repo.saveScanIntervalDistraction(seconds)
        }
    }

    fun setScanIntervalNormal(seconds: Int) {
        viewModelScope.launch {
            repo.saveScanIntervalNormal(seconds)
        }
    }

    // Threshold data
    val thresholdMinutes: StateFlow<ThresholdMinutes> = repo.getThresholdMinutes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ThresholdMinutes(30, 180))
    
    // Quiet hours data
    val quietHours: StateFlow<Pair<Int, Int>> = repo.getQuietHours()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Pair(22, 7))
    
    // Save custom threshold and sync to InterventionManager
    fun saveCustomThreshold(distractionMinutes: Int, totalMinutes: Int) {
        viewModelScope.launch {
            repo.saveCustomThreshold(distractionMinutes, totalMinutes)
            // Sync to InterventionManager for bubble
            InterventionManager.updateThreshold(distractionMinutes)
            InterventionManager.updateTotalScreenTime(totalMinutes)
            Log.d("ProfileVM", "Synced threshold to InterventionManager: distraction=$distractionMinutes min, total=$totalMinutes min")
        }
    }
    
    // Save quiet hours
    fun saveQuietHours(startHour: Int, endHour: Int) {
        viewModelScope.launch {
            repo.saveQuietHours(startHour, endHour)
            Log.d("ProfileVM", "Saved quiet hours: $startHour - $endHour")
        }
    }
    
    // AI Insights
    private val _insightsText = MutableStateFlow<String?>(null)
    val insightsText: StateFlow<String?> = _insightsText.asStateFlow()
    
    private val _isGeneratingInsights = MutableStateFlow(false)
    val isGeneratingInsights: StateFlow<Boolean> = _isGeneratingInsights.asStateFlow()
    
    // Generate AI insights based on usage data
    fun generateInsights(usageData: List<AppUsageData>) {
        if (_isGeneratingInsights.value) return
        
        viewModelScope.launch {
            _isGeneratingInsights.value = true
            try {
                val summary = buildString {
                    appendLine("## Your Screen Time Insights")
                    appendLine()
                    
                    val totalMs = usageData.sumOf { it.timeInForegroundMs }
                    val totalMinutes = totalMs / 60_000
                    val hours = totalMinutes / 60
                    val mins = totalMinutes % 60
                    
                    appendLine("**Total Screen Time:** ${hours}h ${mins}m")
                    appendLine()
                    
                    val distractionApps = usageData.filter { 
                        it.category in listOf("Social", "Games", "Entertainment") 
                    }.take(3)
                    
                    if (distractionApps.isNotEmpty()) {
                        appendLine("### Top Time Consumers:")
                        distractionApps.forEach { app ->
                            val appMins = app.timeInForegroundMs / 60_000
                            appendLine("- ${app.appName}: ${appMins} min")
                        }
                        appendLine()
                    }
                    
                    // Add personalized tip
                    val topCategory = usageData.groupBy { it.category }
                        .maxByOrNull { it.value.sumOf { d -> d.timeInForegroundMs } }?.key ?: "Utility"
                    
                    appendLine("### Recommendation:")
                    appendLine(
                        when (topCategory) {
                            "Social" -> "Consider setting specific times for social media to reduce mindless scrolling."
                            "Games" -> "Try the 20-20-20 rule: every 20 minutes, look at something 20 feet away for 20 seconds."
                            "Entertainment" -> "Set a daily limit for streaming apps to prevent binge-watching."
                            "Productivity" -> "Great job staying productive! Remember to take regular breaks."
                            else -> "Review your app usage to identify areas for improvement."
                        }
                    )
                }
                _insightsText.value = summary
            } catch (e: Exception) {
                Log.e("ProfileVM", "Error generating insights", e)
                _insightsText.value = "Unable to generate insights. Please try again."
            } finally {
                _isGeneratingInsights.value = false
            }
        }
    }
}