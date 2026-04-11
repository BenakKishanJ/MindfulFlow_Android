package com.example.mindfulflow.repository

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.mindfulflow.BuildConfig
import com.google.ai.client.generativeai.GenerativeModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.tasks.await

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "app_categories")

class AppCategoryRepository(private val context: Context, private val firestore: FirebaseFirestore? = null) {

    companion object {
        const val TAG = "AppCategoryRepo"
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

        // Categorization
        private val LAST_CATEGORIZATION_TIME_KEY = longPreferencesKey("last_categorization_time")

        // Recommendation engine
        private val LAST_RECOMMENDATION_TIME_KEY = longPreferencesKey("last_recommendation_time")
        private val RECOMMENDATION_FEEDBACK_KEY = stringPreferencesKey("recommendation_feedback")

        // Bubble position
        private val BUBBLE_POS_X_KEY = intPreferencesKey("bubble_pos_x")
        private val BUBBLE_POS_Y_KEY = intPreferencesKey("bubble_pos_y")

        // Posture
        private val POSTURE_ENABLED_KEY = booleanPreferencesKey("posture_enabled")

        // Calibration
        private val CALIBRATION_BASELINE_KEY = floatPreferencesKey("calibration_baseline_euler_x")
        private val CALIBRATION_COMPLETED_KEY = booleanPreferencesKey("calibration_completed")

        // Posture thresholds (replaces hardcoded values in PostureFusionEngine)
        private val POSTURE_GOOD_THRESHOLD_KEY = floatPreferencesKey("posture_good_threshold")
        private val POSTURE_FAIR_THRESHOLD_KEY = floatPreferencesKey("posture_fair_threshold")

        // Posture quiet hours (separate from screen time quiet hours)
        private val POSTURE_QUIET_HOURS_START_KEY = intPreferencesKey("posture_quiet_hours_start")
        private val POSTURE_QUIET_HOURS_END_KEY = intPreferencesKey("posture_quiet_hours_end")

        // Posture alert threshold
        private val POSTURE_ALERT_THRESHOLD_KEY = intPreferencesKey("posture_alert_threshold_minutes")

        // Posture exercise suggestion tracking (to avoid spamming)
        private val POSTURE_EXERCISE_SUGGESTED_KEY = longPreferencesKey("posture_exercise_last_suggested_time")

        // Slouch count for today
        private val SLOUCH_COUNT_TODAY_KEY = intPreferencesKey("slouch_count_today")
        private val SLOUCH_COUNT_DATE_KEY = stringPreferencesKey("slouch_count_date")

        // Weekly posture report
        private val WEEKLY_POSTURE_REPORT_ENABLED_KEY = booleanPreferencesKey("weekly_posture_report_enabled")

        // Scan Settings
        private val SCAN_DURATION_KEY = intPreferencesKey("scan_duration_seconds")
        private val SCAN_INTERVAL_DISTRACTION_KEY = intPreferencesKey("scan_interval_distraction_seconds")
        private val SCAN_INTERVAL_NORMAL_KEY = intPreferencesKey("scan_interval_normal_seconds")

        // Default values
        const val PRESET_MODERATE = "moderate"
        const val PRESET_STRICT = "strict"
        const val PRESET_RELAXED = "relaxed"

        // Known app categories for local fallback (package prefix → category)
        val KNOWN_APP_CATEGORIES = mapOf(
            "com.facebook" to CATEGORY_DISTRACTION,
            "com.instagram" to CATEGORY_DISTRACTION,
            "com.twitter" to CATEGORY_DISTRACTION,
            "com.zhiliaoapp.musically" to CATEGORY_DISTRACTION,
            "com.snapchat" to CATEGORY_DISTRACTION,
            "com.reddit" to CATEGORY_DISTRACTION,
            "com.google.android.youtube" to CATEGORY_DISTRACTION,
            "com.netflix" to CATEGORY_DISTRACTION,
            "com.google.docs" to CATEGORY_PRODUCTIVITY,
            "com.google.android.apps.docs" to CATEGORY_PRODUCTIVITY,
            "com.microsoft.office" to CATEGORY_PRODUCTIVITY,
            "com.slack" to CATEGORY_PRODUCTIVITY,
            "com.todoist" to CATEGORY_PRODUCTIVITY,
            "com.notion" to CATEGORY_PRODUCTIVITY,
            "com.google.keep" to CATEGORY_PRODUCTIVITY,
            "com.whatsapp" to CATEGORY_UTILITY,
            "com.google.android.gm" to CATEGORY_UTILITY,
            "com.android.chrome" to CATEGORY_UTILITY,
            "com.google.maps" to CATEGORY_UTILITY,
            "com.android.calculator2" to CATEGORY_UTILITY,
            "com.android.calendar" to CATEGORY_UTILITY
        )
    }

