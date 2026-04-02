package com.example.mindfulflow.repository

import android.content.Context
import android.util.Log
import androidx.datastore.preferences.core.intPreferencesKey
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// 1. Data model for streak information
data class StreakData(
    val currentStreak: Int,           // Consecutive days within limit, ending today or yesterday
    val longestStreak: Int,           // Best streak ever in available data
    val lastActiveDate: String?,      // Most recent date with data ("yyyy-MM-dd")
    val isWithinLimit: Boolean        // Whether today's screen time is under threshold
)

class StreakRepository(private val context: Context) {

    companion object {
        private const val TAG = "StreakRepo"
        private const val DEFAULT_THRESHOLD_MS = 14_400_000L // 4 hours in milliseconds
        private val THRESHOLD_TOTAL_KEY = intPreferencesKey("threshold_total_minutes")
    }

    private val analyticsRepository = AnalyticsRepository(context)

    // 2. Read the user's screen time threshold from DataStore
    //    Returns threshold in milliseconds, defaults to 4 hours if not set
    suspend fun getScreenTimeThresholdMs(): Long {
        return try {
            val preferences = context.dataStore.data.first()
            val totalMinutes = preferences[THRESHOLD_TOTAL_KEY]
            if (totalMinutes != null && totalMinutes > 0) {
                totalMinutes * 60 * 1000L
            } else {
                DEFAULT_THRESHOLD_MS
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error reading threshold, using default", e)
            DEFAULT_THRESHOLD_MS
        }
    }

    // 3. Calculate current and longest streaks from DailyAggregate data
    suspend fun calculateStreak(): StreakData {
        val thresholdMs = getScreenTimeThresholdMs()
        val dailyAggregates = analyticsRepository.getLastNDays(90)

        if (dailyAggregates.isEmpty()) {
            Log.d(TAG, "No daily aggregate data available, returning empty streak")
            return StreakData(
                currentStreak = 0,
                longestStreak = 0,
                lastActiveDate = null,
                isWithinLimit = true
            )
        }

        // Build a map of date -> totalScreenTimeMs for quick lookup
        val dateToScreenTime = dailyAggregates.associate { it.date to it.totalScreenTimeMs }

        // Determine the most recent active date
        val lastActiveDate = dailyAggregates.maxByOrNull { it.date }?.date

        // Check if today is within limit (if today has data)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val today = dateFormat.format(Calendar.getInstance().time)
        val todayScreenTime = dateToScreenTime[today]
        val isWithinLimit = todayScreenTime?.let { it < thresholdMs } ?: true

        // Calculate current streak: walk backward from today (or yesterday if no today data)
        val calendar = Calendar.getInstance()
        val startDate = if (todayScreenTime != null) {
            calendar.time // today
        } else {
            calendar.add(Calendar.DAY_OF_YEAR, -1)
            calendar.time // yesterday
        }

        var currentStreak = 0
        var longestStreak = 0
        var tempStreak = 0

        // Walk backward through 90 days to find longest streak
        calendar.time = startDate
        for (i in 0 until 90) {
            val dateStr = dateFormat.format(calendar.time)
            val screenTime = dateToScreenTime[dateStr]

            if (screenTime != null) {
                if (screenTime < thresholdMs) {
                    tempStreak++
                    if (tempStreak > longestStreak) {
                        longestStreak = tempStreak
                    }
                } else {
                    // Over limit — streak broken
                    tempStreak = 0
                }
            } else {
                // No data for this day — streak broken
                tempStreak = 0
            }

            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }

        // Current streak: count consecutive days within limit from the start date going backward
        calendar.time = startDate
        for (i in 0 until 90) {
            val dateStr = dateFormat.format(calendar.time)
            val screenTime = dateToScreenTime[dateStr]

            if (screenTime != null && screenTime < thresholdMs) {
                currentStreak++
            } else {
                break
            }

            calendar.add(Calendar.DAY_OF_YEAR, -1)
        }

        Log.d(
            TAG,
            "Streak calculated: current=$currentStreak, longest=$longestStreak, lastActive=$lastActiveDate, withinLimit=$isWithinLimit"
        )

        return StreakData(
            currentStreak = currentStreak,
            longestStreak = longestStreak,
            lastActiveDate = lastActiveDate,
            isWithinLimit = isWithinLimit
        )
    }
}
