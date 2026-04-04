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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mindfulflow.navigation.Screen
import com.example.mindfulflow.repository.AppCategoryRepository
import com.example.mindfulflow.services.ContextEngineService
import com.example.mindfulflow.services.DailyAggregationWorker
import com.example.mindfulflow.services.OverlayService
import com.example.mindfulflow.services.WeeklyPostureReportWorker
import com.example.mindfulflow.ui.screens.AuthScreen
import com.example.mindfulflow.ui.screens.AuthState
import com.example.mindfulflow.ui.screens.AuthViewModel
import com.example.mindfulflow.ui.screens.ChatbotScreen
import com.example.mindfulflow.ui.screens.ExercisesScreen
import com.example.mindfulflow.ui.screens.HomeScreen
import com.example.mindfulflow.ui.screens.InsightsScreen
import com.example.mindfulflow.ui.screens.OnboardingScreen
import com.example.mindfulflow.ui.screens.ProfileScreen
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check for exercise deep link from notification
        val openExerciseId = intent.getStringExtra("open_exercise")
        
        // Check persistent tracking state before starting service
        val repo = AppCategoryRepository(this, FirebaseFirestore.getInstance())
        lifecycleScope.launch {
            // Only start service if onboarding is already complete
            // (on first launch, service will be started after onboarding completes)
            val isOnboardingComplete = repo.isOnboardingComplete().first()
            if (isOnboardingComplete) {
                repo.isTrackingEnabled().collect { isEnabled ->
                    if (isEnabled) {
                        val serviceIntent = Intent(this@MainActivity, ContextEngineService::class.java)
                        startService(serviceIntent)
                    }
                }
            }
        }
        
        // Schedule daily analytics aggregation (safe to call on every start — uses KEEP policy)
        DailyAggregationWorker.enqueueDaily(this)

        // Schedule weekly AI posture report (safe to call on every start — uses KEEP policy)
        WeeklyPostureReportWorker.enqueueWeekly(this)

        // Register Activity Lifecycle Callbacks to auto-show bubble when app is backgrounded
        application.registerActivityLifecycleCallbacks(object : android.app.Application.ActivityLifecycleCallbacks {
            override fun onActivityPaused(activity: android.app.Activity) {
                if (activity is MainActivity) {
                    lifecycleScope.launch {
                        // Only start overlay if onboarding is complete
                        val isOnboardingComplete = repo.isOnboardingComplete().first()
                        if (isOnboardingComplete && repo.isTrackingEnabled().first()) {
                            // Start OverlayService when MainActivity is paused (app goes to background)
                            val overlayIntent = Intent(this@MainActivity, OverlayService::class.java)
                            startService(overlayIntent)
                        }
                    }
                }
            }
            override fun onActivityCreated(activity: android.app.Activity, savedInstanceState: android.os.Bundle?) {}
            override fun onActivityStarted(activity: android.app.Activity) {}
            override fun onActivityResumed(activity: android.app.Activity) {}
            override fun onActivityStopped(activity: android.app.Activity) {}
            override fun onActivitySaveInstanceState(activity: android.app.Activity, outState: android.os.Bundle) {}
            override fun onActivityDestroyed(activity: android.app.Activity) {}
        })
        
        setContent {
            MindfulFlowApp(highlightedExerciseId = openExerciseId)
        }
    }
}

@Composable
fun MindfulFlowApp(highlightedExerciseId: String? = null) {
    // 1. Check onboarding completion status
    val context = androidx.compose.ui.platform.LocalContext.current
    var isOnboardingComplete by remember { mutableStateOf(false) }
    var onboardingChecked by remember { mutableStateOf(false) }
    
    LaunchedEffect(Unit) {
        val repo = AppCategoryRepository(context, FirebaseFirestore.getInstance())
        isOnboardingComplete = repo.isOnboardingComplete().first()
        onboardingChecked = true
    }
    
    // Show nothing until we've checked onboarding status
    if (!onboardingChecked) return
    
    // 2. Onboarding route — shown on first launch
    if (!isOnboardingComplete) {
        OnboardingScreen(
            onComplete = {
                // After onboarding completes, start tracking service and skip to auth check
                val serviceIntent = Intent(context, ContextEngineService::class.java)
                context.startService(serviceIntent)
                isOnboardingComplete = true
            }
        )
        return
    }
    
    // 3. Auth check (existing flow)
    val authViewModel: AuthViewModel = viewModel()
    val authState by authViewModel.authState.collectAsState()

    // 4. The Conditional Router!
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
                composable(Screen.Home.route) { HomeScreen(navController = navController) }
                composable(Screen.Chatbot.route) { ChatbotScreen() }
                composable(Screen.Insights.route) { InsightsScreen() }
                composable(Screen.Exercises.route) { 
                    ExercisesScreen(highlightedExerciseId = highlightedExerciseId) 
                }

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
