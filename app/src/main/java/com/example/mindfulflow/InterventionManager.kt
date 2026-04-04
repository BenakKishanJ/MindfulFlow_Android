package com.example.mindfulflow

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppCategory { DISTRACTION, PRODUCTIVITY, UTILITY, IGNORE }
enum class OcularHealthStatus { HEALTHY, TRACKING, STRAINED, UNKNOWN }
enum class AlertType { NONE, THRESHOLD_EXCEEDED, EYE_BREAK_REMINDER, DAILY_SUMMARY, POSTURE_ALERT, WEEKLY_POSTURE_REPORT }
enum class PostureStatus { GOOD, FAIR, POOR, UNKNOWN }

data class InterventionState(
    val currentCategory: AppCategory = AppCategory.IGNORE,
    val distractionTimeMinutes: Int = 0,
    val ocularStatus: OcularHealthStatus = OcularHealthStatus.UNKNOWN,
    val bpm: Int = 0,
    val alertType: AlertType = AlertType.NONE,
    val postureStatus: PostureStatus = PostureStatus.UNKNOWN,
    val eulerAngleX: Float = 0f
)

object InterventionManager {
    private val _state = MutableStateFlow(InterventionState())
    val state: StateFlow<InterventionState> = _state.asStateFlow()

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
}
