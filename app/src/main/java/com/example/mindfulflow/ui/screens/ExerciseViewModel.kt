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
    val videoId: String, // YouTube video ID (e.g., "rPfCtJ1PX9I" from youtube.com/watch?v=rPfCtJ1PX9I)
    var isCompleted: Boolean = false
)

class ExerciseViewModel : ViewModel() {

    // 2. The Master List of Exercises with YouTube Video IDs
    private val _exercises = MutableStateFlow(
        listOf(
            // EYE CARE
            Exercise("e1", "20-20-20 Rule Guide", "Eye Care", 1, "rPfCtJ1PX9I"),
            Exercise("e2", "Palming Relaxation", "Eye Care", 2, "NIxBt_Hhf7c"),
            Exercise("e3", "Eye Rolls Exercise", "Eye Care", 1, "3uRlBpoNWz4"),

            // POSTURE
            Exercise("p1", "Neck & Shoulder Release", "Posture", 3, "in9ubCilsT8"),
            Exercise("p2", "Upper Back Mobility", "Posture", 5, "u9OQMBPrFgI"),
            Exercise("p3", "Spinal Alignment", "Posture", 4, "af9dNvQYCx0"),

            // SCREEN TIME
            Exercise("s1", "Screen Time Break Guide", "Screen Time", 2, "OwlXbUYDf0w"),
            Exercise("s2", "Digital Detox Tips", "Screen Time", 3, "grp1vZT8QkA"),
            Exercise("s3", "Mindful Phone Habits", "Screen Time", 4, "kDlHcnnBJlA"),

            // BREATHING & FOCUS
            Exercise("b1", "Box Breathing Technique", "Breathing", 2, "O_7rTqUkZhE"),
            Exercise("f1", "Quick Mindful Reset", "Focus", 3, "xxaqZ6C4Bkw")
        )
    )
    val exercises: StateFlow<List<Exercise>> = _exercises.asStateFlow()

    // 3. The Completion Logic
    fun markExerciseComplete(exerciseId: String) {
        val currentList = _exercises.value.toMutableList()
        val index = currentList.indexOfFirst { it.id == exerciseId }

        if (index != -1) {
            val updatedExercise = currentList[index].copy(isCompleted = true)
            currentList[index] = updatedExercise
            _exercises.value = currentList
        }
    }
}