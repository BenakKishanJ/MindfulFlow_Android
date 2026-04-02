package com.example.mindfulflow.ui.screens

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindfulflow.repository.AppCategoryRepository
import com.example.mindfulflow.repository.ThresholdMinutes
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// Onboarding page states
sealed class OnboardingPage {
    data object Welcome : OnboardingPage()
    data object Permissions : OnboardingPage()
    data object Thresholds : OnboardingPage()
    data object CategorizationReview : OnboardingPage()
    data object Complete : OnboardingPage()
}

// Permission tracking state
data class PermissionState(
    val usageStatsGranted: Boolean = false,
    val usageStatsSkipped: Boolean = false,
    val cameraGranted: Boolean = false,
    val cameraSkipped: Boolean = false,
    val overlayGranted: Boolean = false,
    val overlaySkipped: Boolean = false
) {
    val currentStep: Int
        get() = listOf(
            usageStatsGranted || usageStatsSkipped,
            cameraGranted || cameraSkipped,
            overlayGranted || overlaySkipped
        ).indexOfFirst { !it }.takeIf { it >= 0 } ?: 3

    val allHandled: Boolean
        get() = (usageStatsGranted || usageStatsSkipped) &&
                (cameraGranted || cameraSkipped) &&
                (overlayGranted || overlaySkipped)
}

data class OnboardingState(
    val currentPage: OnboardingPage = OnboardingPage.Welcome,
    val permissionState: PermissionState = PermissionState(),
    val selectedPreset: String = AppCategoryRepository.PRESET_MODERATE,
    val customDistractionMinutes: Int? = null,
    val customTotalMinutes: Int? = null,
    val quietHoursStart: Int = 22,
    val quietHoursEnd: Int = 7,
    val isCustomizing: Boolean = false,
    val isLoading: Boolean = false
)

class OnboardingViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = AppCategoryRepository(application, com.google.firebase.firestore.FirebaseFirestore.getInstance())

    private val _state = MutableStateFlow(OnboardingState())
    val state: StateFlow<OnboardingState> = _state.asStateFlow()

    // Navigate to next page
    fun nextPage() {
        viewModelScope.launch {
            val currentState = _state.value
            val nextPage = when (currentState.currentPage) {
                OnboardingPage.Welcome -> OnboardingPage.Permissions
                OnboardingPage.Permissions -> OnboardingPage.Thresholds
                OnboardingPage.Thresholds -> OnboardingPage.CategorizationReview
                OnboardingPage.CategorizationReview -> {
                    completeOnboarding()
                    OnboardingPage.Complete
                }
                OnboardingPage.Complete -> OnboardingPage.Complete
            }
            _state.value = currentState.copy(currentPage = nextPage)
        }
    }

    // Go back to previous page
    fun previousPage() {
        val currentState = _state.value
        val prevPage = when (currentState.currentPage) {
            OnboardingPage.Permissions -> OnboardingPage.Welcome
            OnboardingPage.Thresholds -> OnboardingPage.Permissions
            OnboardingPage.CategorizationReview -> OnboardingPage.Thresholds
            else -> currentState.currentPage
        }
        _state.value = currentState.copy(currentPage = prevPage)
    }

    // Track permission granted
    fun grantPermission(permission: String) {
        val currentState = _state.value
        val updatedPermissions = when (permission) {
            "usage_stats" -> currentState.permissionState.copy(usageStatsGranted = true)
            "camera" -> currentState.permissionState.copy(cameraGranted = true)
            "overlay" -> currentState.permissionState.copy(overlayGranted = true)
            else -> currentState.permissionState
        }
        _state.value = currentState.copy(permissionState = updatedPermissions)
    }

    // Track permission skipped
    fun skipPermission(permission: String) {
        val currentState = _state.value
        val updatedPermissions = when (permission) {
            "usage_stats" -> currentState.permissionState.copy(usageStatsSkipped = true)
            "camera" -> currentState.permissionState.copy(cameraSkipped = true)
            "overlay" -> currentState.permissionState.copy(overlaySkipped = true)
            else -> currentState.permissionState
        }
        _state.value = currentState.copy(permissionState = updatedPermissions)
    }

    // Save threshold preset
    fun saveThresholdPreset(preset: String) {
        viewModelScope.launch {
            repository.saveThresholdPreset(preset)
            _state.value = _state.value.copy(
                selectedPreset = preset,
                customDistractionMinutes = null,
                customTotalMinutes = null
            )
        }
    }

    // Save custom thresholds
    fun saveCustomThresholds(distractionMinutes: Int, totalMinutes: Int) {
        viewModelScope.launch {
            repository.saveCustomThreshold(distractionMinutes, totalMinutes)
            _state.value = _state.value.copy(
                customDistractionMinutes = distractionMinutes,
                customTotalMinutes = totalMinutes
            )
        }
    }

    // Toggle custom mode
    fun toggleCustomize() {
        _state.value = _state.value.copy(isCustomizing = !_state.value.isCustomizing)
    }

    // Save quiet hours
    fun saveQuietHours(start: Int, end: Int) {
        viewModelScope.launch {
            repository.saveQuietHours(start, end)
            _state.value = _state.value.copy(quietHoursStart = start, quietHoursEnd = end)
        }
    }

    // Complete onboarding — saves flag to DataStore
    suspend fun completeOnboarding() {
        try {
            // Save threshold configuration
            if (_state.value.customDistractionMinutes != null && _state.value.customTotalMinutes != null) {
                repository.saveCustomThreshold(
                    _state.value.customDistractionMinutes!!,
                    _state.value.customTotalMinutes!!
                )
            } else {
                repository.saveThresholdPreset(_state.value.selectedPreset)
            }

            // Save quiet hours
            repository.saveQuietHours(_state.value.quietHoursStart, _state.value.quietHoursEnd)

            // Mark onboarding as complete
            repository.setOnboardingComplete(true)

            Log.d("OnboardingVM", "Onboarding completed successfully")
        } catch (e: Exception) {
            Log.e("OnboardingVM", "Error completing onboarding", e)
        }
    }

    // Update app category during onboarding review (local only, before auth)
    fun updateAppCategory(packageName: String, newCategory: String) {
        viewModelScope.launch {
            try {
                repository.updateCategoryLocal(packageName, newCategory)
                Log.d("OnboardingVM", "Updated local category for $packageName to $newCategory")
            } catch (e: Exception) {
                Log.e("OnboardingVM", "Error updating category for $packageName", e)
            }
        }
    }

    // Get threshold info for display
    fun getPresetDescription(preset: String): String {
        return when (preset) {
            AppCategoryRepository.PRESET_STRICT -> "15 min social, 2 hrs total"
            AppCategoryRepository.PRESET_RELAXED -> "60 min social, 5 hrs total"
            else -> "30 min social, 3 hrs total" // Moderate
        }
    }
}
