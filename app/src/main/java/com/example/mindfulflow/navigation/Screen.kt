package com.example.mindfulflow.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Accessibility
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.ui.graphics.vector.ImageVector

// A sealed class restricts the types of screens that can exist in our app
sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Filled.Home)
    data object ScreenTime : Screen("screen_time", "Screen Time", Icons.Filled.AccessTime)
    data object EyeHealth : Screen("eye_health", "Eye Health", Icons.Filled.Visibility)
    data object Posture : Screen("posture", "Posture", Icons.Filled.Accessibility)
    data object Profile : Screen("profile", "Profile", Icons.Filled.AccountCircle)
    data object Chat : Screen("chat", "AI Coach", Icons.Filled.Psychology)
}
