package com.example.mindfulflow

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
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mindfulflow.navigation.Screen
import com.example.mindfulflow.ui.screens.ChatbotScreen
import com.example.mindfulflow.ui.screens.ExercisesScreen
import com.example.mindfulflow.ui.screens.HomeScreen
import com.example.mindfulflow.ui.screens.InsightsScreen
import com.example.mindfulflow.ui.screens.ProfileScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // setContent tells Android: "Start drawing the Compose UI here!"
        setContent {
            MindfulFlowApp()
        }
    }
}

@Composable
fun MindfulFlowApp() {
    // 1. Create the Navigation Controller. This is the "brain" that tracks where the user is.
    val navController = rememberNavController()

    // 2. A list of all the screens that belong in our bottom bar
    val bottomBarScreens = listOf(
        Screen.Home,
        Screen.Chatbot,
        Screen.Insights,
        Screen.Exercises,
        Screen.Profile
    )

    // 3. The Scaffold provides the visual structure (the bottom bar slot and the content area)
    Scaffold(
        bottomBar = {
            MindfulBottomBar(navController = navController, screens = bottomBarScreens)
        }
    ) { innerPadding ->
        // 4. The NavHost is the "empty frame" where the screens get swapped in and out
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route, // The app starts on the Home screen
            modifier = Modifier.padding(innerPadding) // Ensures content doesn't hide behind the bottom bar
        ) {
            // Here we map the route strings to the actual visual screen functions we created
            composable(Screen.Home.route) { HomeScreen() }
            composable(Screen.Chatbot.route) { ChatbotScreen() }
            composable(Screen.Insights.route) { InsightsScreen() }
            composable(Screen.Exercises.route) { ExercisesScreen() }
            composable(Screen.Profile.route) { ProfileScreen() }
        }
    }
}

@Composable
fun MindfulBottomBar(navController: NavHostController, screens: List<Screen>) {
    // This "State" watches the navigation. If the user changes screens, it updates instantly.
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        // We loop through our list of screens to create a button for each one
        screens.forEach { screen ->
            NavigationBarItem(
                label = { Text(text = screen.title) },
                icon = { Icon(imageVector = screen.icon, contentDescription = screen.title) },
                // The item is "selected" if its route matches the route we are currently on
                selected = currentRoute == screen.route,
                onClick = {
                    // Navigate to the tapped screen
                    navController.navigate(screen.route) {
                        // These lines prevent the app from crashing if the user taps the button multiple times fast
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    }
}