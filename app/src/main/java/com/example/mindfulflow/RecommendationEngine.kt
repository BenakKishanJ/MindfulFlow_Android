package com.example.mindfulflow

import com.example.mindfulflow.BuildConfig
import com.example.mindfulflow.ui.screens.Exercise
import com.google.ai.client.generativeai.GenerativeModel
import android.util.Log
import org.json.JSONObject
import java.util.UUID

// 1. Data model for a single recommendation
data class Recommendation(
    val id: String,
    val title: String,
    val message: String,
    val suggestedExerciseId: String? = null,
    val suggestedExerciseTitle: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

// 2. The recommendation engine: Gemini-powered with local fallback
class RecommendationEngine {

    companion object {
        private const val TAG = "RecommendationEngine"
    }

    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

    // 3. Gemini-powered recommendation with user context
    suspend fun generateRecommendation(
        distractionTimeMinutes: Int,
        blinkRateBpm: Int,
        ocularStatus: String,
        currentCategory: String,
        exerciseHistory: List<String>,
        feedbackHistory: String
    ): Recommendation? {
        return try {
            // Build the exercise list for the system prompt
            val exerciseListJson = buildExerciseListJson()

            // 4. System instruction with exercise context
            val systemInstruction = """
                You are a digital wellbeing coach for the MindfulFlow app. Based on the user's current state, provide ONE personalized, actionable recommendation. If the user has been staring at the screen for a while, suggest a specific exercise. Keep recommendations to 1-2 sentences. Return ONLY JSON in this exact format: {"title": "short title", "message": "recommendation text", "suggestedExerciseId": "exercise id or null"}. Available exercises: $exerciseListJson
            """.trimIndent()

            // 5. User prompt with actual data
            val userPrompt = """
                User state: Screen time today: ${distractionTimeMinutes}min, Blink rate: $blinkRateBpm BPM ($ocularStatus), Currently in: $currentCategory app. Exercise history: ${exerciseHistory.joinToString(", ").ifEmpty { "none" }}. Previous feedback: ${feedbackHistory.ifEmpty { "none" }}
            """.trimIndent()

            Log.d(TAG, "Generating recommendation with Gemini...")
            val response = generativeModel.generateContent(systemInstruction + "\n\n" + userPrompt)
            val responseText = response.text

            if (responseText.isNullOrBlank()) {
                Log.e(TAG, "Empty response from Gemini")
                return null
            }

            // 6. Parse JSON from response (strip markdown code blocks if present)
            val jsonStr = responseText
                .replace("```json", "")
                .replace("```", "")
                .trim()

            val jsonObject = JSONObject(jsonStr)
            val title = jsonObject.optString("title", "Wellbeing Tip")
            val message = jsonObject.optString("message", "Take a moment to check in with yourself.")
            val suggestedExerciseId = jsonObject.optString("suggestedExerciseId", "").takeIf { it.isNotBlank() }

            Log.d(TAG, "Gemini recommendation: $title")
            Recommendation(
                id = UUID.randomUUID().toString(),
                title = title,
                message = message,
                suggestedExerciseId = suggestedExerciseId
            )
        } catch (e: Exception) {
            Log.e(TAG, "Failed to generate recommendation with Gemini", e)
            null
        }
    }

    // 7. Local heuristic fallback based on user state
    fun generateLocalRecommendation(
        distractionTimeMinutes: Int,
        blinkRateBpm: Int,
        ocularStatus: String,
        exercises: List<Exercise>
    ): Recommendation {
        return when {
            // Priority 1: Eye health — suggest eye care exercise
            ocularStatus == "STRAINED" -> {
                val eyeExercise = exercises.find { it.category == "Eye Care" }
                Recommendation(
                    id = UUID.randomUUID().toString(),
                    title = "Give Your Eyes a Break",
                    message = if (eyeExercise != null) {
                        "Your eyes look strained. Try the ${eyeExercise.title} exercise to give them a break."
                    } else {
                        "Your eyes look strained. Try closing them for 20 seconds and looking at something far away."
                    },
                    suggestedExerciseId = eyeExercise?.id,
                    suggestedExerciseTitle = eyeExercise?.title
                )
            }

            // Priority 2: High distraction — suggest breathing exercise
            distractionTimeMinutes > 45 -> {
                val breathingExercise = exercises.find { it.category == "Breathing" }
                Recommendation(
                    id = UUID.randomUUID().toString(),
                    title = "Time for a Reset",
                    message = if (breathingExercise != null) {
                        "You've been in distraction apps for $distractionTimeMinutes minutes. A quick ${breathingExercise.title} can help you reset."
                    } else {
                        "You've been in distraction apps for $distractionTimeMinutes minutes. Take a few deep breaths to reset."
                    },
                    suggestedExerciseId = breathingExercise?.id,
                    suggestedExerciseTitle = breathingExercise?.title
                )
            }

            // Priority 3: Moderate distraction — suggest posture exercise
            distractionTimeMinutes > 30 -> {
                val postureExercise = exercises.find { it.category == "Posture" }
                Recommendation(
                    id = UUID.randomUUID().toString(),
                    title = "Check Your Posture",
                    message = if (postureExercise != null) {
                        "Take a moment to check your posture with the ${postureExercise.title} exercise."
                    } else {
                        "Take a moment to check your posture and stretch."
                    },
                    suggestedExerciseId = postureExercise?.id,
                    suggestedExerciseTitle = postureExercise?.title
                )
            }

            // Default: generic wellbeing tip
            else -> Recommendation(
                id = UUID.randomUUID().toString(),
                title = "You're Doing Great",
                message = "You're doing well! Remember to take regular breaks and stay hydrated."
            )
        }
    }

    // 8. Build a compact JSON array of exercises for the Gemini prompt
    private fun buildExerciseListJson(): String {
        // We provide a minimal set of exercises for Gemini to reference
        return """[
            {"id": "e1", "title": "The 20-20-20 Rule Guide", "category": "Eye Care"},
            {"id": "e2", "title": "Eye Palming Relaxation", "category": "Eye Care"},
            {"id": "p1", "title": "Neck & Shoulder Release", "category": "Posture"},
            {"id": "p2", "title": "Upper Back Mobility", "category": "Posture"},
            {"id": "b1", "title": "Box Breathing Technique", "category": "Breathing"},
            {"id": "f1", "title": "Quick Mindful Reset", "category": "Focus"}
        ]"""
    }
}
