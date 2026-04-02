package com.example.mindfulflow.repository

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_categories")

class AppCategoryRepository(private val context: Context, private val firestore: FirebaseFirestore) {

    companion object {
        const val COLLECTION_PATH = "app_categories"
        
        // Categories
        const val CATEGORY_DISTRACTION = "DISTRACTION"
        const val CATEGORY_PRODUCTIVITY = "PRODUCTIVITY"
        const val CATEGORY_UTILITY = "UTILITY"
        
        // Preferences Keys
        private val TRACKING_ENABLED_KEY = booleanPreferencesKey("tracking_enabled")
        private val DISTRACTION_TIME_KEY = longPreferencesKey("distraction_time_minutes")
        private val ONBOARDING_COMPLETE_KEY = booleanPreferencesKey("onboarding_complete")
        
        // Threshold Configuration Keys
        private val THRESHOLD_PRESET_KEY = stringPreferencesKey("threshold_preset")
        private val THRESHOLD_DISTRACTION_KEY = intPreferencesKey("threshold_distraction_minutes")
        private val THRESHOLD_TOTAL_KEY = intPreferencesKey("threshold_total_minutes")
        private val QUIET_HOURS_START_KEY = intPreferencesKey("quiet_hours_start")
        private val QUIET_HOURS_END_KEY = intPreferencesKey("quiet_hours_end")
        private val DAILY_NUDGE_CAP_KEY = intPreferencesKey("daily_nudge_cap")
        
        // Snooze
        private val SNOOZE_END_TIME_KEY = longPreferencesKey("snooze_end_time")
        
        // Default values
        const val PRESET_MODERATE = "moderate"
        const val PRESET_STRICT = "strict"
        const val PRESET_RELAXED = "relaxed"
    }

    // Get Total Distraction Time
    fun getDistractionTime(): Flow<Long> {
        return context.dataStore.data.map { preferences ->
            preferences[DISTRACTION_TIME_KEY] ?: 0L
        }
    }

    // Save Total Distraction Time
    suspend fun saveDistractionTime(minutes: Long) {
        context.dataStore.edit { preferences ->
            preferences[DISTRACTION_TIME_KEY] = minutes
        }
    }

    // Fetches category for a specific package from local cache (Flow for UI)
    fun getCategoryFlow(packageName: String): Flow<String> {
        val key = stringPreferencesKey(packageName)
        return context.dataStore.data.map { preferences ->
            preferences[key] ?: CATEGORY_UTILITY
        }
    }

    // Synchronous fetch for background service (Blocking)
    suspend fun getCategory(packageName: String): String {
        val key = stringPreferencesKey(packageName)
        return context.dataStore.data.map { preferences ->
            preferences[key] ?: CATEGORY_UTILITY
        }.first() // Collect the first value immediately
    }

    // Synchronize local cache with Firestore on startup
    suspend fun syncFromFirestore(userId: String) {
        try {
            val snapshot = firestore.collection("users").document(userId).collection(COLLECTION_PATH).get().await()
            context.dataStore.edit { preferences ->
                // Clear existing cache to remove outdated entries
                // Note: In a real app, you might want to be more careful here to not wipe non-category prefs
                // For simplicity, we are clearing only category keys or just updating based on snapshot
                
                snapshot.documents.forEach { doc ->
                    val pkg = doc.id
                    val cat = doc.getString("category")
                    if (cat != null) {
                        preferences[stringPreferencesKey(pkg)] = cat
                    }
                }
            }
        } catch (e: Exception) {
            Log.e("AppCategoryRepo", "Error syncing from Firestore", e)
        }
    }

    // Update category locally and in Firestore
    suspend fun updateCategory(userId: String, packageName: String, category: String) {
        // Update Local Cache
        context.dataStore.edit { preferences ->
            if (category == CATEGORY_UTILITY) {
                // If utility, remove from cache (default behavior)
                preferences.remove(stringPreferencesKey(packageName))
            } else {
                preferences[stringPreferencesKey(packageName)] = category
            }
        }

        // Update Firestore
        val docRef = firestore.collection("users").document(userId).collection(COLLECTION_PATH).document(packageName)
        if (category == CATEGORY_UTILITY) {
            docRef.delete() // Remove from Firestore if utility (defaults to it)
        } else {
            docRef.set(mapOf("category" to category, "timestamp" to System.currentTimeMillis()))
        }
    }

    // Update category locally only (used during onboarding before auth)
    suspend fun updateCategoryLocal(packageName: String, category: String) {
        context.dataStore.edit { preferences ->
            if (category == CATEGORY_UTILITY) {
                preferences.remove(stringPreferencesKey(packageName))
            } else {
                preferences[stringPreferencesKey(packageName)] = category
            }
        }
    }

