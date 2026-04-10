package com.example.mindfulflow.repository

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

private val Context.postureDataStore: DataStore<Preferences> by preferencesDataStore(name = "posture_history")

/**
 * Repository for managing posture history data in Firestore and local DataStore.
 * 
 * Stores posture snapshots for historical analysis and tracks slouch counts.
 */
class PostureHistoryRepository(
    private val context: Context,
    private val firestore: FirebaseFirestore
) {
    companion object {
        private const val TAG = "PostureHistoryRepo"
        
        // Firestore collection paths
        private const val COLLECTION_POSTURE_HISTORY = "posture_history"
        
        // DataStore keys
        private val SLOUCH_COUNT_TODAY_KEY = intPreferencesKey("slouch_count_today")
        private val SLOUCH_COUNT_DATE_KEY = stringPreferencesKey("slouch_count_date")
        private val CALIBRATION_BASELINE_KEY = floatPreferencesKey("calibration_baseline_euler_x")
    }

    // --- Firestore Operations ---

    /**
     * Save a posture snapshot to Firestore.
     * Stored at: users/{userId}/posture_history/{timestamp}
     */
    suspend fun savePostureSnapshot(userId: String, snapshot: PostureSnapshot): Boolean {
        return try {
            val docRef = firestore
                .collection("users")
                .document(userId)
                .collection(COLLECTION_POSTURE_HISTORY)
                .document(snapshot.timestamp.toString())
            
            docRef.set(
                mapOf(
                    "score" to snapshot.score,
                    "status" to snapshot.status,
                    "angle" to snapshot.angle,
                    "slouchDurationSeconds" to snapshot.slouchDurationSeconds,
                    "timestamp" to snapshot.timestamp
                )
            ).await()
            Log.d(TAG, "Saved posture snapshot for user $userId at ${snapshot.timestamp}")
            true
        } catch (e: Exception) {
            Log.e(TAG, "Error saving posture snapshot", e)
            false
        }
    }

    /**
     * Get posture history for a user over specified days.
     * Returns Flow of List of PostureSnapshot sorted by timestamp descending.
     */
    fun getPostureHistory(userId: String, days: Int): Flow<List<PostureSnapshot>> = flow {
        try {
            val cutoffTime = System.currentTimeMillis() - (days * 24 * 60 * 60 * 1000L)
            
            val snapshot = firestore
                .collection("users")
                .document(userId)
                .collection(COLLECTION_POSTURE_HISTORY)
                .whereGreaterThan("timestamp", cutoffTime)
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .get()
                .await()
            
            val snapshots = snapshot.documents.mapNotNull { doc ->
                try {
                    PostureSnapshot(
                        score = doc.getLong("score")?.toInt() ?: 0,
                        status = doc.getString("status") ?: "UNKNOWN",
                        angle = doc.getDouble("angle")?.toFloat() ?: 0f,
                        slouchDurationSeconds = doc.getLong("slouchDurationSeconds")?.toInt() ?: 0,
                        timestamp = doc.getLong("timestamp") ?: 0L
                    )
                } catch (e: Exception) {
                    Log.e(TAG, "Error parsing snapshot", e)
                    null
                }
            }
            
            emit(snapshots)
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching posture history", e)
            emit(emptyList())
        }
    }

    /**
     * Get daily averaged scores for the past N days.
     * Useful for chart display.
     */
    fun getDailyAveragedScores(userId: String, days: Int): Flow<List<Float>> {
        return getPostureHistory(userId, days).map { snapshots ->
            // Group by day and average scores
            val byDay = snapshots.groupBy { snapshot ->
                val cal = java.util.Calendar.getInstance()
                cal.timeInMillis = snapshot.timestamp
                "${cal.get(java.util.Calendar.YEAR)}-${cal.get(java.util.Calendar.MONTH)}-${cal.get(java.util.Calendar.DAY_OF_MONTH)}"
            }
            
            byDay.map { (_, daySnapshots) ->
                daySnapshots.map { it.score.toFloat() }.average().toFloat()
            }.reversed() // Oldest to newest
        }
    }

    // --- Local DataStore Operations ---

    /**
     * Get today's slouch count, resetting if it's a new day.
     */
    fun getSlouchCountToday(): Flow<Int> {
        return context.postureDataStore.data.map { preferences ->
            val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
            val storedDate = preferences[SLOUCH_COUNT_DATE_KEY]
            if (storedDate == today) {
                preferences[SLOUCH_COUNT_TODAY_KEY] ?: 0
            } else {
                // Reset count for new day
                0
            }
        }
    }

    /**
     * Increment slouch count - called when poor posture is detected.
     */
    suspend fun incrementSlouchCount() {
        context.postureDataStore.edit { preferences ->
            val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
            val currentCount = preferences[SLOUCH_COUNT_TODAY_KEY] ?: 0
            preferences[SLOUCH_COUNT_TODAY_KEY] = currentCount + 1
            preferences[SLOUCH_COUNT_DATE_KEY] = today
        }
    }

    /**
     * Reset slouch count for today.
     */
    suspend fun resetSlouchCount() {
        context.postureDataStore.edit { preferences ->
            preferences[SLOUCH_COUNT_TODAY_KEY] = 0
        }
    }

    /**
     * Save calibration baseline value.
     */
    suspend fun saveCalibrationBaseline(eulerX: Float) {
        context.postureDataStore.edit { preferences ->
            preferences[CALIBRATION_BASELINE_KEY] = eulerX
        }
    }

    /**
     * Get calibration baseline value.
     */
    fun getCalibrationBaseline(): Flow<Float?> {
        return context.postureDataStore.data.map { preferences ->
            preferences[CALIBRATION_BASELINE_KEY]
        }
    }
}

/**
 * Data class representing a posture snapshot.
 */
data class PostureSnapshot(
    val score: Int,
    val status: String,
    val angle: Float,
    val slouchDurationSeconds: Int,
    val timestamp: Long
)