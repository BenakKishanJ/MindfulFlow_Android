package com.example.mindfulflow.ui.screens

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// 1. The Firestore Data Model
data class UserProfile(
    val uid: String = "",
    val username: String = "",
    val email: String = "",
    val birthYear: Int = 2000,
    val gender: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

sealed class AuthState {
    data object Unauthenticated : AuthState()
    data object Loading : AuthState()
    data class Authenticated(val userId: String, val userEmail: String) : AuthState()
    data class Error(val message: String) : AuthState()
}

class AuthViewModel : ViewModel() {
    private val auth = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance() // Initialize Firestore!

    private val _authState = MutableStateFlow<AuthState>(AuthState.Unauthenticated)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    init {
        val currentUser = auth.currentUser
        if (currentUser != null && currentUser.email != null) {
            _authState.value = AuthState.Authenticated(currentUser.uid, currentUser.email!!)
        }
    }

    fun login(email: String, pass: String) {
        if (email.isBlank() || pass.isBlank()) {
            _authState.value = AuthState.Error("Email and password cannot be empty")
            return
        }

        _authState.value = AuthState.Loading

        auth.signInWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val userId = auth.currentUser?.uid ?: ""
                    _authState.value = AuthState.Authenticated(userId, email)
                } else {
                    _authState.value = AuthState.Error(task.exception?.message ?: "Login failed")
                }
            }
    }

    // 2. Updated Register Function with Demographics
    fun register(email: String, pass: String, username: String, birthYear: Int, gender: String) {
        if (email.isBlank() || pass.isBlank() || username.isBlank()) {
            _authState.value = AuthState.Error("Please fill out all required fields")
            return
        }

        _authState.value = AuthState.Loading

        auth.createUserWithEmailAndPassword(email, pass)
            .addOnCompleteListener { task ->
                if (task.isSuccessful) {
                    val user = auth.currentUser
                    if (user != null) {
                        // Create the profile object
                        val userProfile = UserProfile(
                            uid = user.uid,
                            username = username,
                            email = email,
                            birthYear = birthYear,
                            gender = gender
                        )

                            // Save it to Firestore using the Auth UID as the Document ID!
                        db.collection("users").document(user.uid)
                            .set(userProfile)
                            .addOnSuccessListener {
                                _authState.value = AuthState.Authenticated(user.uid, email)
                            }
                            .addOnFailureListener { e ->
                                _authState.value = AuthState.Error("Account created, but failed to save profile: ${e.message}")
                            }
                    }
                } else {
                    _authState.value = AuthState.Error(task.exception?.message ?: "Registration failed")
                }
            }
    }

    fun logout() {
        auth.signOut()
        _authState.value = AuthState.Unauthenticated
    }
}