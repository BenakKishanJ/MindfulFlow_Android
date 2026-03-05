package com.example.mindfulflow.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.ui.graphics.vector.ImageVector

// A sealed class restricts the types of screens that can exist in our app
sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    data object Home : Screen("home", "Home", Icons.Filled.Home)
    data object Chatbot : Screen("chatbot", "Coach", Icons.AutoMirrored.Filled.Send)
    data object Insights : Screen("insights", "Insights", Icons.Filled.ThumbUp)
    data object Exercises : Screen("exercises", "Exercises", Icons.Filled.CheckCircle)
    data object Profile : Screen("profile", "Profile", Icons.Filled.AccountCircle)
}