package com.example.mindfulflow.ui.screens

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindfulflow.repository.StreakData
import com.example.mindfulflow.repository.StreakRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
}
