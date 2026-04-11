package com.example.mindfulflow.ui.screens

import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.PostureStatus
import com.example.mindfulflow.R
import com.example.mindfulflow.repository.AppCategoryRepository
import com.example.mindfulflow.repository.PostureHistoryRepository
import com.example.mindfulflow.services.ContextEngineService
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.example.mindfulflow.ui.components.BentoCard
import com.example.mindfulflow.ui.components.BentoLineChart
import com.example.mindfulflow.ui.components.EmptyStateCard
import com.example.mindfulflow.ui.components.PostureStatusBadge
import com.example.mindfulflow.ui.theme.JetBrainsMono
import com.example.mindfulflow.ui.theme.MindfulFlowTheme

/**
 * Posture screen rebuilt as a full bento layout using LazyColumn.
 *
 * Layout structure:
 * 1. Header: "Posture" title + placeholder illustration
 * 2. Current posture status (Good/Fair/Poor) + posture score (0-100)
 * 3. Stats row: Today's slouch count + Calibration status
 * 4. Posture trend chart (7 days)
 * 5. Quick calibration button
 * 6. Recommended posture exercises section (hardcoded list)
 * 7. Link to posture settings
 */
@Composable
fun PostureScreen(
    profileViewModel: ProfileViewModel = viewModel(),
    navController: NavHostController? = null
) {
    val context = LocalContext.current
    val isPostureEnabled by profileViewModel.isPostureEnabled.collectAsState(initial = false)

    // Observe live data from InterventionManager
    val interventionState by InterventionManager.state.collectAsState()
    val postureStatus = interventionState.postureStatus
    val currentAngle = interventionState.eulerAngleX

    // Calculate posture score based on status
    val postureScore = when (postureStatus) {
        PostureStatus.GOOD -> 100
        PostureStatus.FAIR -> 60
        PostureStatus.POOR -> 30
        PostureStatus.UNKNOWN -> 0
    }

    // Get slouch count and calibration status from repository
    val appCategoryRepo = remember { AppCategoryRepository(context, com.google.firebase.firestore.FirebaseFirestore.getInstance()) }
    val slouchCount by appCategoryRepo.slouchCountToday().collectAsState(initial = 0)
    val isCalibrated by appCategoryRepo.isCalibrationComplete().collectAsState(initial = false)

    // Placeholder for posture trend - will be loaded from repository in plan 17-03
    var postureTrend by remember { mutableStateOf(listOf<Float>()) }
    var isHistoryLoading by remember { mutableStateOf(false) }

    // Load posture history from Firestore if authenticated
    LaunchedEffect(Unit) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser != null) {
            isHistoryLoading = true
            try {
                val postureHistoryRepo = PostureHistoryRepository(context, FirebaseFirestore.getInstance())
                postureHistoryRepo.getDailyAveragedScores(currentUser.uid, 7).collect { scores ->
                    postureTrend = scores
                    isHistoryLoading = false
                }
            } catch (e: Exception) {
                Log.e("PostureScreen", "Error loading posture history", e)
                isHistoryLoading = false
            }
        }
    }

    if (!isPostureEnabled) {
        EmptyStateCard(
            illustration = R.drawable.illust_empty_posture,
            title = "No posture data yet",
            description = "Enable posture tracking to monitor your sitting habits and get gentle reminders when you slouch.",
            ctaText = "Enable Tracking",
            onCtaClick = {
                profileViewModel.togglePostureTracking(context, true)
                context.startService(Intent(context, ContextEngineService::class.java))
            }
        )
        return
    }

    // Placeholder data — will be wired to real ViewModel in future phase
    val recommendedExercises = listOf(
        "Chin Tucks" to Pair("Strengthen neck muscles and reduce forward head posture", "https://youtu.be/in9ubCilsT8"),
        "Shoulder Blade Squeezes" to Pair("Improve upper back alignment", "https://youtube.com/shorts/u9OQMBPrFgI"),
        "Wall Angels" to Pair("Open chest and improve thoracic mobility", "https://youtube.com/shorts/af9dNvQYCx0"),
        "Cat-Cow Stretch" to Pair("Increase spinal flexibility", "https://youtube.com/shorts/af9dNvQYCx0")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- HEADER: Title + Illustration ---
        item {
            Column {
                Text(
                    text = "Posture",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Monitor and improve your sitting posture",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }

        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Default.Accessibility,
                        contentDescription = null,
                        modifier = Modifier.size(40.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Posture tracking active",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
            }
        }

        // --- POSTURE STATUS + SCORE ---
        item {
            BentoCard(isActive = true) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Current Status",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        PostureStatusBadge(status = postureStatus)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Score",
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$postureScore",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 36.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "out of 100",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (currentAngle != 0f) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Angle: ${"%.1f".format(currentAngle)}°",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }

        // --- STATS ROW: Slouch Count + Calibration ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                BentoCard(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = "$slouchCount",
                                fontFamily = JetBrainsMono,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Slouches today",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                BentoCard(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isCalibrated) Icons.Default.CheckCircle else Icons.Default.Error,
                            contentDescription = null,
                            tint = if (isCalibrated) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                        Column {
                            Text(
                                text = if (isCalibrated) "Calibrated" else "Not calibrated",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isCalibrated) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = if (isCalibrated) "Baseline set" else "Calibration needed",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // --- POSTURE TREND CHART ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "7-Day Trend",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (isHistoryLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                }
            }
        }

        item {
            BentoLineChart(
                values = if (postureTrend.isNotEmpty() && postureTrend.any { it > 0 }) postureTrend else listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f),
                label = "Posture Score",
                isActive = !isHistoryLoading && postureTrend.isNotEmpty() && postureTrend.any { it > 0 }
            )
        }

        // --- QUICK CALIBRATION BUTTON ---
        item {
            Button(
                onClick = {
                    val intent = Intent(context, com.example.mindfulflow.MainActivity::class.java).apply {
                        putExtra("open_screen", "calibration")
                    }
                    context.startActivity(intent)
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                Icon(Icons.Default.Tune, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Quick Calibration", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }

        // --- RECOMMENDED EXERCISES ---
        item {
            Text(
                text = "Recommended Exercises",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        recommendedExercises.forEach { (title, descAndUrl) ->
            val (description, youtubeUrl) = descAndUrl
            val exerciseId = getExerciseIdForTitle(title)
            item {
                BentoCard(
                    modifier = Modifier.clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        try {
                            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(youtubeUrl))
                            intent.setPackage("com.google.android.youtube")
                            context.startActivity(intent)
                        } catch (e: Exception) {
                            try {
                                val browserIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(youtubeUrl))
                                context.startActivity(browserIntent)
                            } catch (e2: Exception) {
                                Toast.makeText(context, "Cannot open video", Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.FitnessCenter,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = description,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(top = 2.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        // --- LINK TO SETTINGS ---
        item {
            BentoCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navController?.navigate("posture_settings") }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Settings,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(24.dp)
                            )
                            Column {
                                Text(
                                    text = "Posture Settings",
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Alerts, thresholds, quiet hours",
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Posture Tracking",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Monitor your posture throughout the day",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isPostureEnabled,
                            onCheckedChange = { enabled ->
                                profileViewModel.togglePostureTracking(context, enabled)
                                if (enabled) {
                                    context.startService(Intent(context, ContextEngineService::class.java))
                                }
                            }
                        )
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
 * Maps exercise title to exercise ID for navigation.
 */
private fun getExerciseIdForTitle(title: String): String = when (title) {
    "Chin Tucks" -> "p0"
    "Shoulder Blade Squeezes" -> "p1"
    "Wall Angels" -> "p2"
    "Cat-Cow Stretch" -> "p3"
    else -> "p0"
}

@Preview(showBackground = true)
@Composable
private fun PostureScreenPreview() {
    MindfulFlowTheme {
        PostureScreen()
    }
}
