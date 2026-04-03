package com.example.mindfulflow.ui.screens

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindfulflow.repository.StreakData
import com.example.mindfulflow.repository.StreakRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// DataStore for encouragement animation tracking
private val Context.encouragementDataStore: DataStore<Preferences> by preferencesDataStore(name = "encouragement_tracking")

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val streakRepository = StreakRepository(application)

    // 1. Streak state
    private val _streakData = MutableStateFlow<StreakData?>(null)
    val streakData: StateFlow<StreakData?> = _streakData.asStateFlow()

    // 2. Loading state
    private val _isLoadingStreak = MutableStateFlow(true)
    val isLoadingStreak: StateFlow<Boolean> = _isLoadingStreak.asStateFlow()

    init {
        loadStreak()
    }

    // 3. Load streak data from repository
    private fun loadStreak() {
        viewModelScope.launch {
            _isLoadingStreak.value = true
            try {
                val result = withContext(Dispatchers.IO) {
                    streakRepository.calculateStreak()
                }
                _streakData.value = result
            } catch (e: Exception) {
                Log.e("HomeVM", "Error loading streak", e)
            } finally {
                _isLoadingStreak.value = false
            }
        }
    }

    // 4. Encouragement animation tracking — shows once per day
    private val encouragementShownKey = stringPreferencesKey("encouragement_last_shown")

    /**
     * Check if the encouragement animation has already been shown today.
     */
    suspend fun hasShownEncouragementToday(): Boolean {
        return try {
            val dataStore = getApplication<Application>().encouragementDataStore
            val preferences: Preferences = dataStore.data.first()
            val lastShownDate: String? = preferences[encouragementShownKey]
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            lastShownDate == today
        } catch (e: Exception) {
            Log.e("HomeVM", "Error reading encouragement date", e)
            false
        }
    }

    /**
     * Mark the encouragement animation as shown for today.
     */
    suspend fun markEncouragementShown() {
        try {
            val today = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
            getApplication<Application>().encouragementDataStore.edit { preferences ->
                preferences[encouragementShownKey] = today
            }
        } catch (e: Exception) {
            Log.e("HomeVM", "Error saving encouragement date", e)
        }
    }
}
