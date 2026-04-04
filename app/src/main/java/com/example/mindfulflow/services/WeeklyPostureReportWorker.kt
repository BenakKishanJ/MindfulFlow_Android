package com.example.mindfulflow.services

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.mindfulflow.BuildConfig
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.repository.AppCategoryRepository
import com.google.ai.client.generativeai.GenerativeModel
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.first
import java.util.Calendar
import java.util.concurrent.TimeUnit

class WeeklyPostureReportWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    companion object {
        private const val TAG = "WeeklyPostureReport"
        const val WORK_NAME = "weekly_posture_report"
        private const val NOTIFICATION_CHANNEL_ID = "posture_report"
        private const val NOTIFICATION_ID = 2001

        // 1. Schedule the weekly periodic work request
        fun enqueueWeekly(context: Context) {
            val workRequest = PeriodicWorkRequestBuilder<WeeklyPostureReportWorker>(
                7, TimeUnit.DAYS
            )
                .setInitialDelay(calculateInitialDelay(), TimeUnit.MILLISECONDS)
                .build()

            WorkManager.getInstance(context).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
            Log.d(TAG, "Weekly posture report enqueued")
        }

        private fun calculateInitialDelay(): Long {
            // Schedule for next Sunday at 9:00 AM
            val now = Calendar.getInstance()
            val target = Calendar.getInstance()
            target.set(Calendar.DAY_OF_WEEK, Calendar.SUNDAY)
            target.set(Calendar.HOUR_OF_DAY, 9)
            target.set(Calendar.MINUTE, 0)
            target.set(Calendar.SECOND, 0)
            target.set(Calendar.MILLISECOND, 0)
            if (target.timeInMillis <= now.timeInMillis) {
                target.add(Calendar.WEEK_OF_YEAR, 1)
            }
            return target.timeInMillis - now.timeInMillis
        }
    }

    // 2. Generate the weekly posture report and deliver as notification
    override suspend fun doWork(): Result {
        Log.d(TAG, "Weekly posture report worker started")

        val repo = AppCategoryRepository(applicationContext, FirebaseFirestore.getInstance())

        // Check if weekly report is enabled
        val isWeeklyReportEnabled = repo.isWeeklyPostureReportEnabled().first()
        if (!isWeeklyReportEnabled) {
            Log.d(TAG, "Weekly posture report disabled, skipping")
            return Result.success()
        }

        // Gather current posture state
        val thresholds = repo.getPostureThresholds().first()
        val currentState = InterventionManager.state.value
        val isCalibrated = repo.isCalibrationComplete().first()

        // Generate AI summary via Gemini
        val summary = generatePostureSummary(
            status = currentState.postureStatus.name,
            angle = currentState.eulerAngleX,
            goodThreshold = thresholds.goodThreshold,
            fairThreshold = thresholds.fairThreshold,
            isCalibrated = isCalibrated
        )

        // Ensure notification channel exists
        createNotificationChannel()

        // Deliver the report as a notification
        sendReportNotification(summary)

        Log.d(TAG, "Weekly posture report delivered: $summary")
        return Result.success()
    }

    // 3. Generate a natural language posture summary using Gemini
    private suspend fun generatePostureSummary(
        status: String,
        angle: Float,
        goodThreshold: Float,
        fairThreshold: Float,
        isCalibrated: Boolean
    ): String {
        return try {
            val generativeModel = GenerativeModel(
                modelName = "gemini-2.5-flash",
                apiKey = BuildConfig.GEMINI_API_KEY
            )

            val prompt = """
                You are a posture health coach for a digital wellbeing app. Generate a brief, encouraging weekly posture report based on the user's current posture data.

                Current posture status: $status
                Current tilt angle: ${String.format("%.1f", angle)}°
                Posture thresholds: Good < ${goodThreshold.toInt()}°, Fair < ${fairThreshold.toInt()}°
                Calibration: ${if (isCalibrated) "completed" else "not completed"}

                Write a 2-3 sentence natural language summary. Be encouraging but honest. If posture is poor, suggest improvement. If good, acknowledge progress. Keep it warm and conversational, like a health coach.
            """.trimIndent()

            val response = generativeModel.generateContent(prompt)
            response.text?.takeIf { it.isNotBlank() }
                ?: getFallbackMessage()
        } catch (e: Exception) {
            Log.e(TAG, "Gemini API unavailable, using fallback", e)
            getFallbackMessage()
        }
    }

    // 4. Fallback message when Gemini is unavailable
    private fun getFallbackMessage(): String {
        return "Your weekly posture check-in is ready. Open MindfulFlow to review your posture status and try a recommended exercise."
    }

    // 5. Create notification channel for weekly posture reports
    private fun createNotificationChannel() {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val existingChannel = notificationManager.getNotificationChannel(NOTIFICATION_CHANNEL_ID)
        if (existingChannel == null) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "Weekly Posture Reports",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Weekly AI-generated posture health summaries"
            }
            notificationManager.createNotificationChannel(channel)
            Log.d(TAG, "Notification channel created: $NOTIFICATION_CHANNEL_ID")
        }
    }

    // 6. Send the weekly report notification with BigTextStyle
    private fun sendReportNotification(summary: String) {
        val notificationManager = applicationContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val notification = NotificationCompat.Builder(applicationContext, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("Weekly Posture Report")
            .setContentText(summary)
            .setStyle(NotificationCompat.BigTextStyle().bigText(summary))
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        notificationManager.notify(NOTIFICATION_ID, notification)
    }
}
