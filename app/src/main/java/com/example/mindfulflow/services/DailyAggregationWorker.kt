package com.example.mindfulflow.services

import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.mindfulflow.repository.AnalyticsRepository
import com.example.mindfulflow.repository.AppCategoryRepository
import com.example.mindfulflow.repository.DailyAggregate
import com.example.mindfulflow.repository.dataStore
import kotlinx.coroutines.flow.first
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

class DailyAggregationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "DailyAggWorker"
        private const val WORK_NAME = "daily_analytics_aggregation"

        // 1. Schedule the daily periodic work request
        fun enqueueDaily(context: Context) {
            // Calculate initial delay to next midnight
            val now = Calendar.getInstance()
            val nextMidnight = Calendar.getInstance().apply {
                add(Calendar.DAY_OF_YEAR, 1)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }
            val initialDelayMs = nextMidnight.timeInMillis - now.timeInMillis

            val workRequest = PeriodicWorkRequestBuilder<DailyAggregationWorker>(
                24, TimeUnit.HOURS
            )
                .setInitialDelay(initialDelayMs, TimeUnit.MILLISECONDS)
                .setConstraints(
                    androidx.work.Constraints.Builder()
                        .setRequiresBatteryNotLow(true)
                        .build()
                )
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
            Log.d(TAG, "Daily aggregation work enqueued, initial delay: ${initialDelayMs}ms")
        }
    }

    // 2. Perform the daily aggregation
    override suspend fun doWork(): Result {
        Log.d(TAG, "Daily aggregation worker started")

        val analyticsRepository = AnalyticsRepository(applicationContext)

        // Get yesterday's date
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        val yesterday = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, -1)
        }
        val yesterdayDate = dateFormat.format(yesterday.time)

        // 3. Idempotent: skip if aggregate already exists
        val existing = analyticsRepository.getDailyAggregate(yesterdayDate)
        if (existing != null) {
            Log.d(TAG, "Aggregate for $yesterdayDate already exists, skipping")
            return Result.success()
        }

        // 4. Query UsageStatsManager for yesterday's data
        val usageStatsManager = applicationContext
            .getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
        val packageManager = applicationContext.packageManager
        val appCategoryRepo = AppCategoryRepository(applicationContext, com.google.firebase.firestore.FirebaseFirestore.getInstance())

        val beginTime = yesterday.apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val endTime = Calendar.getInstance().apply {
            time = yesterday.time
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis

        // 5. Aggregate usage data by category
        val stats = usageStatsManager.queryAndAggregateUsageStats(beginTime, endTime)
        var totalScreenTimeMs = 0L
        val categoryBreakdown = mutableMapOf<String, Long>()

        stats.forEach { (packageName, usageStats) ->
            if (usageStats.totalTimeInForeground > 60_000) {
                try {
                    if (packageManager.getLaunchIntentForPackage(packageName) != null) {
                        val category = appCategoryRepo.getCategory(packageName)
                        val timeMs = usageStats.totalTimeInForeground
                        totalScreenTimeMs += timeMs
                        categoryBreakdown[category] = (categoryBreakdown[category] ?: 0L) + timeMs
                    }
                } catch (e: Exception) {
                    // Ignore apps that were uninstalled
                }
            }
        }

        // 6. Get blink count from DataStore if available
        val blinkCount = try {
            val blinkKey = androidx.datastore.preferences.core.intPreferencesKey("blink_count_$yesterdayDate")
            val prefs = applicationContext.dataStore.data.first()
            prefs[blinkKey] ?: 0
        } catch (e: Exception) {
            0
        }

        // 7. Calculate blink rate average (blinks per minute, assuming active tracking)
        val blinkRateAvg = if (totalScreenTimeMs > 0 && blinkCount > 0) {
            val minutesActive = totalScreenTimeMs / 60_000f
            blinkCount / minutesActive
        } else {
            0f
        }

        // 8. Store the aggregate
        val aggregate = DailyAggregate(
            date = yesterdayDate,
            totalScreenTimeMs = totalScreenTimeMs,
            blinkRateAvg = blinkRateAvg,
            blinkCount = blinkCount,
            categoryBreakdown = categoryBreakdown
        )

        analyticsRepository.storeDailyAggregate(aggregate)
        Log.d(TAG, "Stored aggregate for $yesterdayDate: screenTime=${totalScreenTimeMs}ms, blinkRate=${blinkRateAvg}")

        return Result.success()
    }
}
