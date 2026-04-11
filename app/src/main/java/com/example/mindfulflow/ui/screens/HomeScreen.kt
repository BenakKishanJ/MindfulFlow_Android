package com.example.mindfulflow.ui.screens

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mindfulflow.R
import com.example.mindfulflow.navigation.Screen
import com.example.mindfulflow.services.ContextEngineService
import com.example.mindfulflow.ui.components.QuickLinkCard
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

// ── Font families ─────────────────────────────────────────────────────────────

private val BricolageGrotesque = FontFamily(
    Font(R.font.bricolage_grotesque_extrabold, FontWeight.ExtraBold)
)

private val DMSans = FontFamily(
    Font(R.font.dm_sans_regular, FontWeight.Normal),
    Font(R.font.dm_sans_regular, FontWeight.Medium),
    Font(R.font.dm_sans_bold, FontWeight.SemiBold)
)

/**
 * Home screen redesigned as a bento grid with greeting, illustration, quick links, and key stats.
 *
 * Layout structure:
 * 1. Header: Personalized greeting + date + streak badge
 * 2. Hero illustration (80% width, rounded)
 * 3. Hero metric card: Distraction / Limit
 * 4. Bento stats row: Blink Rate + Posture
 * 5. Quick Actions: Start/Stop Tracking + Chat
 * 6. Section label + Quick Links grid
 * 7. Tracking status / Permission banners (conditional)
 */
@Composable
fun HomeScreen(
    viewModel: ScreenTimeViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel(),
    homeViewModel: HomeViewModel = viewModel(),
    navController: NavController
) {
    val context = LocalContext.current

    val interventionState by InterventionManager.state.collectAsState()
    val userProfile by profileViewModel.userProfile.collectAsState()
    val isTrackingEnabled by profileViewModel.isTrackingEnabled.collectAsState()
    val streakData by homeViewModel.streakData.collectAsState()

    var hasPermission by remember { mutableStateOf(checkPermission(context)) }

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

    val distractionTimeMinutes = interventionState.distractionTimeMinutes
    val thresholdMinutes = interventionState.thresholdMinutes
    val screenTimeFormatted = "$distractionTimeMinutes / $thresholdMinutes min"

    val blinkRate = if (interventionState.bpm > 0) "${interventionState.bpm}/min" else "--/min"
    val postureStatus = interventionState.postureStatus.name
        .lowercase()
        .replaceFirstChar { it.uppercase() }
    val streakCount = streakData?.currentStreak ?: 0

    val trackingButtonColor by animateColorAsState(
        targetValue = if (isTrackingEnabled == true) Cerulean else WillowGreen,
        animationSpec = tween(300),
        label = "trackingColor"
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // ── HEADER ──────────────────────────────────────────────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$greeting, $userName",
                        fontFamily = BricolageGrotesque,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 26.sp,
                        lineHeight = 32.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = currentDate,
                        fontFamily = DMSans,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f)
                    )
                }

                // Streak badge
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(CircleShape)
                        .background(TeaGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Default.LocalFireDepartment,
                            contentDescription = "Streak",
                            tint = MaterialTheme.colorScheme.onBackground,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "$streakCount",
                            fontFamily = JetBrainsMono,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }
        }

        // ── HERO ILLUSTRATION ────────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.home_screen),
                    contentDescription = "Home screen illustration",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(200.dp)
                        .clip(RoundedCornerShape(28.dp))
                )
            }
        }

        // ── HERO METRIC CARD ─────────────────────────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = TeaGreen),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 20.dp)
                ) {
                    Text(
                        text = "Today's Focus",
                        fontFamily = DMSans,
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        letterSpacing = 0.6.sp,
                        color = ScreenTimeLabel
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = screenTimeFormatted,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 34.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "distraction vs. your daily limit",
                        fontFamily = DMSans,
                        fontWeight = FontWeight.Normal,
                        fontSize = 13.sp,
                        color = ScreenTimeLabel
                    )
                }
            }
        }

        // ── BLINK RATE + POSTURE ROW ─────────────────────────────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Blink Rate
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(104.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = FrozenWater),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.Visibility,
                            contentDescription = null,
                            tint = EyeHealthLabel,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = blinkRate,
                                fontFamily = JetBrainsMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 22.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Blink Rate",
                                fontFamily = DMSans,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = EyeHealthLabel
                            )
                        }
                    }
                }

                // Posture
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(104.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = WillowGreen),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Default.Accessibility,
                            contentDescription = null,
                            tint = PostureGoodLabel,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = postureStatus,
                                fontFamily = BricolageGrotesque,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 22.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Posture",
                                fontFamily = DMSans,
                                fontWeight = FontWeight.Medium,
                                fontSize = 12.sp,
                                color = PostureGoodLabel
                            )
                        }
                    }
                }
            }
        }

        // ── QUICK ACTIONS ─────────────────────────────────────────────────────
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
                        .height(52.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = trackingButtonColor,
                        contentColor = Color.White
                    ),
                    shape = RoundedCornerShape(18.dp),
                    elevation = ButtonDefaults.buttonElevation(0.dp)
                ) {
                    Icon(
                        imageVector = if (isTrackingEnabled == true) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isTrackingEnabled == true) "Pause" else "Start",
                        fontFamily = DMSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }

                OutlinedButton(
                    onClick = { navController.navigate(Screen.Chat.route) },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Cerulean),
                    border = androidx.compose.foundation.BorderStroke(1.5.dp, Cerulean.copy(alpha = 0.6f)),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Chat,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Ask AI",
                        fontFamily = DMSans,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                }
            }
        }

        // ── QUICK LINKS ───────────────────────────────────────────────────────
        item {
            Text(
                text = "Quick Links",
                fontFamily = BricolageGrotesque,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 18.sp,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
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
        }

        // ── TRACKING STATUS BANNER ────────────────────────────────────────────
        if (isTrackingEnabled == false) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.6f)
                    ),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PauseCircleOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Tracking is paused",
                                fontFamily = DMSans,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                        TextButton(
                            onClick = {
                                context.startService(Intent(context, ContextEngineService::class.java))
                                profileViewModel.toggleTracking(context, true)
                            },
                            colors = ButtonDefaults.textButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Text(
                                text = "Resume",
                                fontFamily = DMSans,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }

        // ── PERMISSION BANNER ─────────────────────────────────────────────────
        if (!hasPermission) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = FrozenWater),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = Cerulean,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Permission Required",
                                fontFamily = BricolageGrotesque,
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Usage Access is needed to monitor your screen time accurately.",
                            fontFamily = DMSans,
                            fontWeight = FontWeight.Normal,
                            fontSize = 13.sp,
                            lineHeight = 19.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = {
                                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Cerulean),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth(),
                            elevation = ButtonDefaults.buttonElevation(0.dp)
                        ) {
                            Text(
                                text = "Open Settings",
                                fontFamily = DMSans,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        TextButton(onClick = { hasPermission = checkPermission(context) }) {
                            Text(
                                text = "I've granted permission",
                                fontFamily = DMSans,
                                fontWeight = FontWeight.Normal,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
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