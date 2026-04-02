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

    // 5. Format date labels based on timeframe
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
