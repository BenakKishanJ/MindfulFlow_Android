package com.example.mindfulflow.ui.screens

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mindfulflow.R
import com.example.mindfulflow.navigation.Screen
import com.example.mindfulflow.services.ContextEngineService
import com.example.mindfulflow.ui.components.MetricCard
import com.example.mindfulflow.ui.components.QuickLinkCard
import com.example.mindfulflow.ui.components.StatCard
import com.example.mindfulflow.ui.components.TrendDirection
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.ui.theme.Cerulean
import com.example.mindfulflow.ui.theme.EyeHealthLabel
import com.example.mindfulflow.ui.theme.FrozenWater
import com.example.mindfulflow.ui.theme.JetBrainsMono
import com.example.mindfulflow.ui.theme.PostureGoodLabel
import com.example.mindfulflow.ui.theme.ScreenTimeLabel
import com.example.mindfulflow.ui.theme.TeaGreen
import com.example.mindfulflow.ui.theme.WillowGreen
import java.text.SimpleDateFormat
import java.util.*

/**
 * Home screen redesigned as a bento grid with greeting, quick links, and key stats overview.
 *
 * Layout structure:
 * 1. Header: Personalized greeting + date
 * 2. Placeholder illustration box
 * 3. Stats row: Screen time + Blink rate
 * 4. Stats row: Posture + Streak
 * 5. Quick links row: Screen Time, Eye Health, Posture, Exercises
 * 6. Tracking status card (if paused)
 */
@Composable
fun HomeScreen(
    viewModel: ScreenTimeViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel(),
    homeViewModel: HomeViewModel = viewModel(),
    navController: NavController
) {
    val context = LocalContext.current

    // Collect real-time state from InterventionManager
    val interventionState by InterventionManager.state.collectAsState()

    // Collect data from ViewModels
    val usageData by viewModel.usageData.collectAsState()
    val userProfile by profileViewModel.userProfile.collectAsState()
    val isTrackingEnabled by profileViewModel.isTrackingEnabled.collectAsState()
    val streakData by homeViewModel.streakData.collectAsState()

    // Check for the system permission
    var hasPermission by remember { mutableStateOf(checkPermission(context)) }

    // Compute greeting based on time of day
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    val userName = userProfile?.username?.takeIf { it.isNotBlank() } ?: "there"
    val currentDate = remember {
        SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date())
    }

    // Compute screen time total - use InterventionManager real-time data
    val realTimeScreenMinutes = interventionState.totalScreenTimeMinutes
    val distractionTimeMinutes = interventionState.distractionTimeMinutes
    val thresholdMinutes = interventionState.thresholdMinutes
    val screenTimeFormatted = remember(distractionTimeMinutes, thresholdMinutes) {
        "$distractionTimeMinutes / $thresholdMinutes min"
    }

    // Real-time values from InterventionManager
    val blinkRate = if (interventionState.bpm > 0) "${interventionState.bpm}/min" else "--/min"
    val postureStatus = interventionState.postureStatus.name.lowercase().replaceFirstChar { it.uppercase() }
    val streakCount = streakData?.currentStreak ?: 0

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- GREETING HEADER ---
        item {
            Column {
                Text(
                    text = "$greeting, $userName",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = currentDate,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        // --- ILLUSTRATION BOX ---
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .clip(RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.home_screen),
                    contentDescription = "Home screen illustration",
                    modifier = Modifier.fillMaxWidth(0.8f)
                )
            }
        }

        // --- DAILY SUMMARY SECTION ---
        // Hero Card: Screen Time - shows distraction time / threshold
        item {
            MetricCard(
                value = screenTimeFormatted,
                label = "Distraction / Limit",
                containerColor = TeaGreen,
                labelColor = ScreenTimeLabel,
                modifier = Modifier.fillMaxWidth()
            )
        }

        // Secondary metrics row: Blink Rate + Posture
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MetricCard(
                    value = blinkRate,
                    label = "Blink Rate",
                    containerColor = FrozenWater,
                    labelColor = EyeHealthLabel,
                    modifier = Modifier.weight(1f)
                )
                MetricCard(
                    value = postureStatus,
                    label = "Posture",
                    containerColor = WillowGreen,
                    labelColor = PostureGoodLabel,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // --- QUICK ACTIONS ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = {
                        if (isTrackingEnabled == true) {
                            context.stopService(Intent(context, ContextEngineService::class.java))
                            profileViewModel.toggleTracking(context, false)
                        } else {
                            context.startService(Intent(context, ContextEngineService::class.java))
                            profileViewModel.toggleTracking(context, true)
                        }
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Cerulean,
                        contentColor = FrozenWater
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = if (isTrackingEnabled == true) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(if (isTrackingEnabled == true) "Stop Tracking" else "Start Tracking")
                }

                Button(
                    onClick = { navController.navigate(Screen.Chat.route) },
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Cerulean,
                        contentColor = FrozenWater
                    ),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = null
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Chat with AI")
                }
            }
        }

        // --- QUICK LINKS ---
        item {
            Text(
                text = "Quick Links",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickLinkCard(
                    icon = Icons.Default.AccessTime,
                    label = "Screen Time",
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Screen.ScreenTime.route) }
                )
                QuickLinkCard(
                    icon = Icons.Default.Visibility,
                    label = "Eye Health",
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Screen.EyeHealth.route) }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                QuickLinkCard(
                    icon = Icons.Default.Accessibility,
                    label = "Posture",
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate(Screen.Posture.route) }
                )
                QuickLinkCard(
                    icon = Icons.Default.FitnessCenter,
                    label = "Exercises",
                    modifier = Modifier.weight(1f),
                    onClick = { navController.navigate("exercises") }
                )
            }
        }

        // --- TRACKING STATUS ---
        if (isTrackingEnabled == false) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Tracking is paused",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            fontWeight = FontWeight.Medium
                        )
                        Button(
                            onClick = {
                                context.startService(
                                    Intent(context, ContextEngineService::class.java)
                                )
                                profileViewModel.toggleTracking(context, true)
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text("Start")
                        }
                    }
                }
            }
        }

        // --- PERMISSION WARNING ---
        if (hasPermission == false) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    shape = RoundedCornerShape(24.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Usage Access permission is required to track screen time.",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                context.startActivity(
                                    Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)
                                )
                            }
                        ) {
                            Text("Open Settings")
                        }
                        TextButton(
                            onClick = { hasPermission = checkPermission(context) }
                        ) {
                            Text("I've granted permission")
                        }
                    }
                }
            }
        }

        // Bottom spacer for navigation bar
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

/**
 * Checks if the app has Usage Stats permission.
 */
private fun checkPermission(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        appOps.unsafeCheckOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
    } else {
        appOps.checkOpNoThrow(
            AppOpsManager.OPSTR_GET_USAGE_STATS,
            Process.myUid(),
            context.packageName
        )
    }
    return mode == AppOpsManager.MODE_ALLOWED
}