    // Gemini AI model for app categorization
    private val generativeModel = GenerativeModel(
        modelName = "gemini-2.5-flash",
        apiKey = BuildConfig.GEMINI_API_KEY
    )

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
    // Priority: 1. KNOWN_APP_CATEGORIES (fallback map), 2. DataStore cache, 3. Default to UTILITY
    suspend fun getCategory(packageName: String): String {
        // First check KNOWN_APP_CATEGORIES as fallback (before checking DataStore)
        val knownMatch = KNOWN_APP_CATEGORIES.entries
            .sortedByDescending { it.key.length }
            .find { packageName.startsWith(it.key) }
        if (knownMatch != null) {
            return knownMatch.value
        }
        
        // Then check DataStore cache
        val key = stringPreferencesKey(packageName)
        return context.dataStore.data.map { preferences ->
            preferences[key] ?: CATEGORY_UTILITY
        }.first()
    }

    // Non-suspend blocking version for use in background services/loops
    // Priority: 1. KNOWN_APP_CATEGORIES (fallback map), 2. DataStore cache, 3. Default to UTILITY
    fun getCategoryBlocking(packageName: String): String {
        // First check KNOWN_APP_CATEGORIES as fallback (before checking DataStore)
        val knownMatch = KNOWN_APP_CATEGORIES.entries
            .sortedByDescending { it.key.length }
            .find { packageName.startsWith(it.key) }
        if (knownMatch != null) {
            return knownMatch.value
        }
        
        // Then check DataStore cache (blocking)
        val key = stringPreferencesKey(packageName)
        var result = CATEGORY_UTILITY
        try {
            runBlocking {
                result = context.dataStore.data.map { preferences ->
                    preferences[key] ?: CATEGORY_UTILITY
                }.first()
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error getting category from DataStore", e)
        }
        return result
    }

    // Synchronize local cache with Firestore on startup
    suspend fun syncFromFirestore(userId: String) {
        if (firestore == null) return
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
        if (firestore == null) return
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

    // --- AI App Categorization ---

    // Main entry point: try Gemini first, fall back to local heuristics
    suspend fun categorizeApps(userId: String, apps: Map<String, String>): Map<String, String> {
        val results = try {
            categorizeWithGemini(apps)
        } catch (e: Exception) {
            Log.e("AppCategoryRepo", "Gemini categorization failed, falling back to local", e)
            categorizeLocally(apps)
        }

        // Persist each result locally + Firestore
        for ((packageName, category) in results) {
            try {
                updateCategory(userId, packageName, category)
            } catch (e: Exception) {
                Log.e("AppCategoryRepo", "Error persisting category for $packageName", e)
                // Still save locally even if Firestore fails
                updateCategoryLocal(packageName, category)
            }
        }

        saveLastCategorizationTime()
        Log.d("AppCategoryRepo", "Categorized ${results.size} apps")
        return results
    }

    // Gemini-powered categorization
    private suspend fun categorizeWithGemini(apps: Map<String, String>): Map<String, String> {
        val appList = apps.entries.joinToString("\n") { "${it.value} (${it.key})" }

        val prompt = """
            You are an app categorizer for a digital wellbeing app. Categorize each app as DISTRACTION, PRODUCTIVITY, or UTILITY.

            DISTRACTION: Social media, games, streaming, entertainment apps that tend to consume time
            PRODUCTIVITY: Work, study, task management, note-taking apps that help users be productive
            UTILITY: Tools, communication, maps, calendar, email — essential daily-use apps

            Apps to categorize:
            $appList

            Return ONLY a JSON object mapping packageName to category. Example:
            {"com.instagram": "DISTRACTION", "com.google.docs": "PRODUCTIVITY", "com.whatsapp": "UTILITY"}
        """.trimIndent()

        val response = generativeModel.generateContent(prompt)
        val responseText = response.text ?: throw Exception("Empty response from Gemini")

        // Parse JSON response — extract JSON from possible markdown code blocks
        val jsonStr = responseText
            .replace("```json", "")
            .replace("```", "")
            .trim()

        val jsonObject = org.json.JSONObject(jsonStr)
        val results = mutableMapOf<String, String>()

        for (packageName in apps.keys) {
            val category = jsonObject.optString(packageName, CATEGORY_UTILITY)
            // Validate category is one of the three valid values
            results[packageName] = when (category) {
                CATEGORY_DISTRACTION, CATEGORY_PRODUCTIVITY, CATEGORY_UTILITY -> category
                else -> CATEGORY_UTILITY
            }
        }

        return results
    }

    // Local heuristic fallback using known app patterns
    private fun categorizeLocally(apps: Map<String, String>): Map<String, String> {
        return apps.mapValues { (packageName, _) ->
            // Check if any known prefix matches this package
            val matchedEntry = KNOWN_APP_CATEGORIES.entries
                .sortedByDescending { it.key.length } // Match longest prefix first
                .find { packageName.startsWith(it.key) }

            matchedEntry?.value ?: CATEGORY_UTILITY
        }
    }

    // Get apps that haven't been categorized yet (new installs)
    fun getUncategorizedApps(allApps: Map<String, String>, cachedCategories: Map<String, String>): Map<String, String> {
        return allApps.filterKeys { it !in cachedCategories }
    }

    // --- Recategorization Tracking ---

    suspend fun saveLastCategorizationTime() {
        context.dataStore.edit { preferences ->
            preferences[LAST_CATEGORIZATION_TIME_KEY] = System.currentTimeMillis()
        }
    }

    fun getLastCategorizationTime(): Flow<Long> {
        return context.dataStore.data.map { preferences ->
            preferences[LAST_CATEGORIZATION_TIME_KEY] ?: 0L
        }
    }

    // --- Recommendation Engine ---

    // Save last recommendation timestamp (for rate limiting)
    suspend fun saveLastRecommendationTime() {
        context.dataStore.edit { preferences ->
            preferences[LAST_RECOMMENDATION_TIME_KEY] = System.currentTimeMillis()
        }
    }

    // Get last recommendation timestamp
    fun getLastRecommendationTime(): Flow<Long> {
        return context.dataStore.data.map { preferences ->
            preferences[LAST_RECOMMENDATION_TIME_KEY] ?: 0L
        }
    }

    // Save recommendation feedback (thumbs up/down) as JSON map
    suspend fun saveRecommendationFeedback(recommendationId: String, isPositive: Boolean) {
        context.dataStore.edit { preferences ->
            val existing = preferences[RECOMMENDATION_FEEDBACK_KEY] ?: "{}"
            val feedbackMap = org.json.JSONObject(existing)
            feedbackMap.put(recommendationId, if (isPositive) "up" else "down")
            // 1. Keep only last 10 entries to avoid unbounded growth
            val keys = feedbackMap.keys().asSequence().toList()
            if (keys.size > 10) {
                val toRemove = keys.take(keys.size - 10)
                toRemove.forEach { feedbackMap.remove(it) }
            }
            preferences[RECOMMENDATION_FEEDBACK_KEY] = feedbackMap.toString()
        }
    }

    // Get feedback history as JSON string (for Gemini prompt context)
    fun getRecommendationFeedbackHistory(): Flow<String> {
        return context.dataStore.data.map { preferences ->
            preferences[RECOMMENDATION_FEEDBACK_KEY] ?: "{}"
        }
    }

    // --- Bubble Position Persistence ---

    suspend fun saveBubblePosition(x: Int, y: Int) {
        context.dataStore.edit { prefs ->
            prefs[BUBBLE_POS_X_KEY] = x
            prefs[BUBBLE_POS_Y_KEY] = y
        }
    }

    suspend fun getBubblePosition(): Pair<Int, Int> {
        val prefs = context.dataStore.data.first()
        val x = prefs[BUBBLE_POS_X_KEY] ?: 0
        val y = prefs[BUBBLE_POS_Y_KEY] ?: 100
        return Pair(x, y)
    }

    // --- Posture Toggle ---

    // Get posture detection enabled state, defaults to false
    fun isPostureEnabled(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[POSTURE_ENABLED_KEY] ?: false
        }
    }

    // Set posture detection enabled state
    suspend fun setPostureEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[POSTURE_ENABLED_KEY] = enabled
        }
    }

    // --- Calibration ---

    // Save calibration baseline Euler X angle
    suspend fun saveCalibrationBaseline(eulerX: Float) {
        context.dataStore.edit { preferences ->
            preferences[CALIBRATION_BASELINE_KEY] = eulerX
            preferences[CALIBRATION_COMPLETED_KEY] = true
        }
    }

    // Get calibration baseline, returns null if not calibrated
    fun getCalibrationBaseline(): Flow<Float?> {
        return context.dataStore.data.map { preferences ->
            preferences[CALIBRATION_BASELINE_KEY]
        }
    }

    // Check if calibration has been completed
    fun isCalibrationComplete(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[CALIBRATION_COMPLETED_KEY] ?: false
        }
    }

    // Reset calibration (for re-calibration)
    suspend fun resetCalibration() {
        context.dataStore.edit { preferences ->
            preferences.remove(CALIBRATION_BASELINE_KEY)
            preferences.remove(CALIBRATION_COMPLETED_KEY)
        }
    }

    // --- Posture Thresholds ---

    // Get posture thresholds, defaults match PostureFusionEngine (15° GOOD, 30° FAIR)
    fun getPostureThresholds(): Flow<PostureThresholds> {
        return context.dataStore.data.map { preferences ->
            val good = preferences[POSTURE_GOOD_THRESHOLD_KEY] ?: 15f
            val fair = preferences[POSTURE_FAIR_THRESHOLD_KEY] ?: 30f
            PostureThresholds(goodThreshold = good, fairThreshold = fair)
        }
    }

    // Save custom posture thresholds
    suspend fun savePostureThresholds(goodThreshold: Float, fairThreshold: Float) {
        context.dataStore.edit { preferences ->
            preferences[POSTURE_GOOD_THRESHOLD_KEY] = goodThreshold
            preferences[POSTURE_FAIR_THRESHOLD_KEY] = fairThreshold
        }
    }

    // --- Posture Quiet Hours ---

    // Get posture quiet hours, defaults to 22:00 - 07:00
    fun getPostureQuietHours(): Flow<Pair<Int, Int>> {
        return context.dataStore.data.map { preferences ->
            val start = preferences[POSTURE_QUIET_HOURS_START_KEY] ?: 22
            val end = preferences[POSTURE_QUIET_HOURS_END_KEY] ?: 7
            Pair(start, end)
        }
    }

    // Save posture quiet hours
    suspend fun savePostureQuietHours(startHour: Int, endHour: Int) {
        context.dataStore.edit { preferences ->
            preferences[POSTURE_QUIET_HOURS_START_KEY] = startHour
            preferences[POSTURE_QUIET_HOURS_END_KEY] = endHour
        }
    }

    // --- Posture Alert Threshold ---

    // Get posture alert threshold in minutes, defaults to 10 minutes
    fun getPostureAlertThresholdMinutes(): Flow<Int> {
        return context.dataStore.data.map { preferences ->
            preferences[POSTURE_ALERT_THRESHOLD_KEY] ?: 10
        }
    }

    // Save posture alert threshold in minutes
    suspend fun savePostureAlertThresholdMinutes(minutes: Int) {
        context.dataStore.edit { preferences ->
            preferences[POSTURE_ALERT_THRESHOLD_KEY] = minutes
        }
    }

    // --- Posture Exercise Suggestions ---

    // Get last posture exercise suggestion time, defaults to 0L (never suggested)
    fun getLastPostureExerciseSuggestionTime(): Flow<Long> {
        return context.dataStore.data.map { preferences ->
            preferences[POSTURE_EXERCISE_SUGGESTED_KEY] ?: 0L
        }
    }

    // Save current time as last posture exercise suggestion time
    suspend fun savePostureExerciseSuggestionTime() {
        context.dataStore.edit { preferences ->
            preferences[POSTURE_EXERCISE_SUGGESTED_KEY] = System.currentTimeMillis()
        }
    }

    // --- Weekly Posture Report ---

    // Get weekly posture report enabled state, defaults to true
    fun isWeeklyPostureReportEnabled(): Flow<Boolean> {
        return context.dataStore.data.map { preferences ->
            preferences[WEEKLY_POSTURE_REPORT_ENABLED_KEY] ?: true
        }
    }

    // Set weekly posture report enabled state
    suspend fun setWeeklyPostureReportEnabled(enabled: Boolean) {
        context.dataStore.edit { preferences ->
            preferences[WEEKLY_POSTURE_REPORT_ENABLED_KEY] = enabled
        }
    }

    // --- Scan Settings ---

    // Get scan duration in seconds, defaults to 15 seconds
    fun getScanDuration(): Flow<Int> {
        return context.dataStore.data.map { preferences ->
            preferences[SCAN_DURATION_KEY] ?: 15
        }
    }

    // Save scan duration (15-60 seconds)
    suspend fun saveScanDuration(seconds: Int) {
        context.dataStore.edit { preferences ->
            preferences[SCAN_DURATION_KEY] = seconds.coerceIn(15, 60)
        }
    }

    // Get scan interval when in distraction mode (30s - 2min), defaults to 120 seconds (2 min)
    fun getScanIntervalDistraction(): Flow<Int> {
        return context.dataStore.data.map { preferences ->
            preferences[SCAN_INTERVAL_DISTRACTION_KEY] ?: 120
        }
    }

    // Save distraction scan interval
    suspend fun saveScanIntervalDistraction(seconds: Int) {
        context.dataStore.edit { preferences ->
            preferences[SCAN_INTERVAL_DISTRACTION_KEY] = seconds.coerceIn(30, 120)
        }
    }

    // Get scan interval when in normal mode (1-5 min), defaults to 300 seconds (5 min)
    fun getScanIntervalNormal(): Flow<Int> {
        return context.dataStore.data.map { preferences ->
            preferences[SCAN_INTERVAL_NORMAL_KEY] ?: 300
        }
    }

    // Save normal scan interval
    suspend fun saveScanIntervalNormal(seconds: Int) {
        context.dataStore.edit { preferences ->
            preferences[SCAN_INTERVAL_NORMAL_KEY] = seconds.coerceIn(60, 300)
        }
    }

    // --- Slouch Count ---

    // Get today's slouch count, resetting if it's a new day
    fun slouchCountToday(): Flow<Int> {
        return context.dataStore.data.map { preferences ->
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

    // Increment slouch count (called when posture is detected as poor for extended period)
    suspend fun incrementSlouchCount() {
        context.dataStore.edit { preferences ->
            val today = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale.US).format(java.util.Date())
            val currentCount = preferences[SLOUCH_COUNT_TODAY_KEY] ?: 0
            preferences[SLOUCH_COUNT_TODAY_KEY] = currentCount + 1
            preferences[SLOUCH_COUNT_DATE_KEY] = today
        }
    }

    // Reset slouch count for today
    suspend fun resetSlouchCount() {
        context.dataStore.edit { preferences ->
            preferences[SLOUCH_COUNT_TODAY_KEY] = 0
        }
    }
}

// Data class for threshold minutes
data class ThresholdMinutes(val distractionMinutes: Int, val totalMinutes: Int)

// Data class for posture thresholds
data class PostureThresholds(val goodThreshold: Float, val fairThreshold: Float)
