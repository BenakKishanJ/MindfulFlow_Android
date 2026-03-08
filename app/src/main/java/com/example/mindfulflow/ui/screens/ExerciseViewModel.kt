package com.example.mindfulflow.ui.screens

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// 1. The Data Model
data class Exercise(
    val id: String,
    val title: String,
    val category: String,
    val durationMin: Int,
    val videoUrl: String,
    var isCompleted: Boolean = false // We will update this when the video ends!
)

class ExerciseViewModel : ViewModel() {

    // 2. The Master List of Exercises
    private val _exercises = MutableStateFlow(
        listOf(
            // EYE CARE
            Exercise("e1", "The 20-20-20 Rule Guide", "Eye Care", 1, "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"),
            Exercise("e2", "Eye Palming Relaxation", "Eye Care", 2, "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"),

            // POSTURE
            Exercise("p1", "Neck & Shoulder Release", "Posture", 3, "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerFun.mp4"),
            Exercise("p2", "Upper Back Mobility", "Posture", 5, "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerJoyrides.mp4"),

            // BREATHING & FOCUS
            Exercise("b1", "Box Breathing Technique", "Breathing", 2, "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerMeltdowns.mp4"),
            Exercise("f1", "Quick Mindful Reset", "Focus", 3, "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4")
        )
    )
    val exercises: StateFlow<List<Exercise>> = _exercises.asStateFlow()

    // 3. The Completion Logic
    // We call this function exactly when the ExoPlayer reaches STATE_ENDED
    fun markExerciseComplete(exerciseId: String) {
        val currentList = _exercises.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == exerciseId }

        if (index != -1) {
            // Update the item to be completed
            val updatedExercise = currentList[index].copy(isCompleted = true)
            currentList[index] = updatedExercise
            _exercises.value = currentList

            // TODO (Phase 5): Here is where we will eventually sync this status to Firebase Firestore!
        }
    }
}