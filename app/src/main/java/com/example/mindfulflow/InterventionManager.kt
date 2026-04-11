package com.example.mindfulflow

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppCategory { DISTRACTION, PRODUCTIVITY, UTILITY, IGNORE }
enum class OcularHealthStatus { HEALTHY, TRACKING, STRAINED, UNKNOWN }
enum class AlertType { NONE, THRESHOLD_EXCEEDED, EYE_BREAK_REMINDER, DAILY_SUMMARY, POSTURE_ALERT, WEEKLY_POSTURE_REPORT, MATRIX_INTERVENTION }
enum class PostureStatus { GOOD, FAIR, POOR, UNKNOWN }

data class InterventionState(
    val currentCategory: AppCategory = AppCategory.IGNORE,
    val distractionTimeMinutes: Int = 0,
    val totalScreenTimeMinutes: Int = 0,
    val thresholdMinutes: Int = 30,
    val ocularStatus: OcularHealthStatus = OcularHealthStatus.UNKNOWN,
    val bpm: Int = 0,
    val alertType: AlertType = AlertType.NONE,
    val postureStatus: PostureStatus = PostureStatus.UNKNOWN,
    val eulerAngleX: Float = 0f,
    val lastEyeScan: Long = 0L,
    val lastPostureScan: Long = 0L,
    val nextScheduledScan: Long = 0L,
    // Current app tracking for chatbot
    val currentAppPackage: String = "",
    val currentAppTimeMinutes: Int = 0,
    val currentAppName: String = ""
)

object InterventionManager {
    private val _state = MutableStateFlow(InterventionState())
    val state: StateFlow<InterventionState> = _state.asStateFlow()

    // Rescan request flag - set by bubble, cleared by ContextEngineService
    private val _rescanRequested = MutableStateFlow(false)
    val rescanRequested: StateFlow<Boolean> = _rescanRequested.asStateFlow()

    fun updateAppState(category: AppCategory) {
        _state.value = _state.value.copy(currentCategory = category)
    }

    fun updateDistractionTime(minutes: Int) {
        _state.value = _state.value.copy(distractionTimeMinutes = minutes)
    }

    fun updateOcularStatus(status: OcularHealthStatus, bpm: Int) {
        _state.value = _state.value.copy(ocularStatus = status, bpm = bpm)
    }
    
    // Reset distraction time
    fun resetDistractionTime() {
        _state.value = _state.value.copy(distractionTimeMinutes = 0)
    }

    // Alert type for haptic pattern differentiation
    fun triggerAlert(type: AlertType) {
        _state.value = _state.value.copy(alertType = type)
    }

    fun clearAlert() {
        _state.value = _state.value.copy(alertType = AlertType.NONE)
    }

    // Posture status updates for slouch detection
    fun updatePostureStatus(status: PostureStatus, eulerX: Float) {
        _state.value = _state.value.copy(postureStatus = status, eulerAngleX = eulerX)
    }

    // Update distraction threshold
    fun updateThreshold(minutes: Int) {
        _state.value = _state.value.copy(thresholdMinutes = minutes)
    }

    // Update total screen time
    fun updateTotalScreenTime(minutes: Int) {
        _state.value = _state.value.copy(totalScreenTimeMinutes = minutes)
    }

    // Update scan timestamps
    fun updateScanTimestamps(lastEye: Long, lastPosture: Long, nextScan: Long) {
        _state.value = _state.value.copy(
            lastEyeScan = lastEye,
            lastPostureScan = lastPosture,
            nextScheduledScan = nextScan
        )
    }

    // Request rescan from bubble
    fun requestRescan() {
        _rescanRequested.value = true
    }

    // Clear rescan request after processing
    fun clearRescanRequest() {
        _rescanRequested.value = false
    }

    // Current app tracking for chatbot context
    fun updateCurrentApp(packageName: String, appName: String) {
        _state.value = _state.value.copy(currentAppPackage = packageName, currentAppName = appName)
    }

    fun updateCurrentAppTime(minutes: Int) {
        _state.value = _state.value.copy(currentAppTimeMinutes = minutes)
    }

    fun resetCurrentAppTime() {
        _state.value = _state.value.copy(currentAppTimeMinutes = 0, currentAppPackage = "", currentAppName = "")
    }
}
