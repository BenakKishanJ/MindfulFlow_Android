package com.example.mindfulflow

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class AppCategory { DISTRACTION, PRODUCTIVITY, UTILITY, IGNORE }
enum class OcularHealthStatus { HEALTHY, TRACKING, STRAINED, UNKNOWN }

data class InterventionState(
    val currentCategory: AppCategory = AppCategory.IGNORE,
    val distractionTimeMinutes: Int = 0,
    val ocularStatus: OcularHealthStatus = OcularHealthStatus.UNKNOWN,
    val bpm: Int = 0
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
    
    // Helper to increment distraction time
    fun incrementDistractionTime() {
        _state.value = _state.value.copy(distractionTimeMinutes = _state.value.distractionTimeMinutes + 1)
    }
}
