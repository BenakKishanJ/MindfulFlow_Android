package com.example.mindfulflow.ui.screens

import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.PostureStatus
import com.example.mindfulflow.R
import com.example.mindfulflow.repository.AppCategoryRepository
import com.example.mindfulflow.repository.PostureHistoryRepository
import com.example.mindfulflow.services.ContextEngineService
import com.example.mindfulflow.ui.components.BentoLineChart
import com.example.mindfulflow.ui.components.EmptyStateCard
import com.example.mindfulflow.ui.components.PostureStatusBadge
import com.example.mindfulflow.ui.theme.Cerulean
import com.example.mindfulflow.ui.theme.DistractionRed
import com.example.mindfulflow.ui.theme.FrozenWater
import com.example.mindfulflow.ui.theme.MindfulFlowTheme
import com.example.mindfulflow.ui.theme.TeaGreen
import com.example.mindfulflow.ui.theme.WillowGreen
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// ── Font families ─────────────────────────────────────────────────────────────
private val BricolageGrotesqueEB = FontFamily(
    Font(R.font.bricolage_grotesque_extrabold, FontWeight.ExtraBold)
)
private val DMSansBold = FontFamily(
    Font(R.font.dm_sans_bold, FontWeight.Bold)
)
private val DMSansRegular = FontFamily(
    Font(R.font.dm_sans_regular, FontWeight.Normal)
)
private val JBMonoMedium = FontFamily(
    Font(R.font.jetbrains_mono_medium, FontWeight.Medium)
)
private val JBMonoRegular = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal)
)

