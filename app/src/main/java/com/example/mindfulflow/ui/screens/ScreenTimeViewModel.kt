package com.example.mindfulflow.ui.screens

import android.app.Application
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.drawable.Drawable
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindfulflow.repository.AppCategoryRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.Calendar

// 1. Enum for our time toggles
enum class TimeSpan {
    TODAY, WEEK, MONTH
}

// 2. Data model to hold the rich app data
data class AppUsageData(
    val packageName: String,
    val appName: String,
    val timeInForegroundMs: Long,
    val category: String,
    val icon: Drawable? // We fetch the actual icon graphic to display in the UI!
)

// We use AndroidViewModel so we can access system services without memory leaks
class ScreenTimeViewModel(application: Application) : AndroidViewModel(application) {

    // AppCategoryRepository for classification - use applicationContext from the ViewModel
    private val appCategoryRepo = AppCategoryRepository(
        application.applicationContext,
        null
    )
    
    private val _usageData = MutableStateFlow<List<AppUsageData>>(emptyList())
    val usageData: StateFlow<List<AppUsageData>> = _usageData.asStateFlow()

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _selectedTimeSpan = MutableStateFlow(TimeSpan.TODAY)
    val selectedTimeSpan: StateFlow<TimeSpan> = _selectedTimeSpan.asStateFlow()

    init {
        // Load today's data by default when the ViewModel spins up
        loadUsageData(TimeSpan.TODAY)
    }

    // Called by our UI when the user clicks "Week" or "Month" buttons
    fun setTimeSpan(timeSpan: TimeSpan) {
        _selectedTimeSpan.value = timeSpan
        loadUsageData(timeSpan)
    }

    // Public function to manually refresh the current time span data
    fun refresh() {
        loadUsageData(_selectedTimeSpan.value)
    }

    private fun loadUsageData(timeSpan: TimeSpan) {
        _isLoading.value = true

        // Push all this heavy lifting to a background thread so the UI doesn't freeze
        viewModelScope.launch(Dispatchers.IO) {
            val context = getApplication<Application>().applicationContext
            val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
            val packageManager = context.packageManager

            // --- 1. Calculate the Time Span ---
            val calendar = Calendar.getInstance()
            val endTime = calendar.timeInMillis

            when (timeSpan) {
                TimeSpan.TODAY -> {
                    // Reset to midnight today
                    calendar.set(Calendar.HOUR_OF_DAY, 0)
                    calendar.set(Calendar.MINUTE, 0)
                    calendar.set(Calendar.SECOND, 0)
                    calendar.set(Calendar.MILLISECOND, 0)
                }
                TimeSpan.WEEK -> calendar.add(Calendar.DAY_OF_YEAR, -7)
                TimeSpan.MONTH -> calendar.add(Calendar.DAY_OF_YEAR, -30)
            }
            val beginTime = calendar.timeInMillis

            // Query Android's internal database
            val stats = usageStatsManager.queryAndAggregateUsageStats(beginTime, endTime)
            val usageList = mutableListOf<AppUsageData>()

            // --- 2. Filter, Categorize, and Extract ---
            stats.forEach { (packageName, usageStats) ->
                // Show all apps with any usage (no minimum threshold)
                if (usageStats.totalTimeInForeground > 0) {
                    try {
                        // THE MAGIC FILTER: Does this app have an icon the user can tap?
                        // If null, it's a hidden background system process. Skip it!
                        if (packageManager.getLaunchIntentForPackage(packageName) != null) {

                            val appInfo = packageManager.getApplicationInfo(packageName, 0)
                            val appName = packageManager.getApplicationLabel(appInfo).toString()
                            val icon = packageManager.getApplicationIcon(appInfo)

                            // Use AppCategoryRepository for proper categorization (includes KNOWN_APP_CATEGORIES)
                            val categoryString = appCategoryRepo.getCategory(packageName)
                            
                            // Normalize to display format
                            val normalizedCategory = when (categoryString) {
                                "DISTRACTION" -> "Distraction"
                                "PRODUCTIVITY" -> "Productivity"
                                else -> "Utility"
                            }

                            usageList.add(
                                AppUsageData(
                                    packageName = packageName,
                                    appName = appName,
                                    timeInForegroundMs = usageStats.totalTimeInForeground,
                                    category = normalizedCategory,
                                    icon = icon
                                )
                            )
                        }
                    } catch (e: Exception) {
                        // Ignore apps that were uninstalled during the time span
                    }
                }
            }

            // --- 3. Sort and Publish ---
            // Sort from highest time to lowest time
            _usageData.value = usageList.sortedByDescending { it.timeInForegroundMs }
            _isLoading.value = false
        }
    }
}