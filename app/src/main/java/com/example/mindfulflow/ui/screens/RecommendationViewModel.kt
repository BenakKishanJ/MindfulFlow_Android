package com.example.mindfulflow.ui.screens

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.Recommendation
import com.example.mindfulflow.RecommendationEngine
import com.example.mindfulflow.repository.AppCategoryRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class RecommendationViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "RecommendationVM"
        // 1. Rate limit: 30 minutes between recommendations
        private const val RATE_LIMIT_MS = 30 * 60 * 1000L
    }

    private val engine = RecommendationEngine()
    private val repository = AppCategoryRepository(application, FirebaseFirestore.getInstance())

    // 2. Exposed state
    private val _currentRecommendation = MutableStateFlow<Recommendation?>(null)
    val currentRecommendation: StateFlow<Recommendation?> = _currentRecommendation.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    // 3. Exercise data for local fallback (same exercises from ExerciseViewModel)
    private val exerciseList = listOf(
        Exercise("e1", "The 20-20-20 Rule Guide", "Eye Care", 1, ""),
        Exercise("e2", "Eye Palming Relaxation", "Eye Care", 2, ""),
        Exercise("p1", "Neck & Shoulder Release", "Posture", 3, ""),
        Exercise("p2", "Upper Back Mobility", "Posture", 5, ""),
        Exercise("b1", "Box Breathing Technique", "Breathing", 2, ""),
        Exercise("f1", "Quick Mindful Reset", "Focus", 3, "")
    )

    // 4. Load a recommendation: checks rate limit, tries Gemini, falls back locally
    fun loadRecommendation() {
        viewModelScope.launch {
            try {
                // 5. Rate limit check
                val lastTime = repository.getLastRecommendationTime().first()
                val now = System.currentTimeMillis()
                if (now - lastTime < RATE_LIMIT_MS) {
                    Log.d(TAG, "Rate limited — skipping recommendation (last was ${now - lastTime}ms ago)")
                    return@launch
                }

                _isLoading.value = true

                // 6. Gather user state from InterventionManager
                val userState = InterventionManager.state.value
                val distractionMinutes = userState.distractionTimeMinutes
                val blinkBpm = userState.bpm
                val ocularStatus = userState.ocularStatus.name
                val currentCategory = userState.currentCategory.name

                // 7. Get feedback history for prompt context
                val feedbackHistory = repository.getRecommendationFeedbackHistory().first()

                // 8. Try Gemini first
                val recommendation = engine.generateRecommendation(
                    distractionTimeMinutes = distractionMinutes,
                    blinkRateBpm = blinkBpm,
                    ocularStatus = ocularStatus,
                    currentCategory = currentCategory,
                    exerciseHistory = emptyList(), // TODO (Phase 5): populate from exercise completion data
                    feedbackHistory = feedbackHistory
                )

                // 9. Fallback to local if Gemini fails
                val result = recommendation ?: engine.generateLocalRecommendation(
                    distractionTimeMinutes = distractionMinutes,
                    blinkRateBpm = blinkBpm,
                    ocularStatus = ocularStatus,
                    exercises = exerciseList
                )

                _currentRecommendation.value = result
                repository.saveLastRecommendationTime()
                Log.d(TAG, "Recommendation loaded: ${result.title}")
            } catch (e: Exception) {
                Log.e(TAG, "Error loading recommendation", e)
                // 10. Last resort: generate a local recommendation even on unexpected errors
                val fallback = engine.generateLocalRecommendation(
                    distractionTimeMinutes = InterventionManager.state.value.distractionTimeMinutes,
                    blinkRateBpm = InterventionManager.state.value.bpm,
                    ocularStatus = InterventionManager.state.value.ocularStatus.name,
                    exercises = exerciseList
                )
                _currentRecommendation.value = fallback
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 11. Submit thumbs up/down feedback
    fun submitFeedback(recommendationId: String, isPositive: Boolean) {
        viewModelScope.launch {
            try {
                repository.saveRecommendationFeedback(recommendationId, isPositive)
                Log.d(TAG, "Feedback submitted for $recommendationId: ${if (isPositive) "up" else "down"}")
            } catch (e: Exception) {
                Log.e(TAG, "Error saving feedback", e)
            }
        }
    }

    // 12. Dismiss current recommendation
    fun dismissRecommendation() {
        _currentRecommendation.value = null
    }
}
