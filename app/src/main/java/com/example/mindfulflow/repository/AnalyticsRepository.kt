package com.example.mindfulflow.repository

import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

// 1. Data model for daily aggregated analytics
data class DailyAggregate(
    val date: String,           // "yyyy-MM-dd"
    val totalScreenTimeMs: Long,
    val blinkRateAvg: Float,
    val blinkCount: Int,
    val categoryBreakdown: Map<String, Long>  // category -> ms
)

class AnalyticsRepository(private val context: Context) {

    companion object {
        private const val TAG = "AnalyticsRepo"
        private const val DAILY_STATS_PREFIX = "daily_stats_"
    }

    // 2. Store a daily aggregate in DataStore
    suspend fun storeDailyAggregate(aggregate: DailyAggregate) {
        val key = stringPreferencesKey(DAILY_STATS_PREFIX + aggregate.date)
        val jsonString = serializeDailyAggregate(aggregate)
        context.dataStore.edit { preferences ->
            preferences[key] = jsonString
        }
        Log.d(TAG, "Stored daily aggregate for ${aggregate.date}")
    }

    // 3. Retrieve a single day's aggregate, returns null if not found
    suspend fun getDailyAggregate(date: String): DailyAggregate? {
        val key = stringPreferencesKey(DAILY_STATS_PREFIX + date)
        val preferences = context.dataStore.data.first()
        val jsonString = preferences[key] ?: return null
        return try {
            deserializeDailyAggregate(date, jsonString)
        } catch (e: Exception) {
            Log.e(TAG, "Error deserializing aggregate for $date", e)
            null
        }
    }

    // 4. Get aggregates for a date range (inclusive)
    suspend fun getAggregatesForRange(startDate: String, endDate: String): List<DailyAggregate> {
        val results = mutableListOf<DailyAggregate>()
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val start = dateFormat.parse(startDate) ?: return emptyList()
        val end = dateFormat.parse(endDate) ?: return emptyList()

        val calendar = Calendar.getInstance()
        calendar.time = start

        while (!calendar.time.after(end)) {
            val dateStr = dateFormat.format(calendar.time)
            val aggregate = getDailyAggregate(dateStr)
            if (aggregate != null) {
                results.add(aggregate)
            }
            calendar.add(Calendar.DAY_OF_YEAR, 1)
        }

        return results.sortedBy { it.date }
    }

    // 5. Convenience method: get last N days of aggregates
    suspend fun getLastNDays(n: Int): List<DailyAggregate> {
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val calendar = Calendar.getInstance()
        val endDate = dateFormat.format(calendar.time)

        calendar.add(Calendar.DAY_OF_YEAR, -(n - 1))
        val startDate = dateFormat.format(calendar.time)

        return getAggregatesForRange(startDate, endDate)
    }

    // --- Serialization helpers ---

    private fun serializeDailyAggregate(aggregate: DailyAggregate): String {
        val json = JSONObject()
        json.put("totalScreenTimeMs", aggregate.totalScreenTimeMs)
        json.put("blinkRateAvg", aggregate.blinkRateAvg.toDouble())
        json.put("blinkCount", aggregate.blinkCount)

        val categoryJson = JSONObject()
        aggregate.categoryBreakdown.forEach { (category, ms) ->
            categoryJson.put(category, ms)
        }
        json.put("categoryBreakdown", categoryJson)

        return json.toString()
    }

    private fun deserializeDailyAggregate(date: String, jsonString: String): DailyAggregate {
        val json = JSONObject(jsonString)
        val totalScreenTimeMs = json.getLong("totalScreenTimeMs")
        val blinkRateAvg = json.getDouble("blinkRateAvg").toFloat()
        val blinkCount = json.getInt("blinkCount")

        val categoryBreakdown = mutableMapOf<String, Long>()
        val categoryJson = json.getJSONObject("categoryBreakdown")
        categoryJson.keys().forEach { key ->
            categoryBreakdown[key] = categoryJson.getLong(key)
        }

        return DailyAggregate(
            date = date,
            totalScreenTimeMs = totalScreenTimeMs,
            blinkRateAvg = blinkRateAvg,
            blinkCount = blinkCount,
            categoryBreakdown = categoryBreakdown
        )
    }
}