    // Get all categories as a map (for quick lookups in ViewModel)
    fun getAllCategories(): Flow<Map<String, String>> {
        return context.dataStore.data.map { prefs ->
            prefs.asMap()
                .filter { it.value is String } // Ensure only String values are included
                .mapKeys { it.key.name }
                .mapValues { it.value as String }
        }
    }

    // Tracking Preference
    fun isTrackingEnabled(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[TRACKING_ENABLED_KEY] ?: true // Default to true
        }
    }

    suspend fun setTrackingEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[TRACKING_ENABLED_KEY] = enabled
        }
    }

    // --- Onboarding Completion ---
    fun isOnboardingComplete(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[ONBOARDING_COMPLETE_KEY] ?: false
        }
    }

    suspend fun setOnboardingComplete(complete: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[ONBOARDING_COMPLETE_KEY] = complete
        }
    }

    // --- Threshold Configuration ---

    // Save threshold preset (strict/moderate/relaxed)
    suspend fun saveThresholdPreset(preset: String) {
        context.dataStore.edit { preferences ->
            preferences[THRESHOLD_PRESET_KEY] = preset
        }
    }

    // Get threshold preset, defaults to moderate
    fun getThresholdPreset(): Flow<String> {
        return context.dataStore.data.map { preferences ->
            preferences[THRESHOLD_PRESET_KEY] ?: PRESET_MODERATE
        }
    }

    // Get threshold minutes based on preset or custom override
    fun getThresholdMinutes(): Flow<ThresholdMinutes> {
        return context.dataStore.data.map { preferences ->
            val preset = preferences[THRESHOLD_PRESET_KEY] ?: PRESET_MODERATE
            val customDistraction = preferences[THRESHOLD_DISTRACTION_KEY]
            val customTotal = preferences[THRESHOLD_TOTAL_KEY]
            
            // If custom values are set, use them
            if (customDistraction != null && customTotal != null) {
                ThresholdMinutes(distractionMinutes = customDistraction, totalMinutes = customTotal)
            } else {
                // Use preset defaults
                when (preset) {
                    PRESET_STRICT -> ThresholdMinutes(distractionMinutes = 15, totalMinutes = 120)
                    PRESET_RELAXED -> ThresholdMinutes(distractionMinutes = 60, totalMinutes = 300)
                    else -> ThresholdMinutes(distractionMinutes = 30, totalMinutes = 180) // Moderate
                }
            }
        }
    }

    // Save custom threshold values (overrides preset)
    suspend fun saveCustomThreshold(distractionMinutes: Int, totalMinutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[THRESHOLD_DISTRACTION_KEY] = distractionMinutes
            preferences[THRESHOLD_TOTAL_KEY] = totalMinutes
        }
    }

    // Get quiet hours (start hour, end hour), defaults to 22:00 - 07:00
    fun getQuietHours(): Flow<Pair<Int, Int>> {
        return context.dataStore.data.map { preferences ->
            val start = preferences[QUIET_HOURS_START_KEY] ?: 22
            val end = preferences[QUIET_HOURS_END_KEY] ?: 7
            Pair(start, end)
        }
    }

    // Save quiet hours
    suspend fun saveQuietHours(startHour: Int, endHour: Int) {
        context.dataStore.edit { preferences ->
            preferences[QUIET_HOURS_START_KEY] = startHour
            preferences[QUIET_HOURS_END_KEY] = endHour
        }
    }

    // Get daily nudge cap, defaults to 5
    fun getNudgeCap(): Flow<Int> {
        return context.dataStore.data.map { preferences ->
            preferences[DAILY_NUDGE_CAP_KEY] ?: 5
        }
    }

    // Save daily nudge cap
    suspend fun saveNudgeCap(cap: Int) {
        context.dataStore.edit { preferences ->
            preferences[DAILY_NUDGE_CAP_KEY] = cap
        }
    }

    // --- Snooze ---
    fun getSnoozeEndTime(): Flow<Long> {
        return context.dataStore.data.map { preferences ->
            preferences[SNOOZE_END_TIME_KEY] ?: 0L
        }
    }

    suspend fun saveSnoozeEndTime(endTime: Long) {
        context.dataStore.edit { preferences ->
            preferences[SNOOZE_END_TIME_KEY] = endTime
        }
    }
}

// Data class for threshold minutes
data class ThresholdMinutes(val distractionMinutes: Int, val totalMinutes: Int)