// ── Screen ────────────────────────────────────────────────────────────────────
@Composable
fun PostureScreen(
    profileViewModel: ProfileViewModel = viewModel(),
    navController: NavHostController? = null
) {
    val context = LocalContext.current
    val isPostureEnabled by profileViewModel.isPostureEnabled.collectAsState(initial = false)

    val interventionState by InterventionManager.state.collectAsState()
    val postureStatus = interventionState.postureStatus
    val currentAngle = interventionState.eulerAngleX

    val postureScore = when (postureStatus) {
        PostureStatus.GOOD    -> 100
        PostureStatus.FAIR    -> 60
        PostureStatus.POOR    -> 30
        PostureStatus.UNKNOWN -> 0
    }

    val appCategoryRepo = remember {
        AppCategoryRepository(context, FirebaseFirestore.getInstance())
    }
    val slouchCount by appCategoryRepo.slouchCountToday().collectAsState(initial = 0)
    val isCalibrated by appCategoryRepo.isCalibrationComplete().collectAsState(initial = false)

    var postureTrend by remember { mutableStateOf(listOf<Float>()) }
    var isHistoryLoading by remember { mutableStateOf(false) }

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

    val recommendedExercises = listOf(
        "Chin Tucks" to Pair("Strengthen neck muscles and reduce forward head posture", "https://youtu.be/in9ubCilsT8"),
        "Shoulder Blade Squeezes" to Pair("Improve upper back alignment", "https://youtube.com/shorts/u9OQMBPrFgI"),
        "Wall Angels" to Pair("Open chest and improve thoracic mobility", "https://youtube.com/shorts/af9dNvQYCx0"),
        "Cat-Cow Stretch" to Pair("Increase spinal flexibility", "https://youtube.com/shorts/af9dNvQYCx0")
    )

    // Derive colors from posture status
    val statusColor = when (postureStatus) {
        PostureStatus.GOOD    -> WillowGreen
        PostureStatus.FAIR    -> Cerulean
        PostureStatus.POOR    -> DistractionRed
        PostureStatus.UNKNOWN -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val heroContainerColor = when (postureStatus) {
        PostureStatus.GOOD    -> TeaGreen
        PostureStatus.FAIR    -> FrozenWater.copy(alpha = 0.5f)
        PostureStatus.POOR    -> DistractionRed.copy(alpha = 0.08f)
        PostureStatus.UNKNOWN -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // ── PAGE TITLE ───────────────────────────────────────────────────────
        item {
            Column {
                Text(
                    text = "Posture",
                    fontFamily = BricolageGrotesqueEB,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Monitor and improve your sitting posture",
                    fontFamily = DMSansRegular,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.padding(top = 3.dp)
                )
            }
        }

        // ── ILLUSTRATION ─────────────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.posture_screen),
                    contentDescription = "Posture illustration",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(200.dp)
                        .clip(RoundedCornerShape(28.dp))
                )
            }
        }

        // ── HERO STATUS + SCORE CARD ─────────────────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = heroContainerColor),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Status side
                    Column {
                        Text(
                            text = "Current Status",
                            fontFamily = DMSansRegular,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            letterSpacing = 0.4.sp
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        PostureStatusBadge(status = postureStatus)
                        if (currentAngle != 0f) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(statusColor.copy(alpha = 0.12f))
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "${"%.1f".format(currentAngle)}° angle",
                                    fontFamily = JBMonoRegular,
                                    fontSize = 11.sp,
                                    color = statusColor
                                )
                            }
                        }
                    }

                    // Score side
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "Score",
                            fontFamily = DMSansRegular,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "$postureScore",
                            fontFamily = JBMonoMedium,
                            fontWeight = FontWeight.Medium,
                            fontSize = 52.sp,
                            color = statusColor
                        )
                        Text(
                            text = "out of 100",
                            fontFamily = DMSansRegular,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }
                }
            }
        }

        // ── SLOUCH COUNT + CALIBRATION BENTO ROW ────────────────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Slouch count
                PostureStat(
                    icon = Icons.Default.Warning,
                    iconTint = DistractionRed,
                    containerColor = DistractionRed.copy(alpha = 0.08f),
                    value = "$slouchCount",
                    label = "Slouches today",
                    modifier = Modifier.weight(1f)
                )

                // Calibration
                val calibColor = if (isCalibrated) WillowGreen else DistractionRed
                PostureStat(
                    icon = if (isCalibrated) Icons.Default.CheckCircle else Icons.Default.Error,
                    iconTint = calibColor,
                    containerColor = calibColor.copy(alpha = 0.08f),
                    value = if (isCalibrated) "Done" else "Needed",
                    label = if (isCalibrated) "Calibrated" else "Not calibrated",
                    valueColor = calibColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // ── 7-DAY TREND HEADER ────────────────────────────────────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "7-Day Trend",
                    fontFamily = BricolageGrotesqueEB,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                if (isHistoryLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                        color = Cerulean
                    )
                }
            }
        }

        // ── TREND CHART ───────────────────────────────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Box(modifier = Modifier.padding(16.dp)) {
                    BentoLineChart(
                        values = if (postureTrend.isNotEmpty() && postureTrend.any { it > 0 })
                            postureTrend
                        else
                            listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f),
                        label = "Posture Score",
                        isActive = !isHistoryLoading && postureTrend.isNotEmpty() && postureTrend.any { it > 0 }
                    )
                }
            }
        }

        // ── QUICK CALIBRATION BUTTON ─────────────────────────────────────────
        item {
            Button(
                onClick = {
                    val intent = Intent(
                        context,
                        com.example.mindfulflow.MainActivity::class.java
                    ).apply { putExtra("open_screen", "calibration") }
                    context.startActivity(intent)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Cerulean,
                    contentColor = Color.White
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Quick Calibration",
                    fontFamily = DMSansBold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }

        // ── EXERCISES HEADER ──────────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Recommended Exercises",
                fontFamily = BricolageGrotesqueEB,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // ── EXERCISE CARDS ────────────────────────────────────────────────────
        recommendedExercises.forEach { (title, descAndUrl) ->
            val (description, youtubeUrl) = descAndUrl
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            try {
                                val intent = android.content.Intent(
                                    android.content.Intent.ACTION_VIEW,
                                    android.net.Uri.parse(youtubeUrl)
                                )
                                intent.setPackage("com.google.android.youtube")
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                try {
                                    context.startActivity(
                                        android.content.Intent(
                                            android.content.Intent.ACTION_VIEW,
                                            android.net.Uri.parse(youtubeUrl)
                                        )
                                    )
                                } catch (e2: Exception) {
                                    Toast.makeText(context, "Cannot open video", Toast.LENGTH_SHORT).show()
                                }
                            }
                        },
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    ),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(WillowGreen.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = null,
                                tint = WillowGreen,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = title,
                                fontFamily = DMSansBold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = description,
                                fontFamily = DMSansRegular,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // ── SETTINGS CARD ─────────────────────────────────────────────────────
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                ),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(0.dp)
                ) {
                    // Posture Settings nav row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { navController?.navigate("posture_settings") }
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Cerulean.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    tint = Cerulean,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Posture Settings",
                                    fontFamily = DMSansBold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Alerts, thresholds, quiet hours",
                                    fontFamily = DMSansRegular,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f)
                    )

                    // Posture Tracking toggle row
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(WillowGreen.copy(alpha = 0.1f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Accessibility,
                                    contentDescription = null,
                                    tint = WillowGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Column {
                                Text(
                                    text = "Posture Tracking",
                                    fontFamily = DMSansBold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Monitor your posture throughout the day",
                                    fontFamily = DMSansRegular,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isPostureEnabled,
                            onCheckedChange = { enabled ->
                                profileViewModel.togglePostureTracking(context, enabled)
                                if (enabled) context.startService(
                                    Intent(context, ContextEngineService::class.java)
                                )
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = WillowGreen,
                                checkedTrackColor = WillowGreen.copy(alpha = 0.4f)
                            )
                        )
                    }
                }
            }
        }

        // FAB clearance
        item { Spacer(modifier = Modifier.height(96.dp)) }
    }
}

// ── Reusable stat card ────────────────────────────────────────────────────────
@Composable
private fun PostureStat(
    icon: ImageVector,
    iconTint: Color,
    containerColor: Color,
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onBackground
) {
    Card(
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
            Column {
                Text(
                    text = value,
                    fontFamily = JBMonoMedium,
                    fontWeight = FontWeight.Medium,
                    fontSize = 22.sp,
                    color = valueColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = label,
                    fontFamily = DMSansRegular,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ── Utility ───────────────────────────────────────────────────────────────────
private fun getExerciseIdForTitle(title: String): String = when (title) {
    "Chin Tucks"               -> "p0"
    "Shoulder Blade Squeezes"  -> "p1"
    "Wall Angels"              -> "p2"
    "Cat-Cow Stretch"          -> "p3"
    else                       -> "p0"
}

@Preview(showBackground = true)
@Composable
private fun PostureScreenPreview() {
    MindfulFlowTheme {
        PostureScreen()
    }
}