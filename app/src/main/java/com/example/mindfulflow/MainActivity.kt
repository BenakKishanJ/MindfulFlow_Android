package com.example.mindfulflow

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mindfulflow.navigation.Screen
import com.example.mindfulflow.services.ContextEngineService
import com.example.mindfulflow.ui.screens.AuthScreen
import com.example.mindfulflow.ui.screens.AuthState
import com.example.mindfulflow.ui.screens.AuthViewModel
import com.example.mindfulflow.ui.screens.ChatbotScreen
import com.example.mindfulflow.ui.screens.ExercisesScreen
import com.example.mindfulflow.ui.screens.HomeScreen
import com.example.mindfulflow.ui.screens.InsightsScreen
import com.example.mindfulflow.ui.screens.ProfileScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Start ContextEngineService immediately
        val serviceIntent = Intent(this, ContextEngineService::class.java)
        startService(serviceIntent)
        
        setContent {
            MindfulFlowApp()
        }
    }
}

@Composable
fun MindfulFlowApp() {
    // 1. Grab our AuthViewModel and observe the user's current state
    val authViewModel: AuthViewModel = viewModel()
    val authState by authViewModel.authState.collectAsState()

    // 2. The Conditional Router!
    if (authState is AuthState.Authenticated) {
        // --- LOGGED IN ROUTE ---
        // If authenticated, we show the full app with the bottom navigation bar
        val navController = rememberNavController()

        val bottomBarScreens = listOf(
            Screen.Home,
            Screen.Chatbot,
            Screen.Insights,
            Screen.Exercises,
            Screen.Profile
        )

        Scaffold(
            bottomBar = {
                MindfulBottomBar(navController = navController, screens = bottomBarScreens)
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(innerPadding)
            ) {
                composable(Screen.Home.route) { HomeScreen() }
                composable(Screen.Chatbot.route) { ChatbotScreen() }
                composable(Screen.Insights.route) { InsightsScreen() }
                composable(Screen.Exercises.route) { ExercisesScreen() }

                // We pass the authViewModel to the ProfileScreen so the user can log out
                composable(Screen.Profile.route) {
                    ProfileScreen(authViewModel = authViewModel)
                }
            }
        }
    } else {
        // --- LOGGED OUT ROUTE ---
        // If they are not authenticated, they ONLY see the AuthScreen.
        // Because the state automatically triggers a UI redraw, we don't even need
        // to write manual navigation logic for onLoginSuccess!
        AuthScreen(
            viewModel = authViewModel,
            onLoginSuccess = { /* Automatically handled by state change */ }
        )
    }
}

@Composable
fun MindfulBottomBar(navController: NavHostController, screens: List<Screen>) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        screens.forEach { screen ->
            NavigationBarItem(
                label = { Text(text = screen.title) },
                icon = { Icon(imageVector = screen.icon, contentDescription = screen.title) },
                selected = currentRoute == screen.route,
                onClick = {
                    navController.navigate(screen.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}