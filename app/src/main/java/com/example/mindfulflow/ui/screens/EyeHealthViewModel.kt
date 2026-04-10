package com.example.mindfulflow.ui.screens

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.InterventionState
import com.example.mindfulflow.OcularHealthStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.text.NumberFormat

class EyeHealthViewModel(
    private val profileViewModel: ProfileViewModel
) : ViewModel() {

    private val _totalBlinks = MutableStateFlow(0)

    val ocularState: StateFlow<InterventionState> = InterventionManager.state

    val bpm: Int
        get() = ocularState.value.bpm

    val ocularStatusFromState: OcularHealthStatus
        get() = ocularState.value.ocularStatus

    val totalBlinks: Int
        get() = _totalBlinks.value

    val totalBlinksFormatted: String
        get() = NumberFormat.getInstance().format(_totalBlinks.value)

    val ocularStatus: OcularHealthStatus
        get() = ocularState.value.ocularStatus

    val statusText: String
        get() = when (ocularStatus) {
            OcularHealthStatus.HEALTHY -> "Healthy"
            OcularHealthStatus.STRAINED -> "Eye Strain"
            OcularHealthStatus.TRACKING -> "Tracking..."
            OcularHealthStatus.UNKNOWN -> "Not Tracking"
        }

    val confidence: String
        get() {
            val bpm = ocularState.value.bpm
            return when {
                bpm <= 0 -> "Low"
                bpm in 12..20 -> "High"
                else -> "Medium"
            }
        }

    val nextSessionTime: String
        get() {
            val nextScan = ocularState.value.nextScheduledScan
            if (nextScan <= 0L) return "Starting soon..."
            val now = System.currentTimeMillis()
            val diff = nextScan - now
            if (diff <= 0L) return "Starting soon..."
            val minutes = (diff / 60000).toInt()
            return when {
                minutes < 60 -> "in $minutes min"
                minutes < 120 -> "in 1 hr ${minutes % 60} min"
                else -> "in ${minutes / 60} hr ${minutes % 60} min"
            }
        }

    val isTrackingEnabled: StateFlow<Boolean> = profileViewModel.isTrackingEnabled

    init {
        viewModelScope.launch {
            ocularState.collect { state ->
                if (state.bpm > 0) {
                    _totalBlinks.value += 1
                }
            }
        }
    }

    fun startTracking(context: Context) {
        profileViewModel.toggleTracking(context, true)
    }

    fun stopTracking(context: Context) {
        profileViewModel.toggleTracking(context, false)
    }
}