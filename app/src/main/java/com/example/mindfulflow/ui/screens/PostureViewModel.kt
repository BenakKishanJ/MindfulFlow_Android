package com.example.mindfulflow.ui.screens

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.repository.AppCategoryRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

// --- Calibration State ---

sealed class CalibrationState {
    object NotStarted : CalibrationState()
    data class InProgress(val secondsRemaining: Int) : CalibrationState()
    data class Complete(val baselineEulerX: Float) : CalibrationState()
    data class Error(val message: String) : CalibrationState()
}

// --- Settings State ---

data class PostureSettingsState(
    val isEnabled: Boolean = false,
    val isCalibrated: Boolean = false,
    val baselineEulerX: Float? = null,
    val goodThreshold: Float = 15f,
    val fairThreshold: Float = 30f,
    val quietHoursStart: Int = 22,
    val quietHoursEnd: Int = 7,
    val isWeeklyReportEnabled: Boolean = true,
    val isLoading: Boolean = false
)

// --- ViewModel ---

class PostureViewModel(application: Application) : AndroidViewModel(application) {
    private val repo = AppCategoryRepository(application, FirebaseFirestore.getInstance())

    // Calibration state
    private val _calibrationState = MutableStateFlow<CalibrationState>(CalibrationState.NotStarted)
    val calibrationState: StateFlow<CalibrationState> = _calibrationState.asStateFlow()

    // Settings state
    private val _settingsState = MutableStateFlow(PostureSettingsState())
    val settingsState: StateFlow<PostureSettingsState> = _settingsState.asStateFlow()

    init {
        loadSettings()
    }

    // Load all posture-related flows and combine them into settings state
    private fun loadSettings() {
        viewModelScope.launch {
            combine(
                repo.isPostureEnabled(),
                repo.isCalibrationComplete(),
                repo.getCalibrationBaseline(),
                repo.getPostureThresholds(),
                repo.getPostureQuietHours()
            ) { enabled, calibrated, baseline, thresholds, quietHours ->
                PostureSettingsState(
                    isEnabled = enabled,
                    isCalibrated = calibrated,
                    baselineEulerX = baseline,
                    goodThreshold = thresholds.goodThreshold,
                    fairThreshold = thresholds.fairThreshold,
                    quietHoursStart = quietHours.first,
                    quietHoursEnd = quietHours.second
                )
            }.combine(repo.isWeeklyPostureReportEnabled()) { settings, weeklyReport ->
                settings.copy(isWeeklyReportEnabled = weeklyReport)
            }.collect { _settingsState.value = it }
        }
    }

    // Start calibration: 5-second countdown, then save current Euler X as baseline
    fun startCalibration() {
        _calibrationState.value = CalibrationState.InProgress(5)
        viewModelScope.launch {
            for (second in 4 downTo 0) {
                delay(1000)
                _calibrationState.value = CalibrationState.InProgress(second)
            }
            // Read current posture angle from InterventionManager as baseline
            val currentAngle = InterventionManager.state.value.eulerAngleX
            repo.saveCalibrationBaseline(currentAngle)
            _calibrationState.value = CalibrationState.Complete(currentAngle)
        }
    }

    // Cancel ongoing calibration
    fun cancelCalibration() {
        _calibrationState.value = CalibrationState.NotStarted
    }

    // Reset calibration data (for re-calibration)
    fun resetCalibration() {
        viewModelScope.launch {
            repo.resetCalibration()
        }
    }

    // Toggle posture detection on/off
    fun togglePosture(enabled: Boolean) {
        viewModelScope.launch {
            repo.setPostureEnabled(enabled)
        }
    }

    // Save custom posture thresholds
    fun saveThresholds(goodThreshold: Float, fairThreshold: Float) {
        viewModelScope.launch {
            repo.savePostureThresholds(goodThreshold, fairThreshold)
        }
    }

    // Save posture quiet hours
    fun saveQuietHours(start: Int, end: Int) {
        viewModelScope.launch {
            repo.savePostureQuietHours(start, end)
        }
    }

    // Toggle weekly AI posture report
    fun toggleWeeklyReport(enabled: Boolean) {
        viewModelScope.launch {
            repo.setWeeklyPostureReportEnabled(enabled)
        }
    }
}
