package com.example.mindfulflow

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.ui.Alignment
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SmartToy
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.mindfulflow.navigation.Screen
import com.example.mindfulflow.ui.components.MatrixInterventionOverlay
import com.example.mindfulflow.repository.AppCategoryRepository
import com.example.mindfulflow.services.ContextEngineService
import com.example.mindfulflow.services.DailyAggregationWorker
import com.example.mindfulflow.services.OverlayService
import com.example.mindfulflow.services.WeeklyPostureReportWorker
import com.example.mindfulflow.ui.screens.AuthScreen
import com.example.mindfulflow.ui.screens.AuthState
import com.example.mindfulflow.ui.screens.AuthViewModel
import com.example.mindfulflow.ui.screens.ChatbotScreen
import com.example.mindfulflow.ui.screens.EyeHealthScreen
import com.example.mindfulflow.ui.screens.ExercisesScreen
import com.example.mindfulflow.ui.screens.HomeScreen
import com.example.mindfulflow.ui.screens.OnboardingScreen
import com.example.mindfulflow.ui.screens.PostureScreen
import com.example.mindfulflow.ui.screens.CalibrationScreen
import com.example.mindfulflow.ui.screens.PostureSettingsScreen
import com.example.mindfulflow.ui.screens.ProfileScreen
import com.example.mindfulflow.ui.screens.ScreenTimeScreen
import com.example.mindfulflow.ui.screens.ChatViewModel
import com.example.mindfulflow.ui.screens.ChatMessage
import com.example.mindfulflow.ui.theme.MindfulFlowTheme
import com.example.mindfulflow.repository.ChatRepository
import com.example.mindfulflow.ui.theme.MindfulFlowV2Theme
import com.google.android.gms.common.util.CollectionUtils.listOf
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
            MindfulFlowTheme {
                MindfulFlowApp(
                    highlightedExerciseId = openExerciseId,
                    incomingIntent = intent
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MindfulFlowApp(
    highlightedExerciseId: String? = null,
    initialShowMatrix: Boolean = false,
    incomingIntent: Intent? = null
) {
    // Get matrix state from intent
    var showMatrixIntervention by remember { mutableStateOf(initialShowMatrix) }
    if (incomingIntent != null) {
        showMatrixIntervention = incomingIntent.getBooleanExtra("show_matrix_intervention", false)
    }
    
    // 1. Check onboarding completion status
    val context = LocalContext.current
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
        MindfulFlowV2Theme {
            OnboardingScreen(
                onComplete = {
                    // After onboarding completes, start tracking service and skip to auth check
                    val serviceIntent = Intent(context, ContextEngineService::class.java)
                    context.startService(serviceIntent)
                    isOnboardingComplete = true
                }
            )
        }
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
        var chatSheetVisible by remember { mutableStateOf(false) }
        
        // Create ChatViewModel with repository for persistence
        val chatViewModel: ChatViewModel = viewModel()
        
        // Wire up ChatRepository on first composition
        LaunchedEffect(Unit) {
            try {
                val repository = ChatRepository(context)
                chatViewModel.setRepository(repository)
            } catch (e: Exception) {
                // Repository setup failed - chat will work without persistence
            }
        }

        val bottomBarScreens = listOf(
            Screen.Home,
            Screen.ScreenTime,
            Screen.EyeHealth,
            Screen.Posture,
            Screen.Profile,
        )

        val navBackStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = navBackStackEntry?.destination?.route

        // 1. Create a condition: Only show the bottom bar if the current route is one of our main tabs
        val showBottomBar = bottomBarScreens.any { it.route == currentRoute }

        Scaffold(
            // 1. Keep the Scaffold transparent so the screen's background shows through
            containerColor = androidx.compose.ui.graphics.Color.Transparent, 
            bottomBar = {
                // 2. Wrap the MindfulBottomBar in our new condition
                if (showBottomBar) {
                    MindfulBottomBar(
                        navController = navController,
                        screens = bottomBarScreens
                    )
                }
            },
            floatingActionButton = {
                if (currentRoute != Screen.Chat.route && currentRoute != Screen.Profile.route) {
                    ChatFab(onClick = { navController.navigate(Screen.Chat.route) })
                }
            }
        ) { innerPadding ->
            val ignore = innerPadding
            NavHost(
                navController = navController,
                startDestination = Screen.Home.route,
                modifier = Modifier.padding(0.dp)
            ) {                
                composable(Screen.Home.route) { MindfulFlowV2Theme{ HomeScreen(navController = navController) } }
                composable(Screen.ScreenTime.route) { MindfulFlowV2Theme{ScreenTimeScreen()} }
                composable(Screen.EyeHealth.route) { MindfulFlowV2Theme {EyeHealthScreen()} }
                composable(Screen.Posture.route) { MindfulFlowV2Theme{ PostureScreen(navController = navController) } }
                composable(Screen.Profile.route) {
                    MindfulFlowV2Theme{ProfileScreen(authViewModel = authViewModel)}
                }
                composable(Screen.Chat.route) {
                    MindfulFlowV2Theme{ChatbotScreen(navController= navController,viewModel = chatViewModel)}
                }
                // Exercises as sub-route — accessible via quick links and deep links
                composable("exercises") { backStackEntry ->
                    val highlightedId = backStackEntry.arguments?.getString("exerciseId")
                    MindfulFlowV2Theme { ExercisesScreen(highlightedExerciseId = highlightedId) }
                }
                composable("posture_settings") {
                    MindfulFlowV2Theme {
                        PostureSettingsScreen(
                            onNavigateBack = { navController.popBackStack() },
                            onStartCalibration = { navController.navigate("calibration") }
                        )
                    }
                }
                composable("calibration") {
                    MindfulFlowV2Theme {
                        CalibrationScreen(
                            onComplete = { navController.popBackStack() },
                            onCancel = { navController.popBackStack() }
                        )
                    }
                }
            }
        }

        if (chatSheetVisible) {
            ModalBottomSheet(
                onDismissRequest = { chatSheetVisible = false },
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                ChatSheetContent(viewModel = chatViewModel)
            }
        }
        
        // Matrix Intervention overlay when triggered from OverlayService
        if (showMatrixIntervention) {
            MindfulFlowV2Theme {
                MatrixInterventionOverlay(
                    onContinue = {
                        // Just dismiss - the user chose to continue
                    },
                    onSeekWisdom = {
                        // Navigate to chat
                        navController.navigate(Screen.Chat.route)
                    },
                    onDismiss = {
                        showMatrixIntervention = false
                    }
                )
            }
        }
    } else {
        // --- LOGGED OUT ROUTE ---
        // If they are not authenticated, they ONLY see the AuthScreen.
        // Because the state automatically triggers a UI redraw, we don't even need
        // to write manual navigation logic for onLoginSuccess!
        MindfulFlowV2Theme{
        AuthScreen(
            viewModel = authViewModel,
            onLoginSuccess = { /* Automatically handled by state change */ }
        )
      }
    }
}

@Composable
fun MindfulBottomBar(navController: NavHostController, screens: List<Screen>) {
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp)
            .padding(bottom = 12.dp) 
            .background(androidx.compose.ui.graphics.Color.Transparent),
            contentAlignment = Alignment.BottomCenter
    ) {
        NavigationBar(
            modifier = Modifier
                .fillMaxWidth()
                // DECREASED height to 64.dp to tightly hug the selection circle
                .height(64.dp) 
                .shadow(
                  elevation = 12.dp,
                  shape = RoundedCornerShape(50),
                  clip = false
                )
                .clip(RoundedCornerShape(50)), // Pill shape
            containerColor = androidx.compose.ui.graphics.Color.Black,
            tonalElevation = 8.dp,
            // MAGIC FIX: This stops Material 3 from adding invisible bottom padding inside the bar
            windowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0) 
        ) {
            screens.forEach { screen ->
                val isSelected = currentRoute == screen.route
                
                NavigationBarItem(
                    icon = {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                // INCREASED: Size of the white selection circle to 56.dp
                                // (This makes it almost touch the top/bottom of the 64.dp bar)
                                .size(56.dp) 
                                .background(
                                    color = if (isSelected) androidx.compose.ui.graphics.Color.White 
                                            else androidx.compose.ui.graphics.Color.Transparent,
                                    shape = CircleShape
                                )
                        ) {
                            Icon(
                                imageVector = screen.icon,
                                contentDescription = screen.title, 
                                tint = if (isSelected) androidx.compose.ui.graphics.Color.Black 
                                       else androidx.compose.ui.graphics.Color.White.copy(alpha = 0.5f),
                                // INCREASED: Icon size from 24.dp to 32.dp
                                modifier = Modifier.size(32.dp) 
                            )
                        }
                    },
                    selected = isSelected,
                    onClick = {
                        navController.navigate(screen.route) {
                            popUpTo(navController.graph.startDestinationId) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    colors = androidx.compose.material3.NavigationBarItemDefaults.colors(
                        indicatorColor = androidx.compose.ui.graphics.Color.Transparent 
                    )
                )
            }
        }
    }
}

