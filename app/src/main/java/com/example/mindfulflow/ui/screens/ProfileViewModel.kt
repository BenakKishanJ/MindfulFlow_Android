package com.example.mindfulflow.ui.screens

import android.app.Application
import android.content.Context
import android.content.Intent
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.mindfulflow.repository.AppCategoryRepository
import com.example.mindfulflow.services.ContextEngineService
import com.example.mindfulflow.services.OverlayService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProfileViewModel(application: Application) : AndroidViewModel(application) {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()
    private val repo = AppCategoryRepository(application, FirebaseFirestore.getInstance())

    // Holds the fetched user data
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    // Holds UI loading/success states
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _updateMessage = MutableStateFlow<String?>(null)
    val updateMessage: StateFlow<String?> = _updateMessage.asStateFlow()
    
    // Tracking toggle state (Persistent)
    private val _isTrackingEnabled = MutableStateFlow(true)
    val isTrackingEnabled: StateFlow<Boolean> = _isTrackingEnabled.asStateFlow()

    // Posture tracking toggle state (Persistent)
    private val _isPostureEnabled = MutableStateFlow(false)
    val isPostureEnabled: StateFlow<Boolean> = _isPostureEnabled.asStateFlow()

    init {
        fetchUserData()
        // Load persistent tracking state
        viewModelScope.launch {
            repo.isTrackingEnabled().collect { enabled ->
                _isTrackingEnabled.value = enabled
            }
        }
        // Load persistent posture tracking state
        viewModelScope.launch {
            repo.isPostureEnabled().collect { enabled ->
                _isPostureEnabled.value = enabled
            }
        }
    }

    private fun fetchUserData() {
        val uid = auth.currentUser?.uid ?: return

        db.collection("users").document(uid).get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    val profile = document.toObject(UserProfile::class.java)
                    _userProfile.value = profile
                }
                _isLoading.value = false
            }
            .addOnFailureListener { e ->
                Log.e("ProfileVM", "Error fetching profile", e)
                _isLoading.value = false
            }
    }

    fun updateProfile(newUsername: String, newBirthYear: Int, newGender: String) {
        val uid = auth.currentUser?.uid ?: return
        _isLoading.value = true

        val updates = mapOf(
            "username" to newUsername,
            "birthYear" to newBirthYear,
            "gender" to newGender
        )

        db.collection("users").document(uid)
            .update(updates)
            .addOnSuccessListener {
                // Update our local state so the UI refreshes instantly
                _userProfile.value = _userProfile.value?.copy(
                    username = newUsername,
                    birthYear = newBirthYear,
                    gender = newGender
                )
                _updateMessage.value = "Profile updated successfully!"
                _isLoading.value = false
            }
            .addOnFailureListener { e ->
                _updateMessage.value = "Failed to update: ${e.message}"
                _isLoading.value = false
            }
    }
    
    fun toggleTracking(context: Context, isEnabled: Boolean) {
        viewModelScope.launch {
            repo.setTrackingEnabled(isEnabled)
        }
        _isTrackingEnabled.value = isEnabled
        val engineIntent = Intent(context, ContextEngineService::class.java)
        val overlayIntent = Intent(context, OverlayService::class.java)
        if (isEnabled) {
            context.startService(engineIntent)
        } else {
            context.stopService(engineIntent)
            context.stopService(overlayIntent)
        }
    }

    fun togglePostureTracking(context: Context, isEnabled: Boolean) {
        viewModelScope.launch {
            repo.setPostureEnabled(isEnabled)
        }
        _isPostureEnabled.value = isEnabled
    }

    fun clearMessage() {
        _updateMessage.value = null
    }
}