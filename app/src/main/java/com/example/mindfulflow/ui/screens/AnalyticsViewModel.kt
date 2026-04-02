package com.example.mindfulflow.ui.screens

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindfulflow.repository.AnalyticsRepository
import com.example.mindfulflow.repository.DailyAggregate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Locale

// 1. Comparison result for today vs 7-day average
data class ComparisonResult(
    val todayValue: String,
    val averageValue: String,
    val differencePercent: Float,
    val isImprovement: Boolean,
    val direction: String  // "↑" or "↓" or "—"
)

// 2. Eye health confidence level
enum class EyeConfidence { HIGH, LOW, TRACKING }

class AnalyticsViewModel(application: Application) : AndroidViewModel(application) {

    companion object {
        private const val TAG = "AnalyticsVM"
    }

    private val analyticsRepository = AnalyticsRepository(application.applicationContext)

    // 1. Exposed state flows
    private val _dailyAggregates = MutableStateFlow<List<DailyAggregate>>(emptyList())
    val dailyAggregates: StateFlow<List<DailyAggregate>> = _dailyAggregates.asStateFlow()

    private val _selectedTimeSpan = MutableStateFlow(TimeSpan.TODAY)
    val selectedTimeSpan: StateFlow<TimeSpan> = _selectedTimeSpan.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        loadData(TimeSpan.TODAY)
    }

    // 2. Called by UI when user clicks Day/Week/Month
    fun setTimeSpan(timeSpan: TimeSpan) {
        _selectedTimeSpan.value = timeSpan
        loadData(timeSpan)
    }

    // 3. Load aggregates from repository
    private fun loadData(timeSpan: TimeSpan) {
        _isLoading.value = true
        viewModelScope.launch(Dispatchers.IO) {
            try {
                val n = when (timeSpan) {
                    TimeSpan.TODAY -> 1
                    TimeSpan.WEEK -> 7
                    TimeSpan.MONTH -> 30
                }
                val result = analyticsRepository.getLastNDays(n)
                _dailyAggregates.value = result
                Log.d(TAG, "Loaded ${result.size} aggregates for $timeSpan")
            } catch (e: Exception) {
                Log.e(TAG, "Error loading analytics data", e)
                _dailyAggregates.value = emptyList()
            } finally {
                _isLoading.value = false
            }
        }
    }

    // 4. Helper properties for chart data
    val screenTimeEntries: List<Pair<String, Long>>
        get() = _dailyAggregates.value.map { aggregate ->
            val label = formatDateLabel(aggregate.date, _selectedTimeSpan.value)
            Pair(label, aggregate.totalScreenTimeMs)
        }

    val blinkRateEntries: List<Pair<String, Float>>
        get() = _dailyAggregates.value.map { aggregate ->
            val label = formatDateLabel(aggregate.date, _selectedTimeSpan.value)
            Pair(label, aggregate.blinkRateAvg)
        }

    val todayScreenTimeMs: Long
        get() = _dailyAggregates.value.lastOrNull()?.totalScreenTimeMs ?: 0L

    val todayBlinkRate: Float
        get() = _dailyAggregates.value.lastOrNull()?.blinkRateAvg ?: 0f

    // 6. Screen time comparison: today vs 7-day average
    val screenTimeComparison: ComparisonResult?
        get() {
            val aggregates = _dailyAggregates.value
            if (aggregates.size < 2) return null

            val todayMs = aggregates.last().totalScreenTimeMs
            val averageMs = aggregates.map { it.totalScreenTimeMs }.average().toLong()

            if (averageMs == 0L) return null

            val diffPercent = ((todayMs - averageMs).toFloat() / averageMs.toFloat()) * 100f
            val isImprovement = todayMs < averageMs
            val direction = when {
                todayMs > averageMs -> "↑"
                todayMs < averageMs -> "↓"
                else -> "—"
            }

            return ComparisonResult(
                todayValue = formatTime(todayMs),
                averageValue = formatTime(averageMs),
                differencePercent = diffPercent,
                isImprovement = isImprovement,
                direction = direction
            )
        }

    // 7. Blink rate comparison: today vs 7-day average
    val blinkRateComparison: ComparisonResult?
        get() {
            val aggregates = _dailyAggregates.value
            if (aggregates.size < 2) return null

            val todayRate = aggregates.last().blinkRateAvg
            val averageRate = aggregates.map { it.blinkRateAvg }.average().toFloat()

            if (averageRate == 0f) return null

            val diffPercent = ((todayRate - averageRate) / averageRate) * 100f
            val isImprovement = todayRate > averageRate  // Higher blink rate = good
            val direction = when {
                todayRate > averageRate -> "↑"
                todayRate < averageRate -> "↓"
                else -> "—"
            }

            return ComparisonResult(
                todayValue = String.format("%.1f BPM", todayRate),
                averageValue = String.format("%.1f BPM", averageRate),
                differencePercent = diffPercent,
                isImprovement = isImprovement,
                direction = direction
            )
        }

    // 8. Eye health confidence based on total blink samples collected
    val eyeHealthConfidence: EyeConfidence
        get() {
            val totalSamples = _dailyAggregates.value.sumOf { it.blinkCount }
            return when {
                totalSamples > 100 -> EyeConfidence.HIGH
                totalSamples > 20 -> EyeConfidence.LOW
                else -> EyeConfidence.TRACKING
            }
        }

    // 9. Format milliseconds to "Xh Ym" or "Ym"
    private fun formatTime(ms: Long): String {
        val totalMinutes = ms / (1000 * 60)
        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        return if (hours > 0) {
            "${hours}h ${minutes}m"
        } else {
            "${minutes}m"
        }
    }

    // 10. Format date labels based on timeframe
    private fun formatDateLabel(dateStr: String, timeSpan: TimeSpan): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)
            val date = inputFormat.parse(dateStr) ?: return dateStr
            when (timeSpan) {
                TimeSpan.TODAY -> {
                    val hourFormat = SimpleDateFormat("ha", Locale.US)
                    hourFormat.format(date)
                }
                TimeSpan.WEEK -> {
                    val dayFormat = SimpleDateFormat("EEE", Locale.US)
                    dayFormat.format(date)
                }
                TimeSpan.MONTH -> {
                    val dayFormat = SimpleDateFormat("d", Locale.US)
                    dayFormat.format(date)
                }
            }
        } catch (e: Exception) {
            dateStr
        }
    }
}