@Composable
fun ChatFab(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = com.example.mindfulflow.ui.theme.LavenderAccent,
        contentColor = androidx.compose.ui.graphics.Color.White,
        shape = CircleShape,
        modifier = Modifier.padding(bottom = 48.dp, end = 16.dp) // Pushes it above the floating nav bar
    ) {
        Icon(
            imageVector = Icons.Default.AutoAwesome, // The sparkle icon from the mockup
            contentDescription = "Ask AI Coach"
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatSheetContent(viewModel: ChatViewModel) {
    val messages by viewModel.messages.collectAsState()
    var inputText by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
    ) {
        Text(
            text = "AI Coach",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 12.dp)
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            reverseLayout = true
        ) {
            items(messages.reversed()) { message ->
                ChatBubble(message = message)
                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        if (false) {
            Text(
                text = "AI Coach is typing...",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(vertical = 4.dp)
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
        ) {
            TextField(
                value = inputText,
                onValueChange = { inputText = it },
                modifier = Modifier.weight(1f),
                placeholder = { Text("Type a message...") },
                colors = TextFieldDefaults.colors(
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant,
                    focusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent,
                    unfocusedIndicatorColor = androidx.compose.ui.graphics.Color.Transparent
                ),
                shape = RoundedCornerShape(24.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            IconButton(
                onClick = {
                    if (inputText.isNotBlank()) {
                        viewModel.sendMessage(inputText)
                        inputText = ""
                    }
                },
                enabled = inputText.isNotBlank()
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Send message"
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
    }
}

@Composable
fun ChatBubble(message: ChatMessage) {
    val alignment = if (message.isUser) {
        androidx.compose.ui.Alignment.End
    } else {
        androidx.compose.ui.Alignment.Start
    }

    val backgroundColor = if (message.isUser) {
        MaterialTheme.colorScheme.primary
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    val textColor = if (message.isUser) {
        MaterialTheme.colorScheme.onPrimary
    } else {
        MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (message.isUser) {
            androidx.compose.foundation.layout.Arrangement.End
        } else {
            androidx.compose.foundation.layout.Arrangement.Start
        }
    ) {
        Card(
            colors = CardDefaults.cardColors(containerColor = backgroundColor),
            shape = RoundedCornerShape(16.dp),
            modifier = Modifier.widthIn(max = 280.dp)
        ) {
            Text(
                text = message.text,
                color = textColor,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}
