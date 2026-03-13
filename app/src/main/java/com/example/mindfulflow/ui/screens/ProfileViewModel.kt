package com.example.mindfulflow.ui.screens

import android.util.Log
import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ProfileViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    // Holds the fetched user data
    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    // Holds UI loading/success states
    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _updateMessage = MutableStateFlow<String?>(null)
    val updateMessage: StateFlow<String?> = _updateMessage.asStateFlow()

    init {
        fetchUserData()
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

    fun clearMessage() {
        _updateMessage.value = null
    }
}