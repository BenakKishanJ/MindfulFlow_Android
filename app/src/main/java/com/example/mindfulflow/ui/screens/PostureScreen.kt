package com.example.mindfulflow.ui.screens

import android.content.Intent
import android.util.Log
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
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
import com.example.mindfulflow.ui.theme.*
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

// ── Font families ─────────────────────────────────────────────────────────────
private val BricolageGrotesqueEB = FontFamily(Font(R.font.bricolage_grotesque_extrabold, FontWeight.ExtraBold))
private val DMSansBold = FontFamily(Font(R.font.dm_sans_bold, FontWeight.Bold))
private val DMSansRegular = FontFamily(Font(R.font.dm_sans_regular, FontWeight.Normal))
private val JBMonoMedium = FontFamily(Font(R.font.jetbrains_mono_medium, FontWeight.Medium))
private val JBMonoRegular = FontFamily(Font(R.font.jetbrains_mono_regular, FontWeight.Normal))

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

    val appCategoryRepo = remember { AppCategoryRepository(context, FirebaseFirestore.getInstance()) }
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

    // Dynamic color for the status badges
    val statusColor = when (postureStatus) {
        PostureStatus.GOOD    -> LimeAccent
        PostureStatus.FAIR    -> LightBlueAccent
        PostureStatus.POOR    -> DistractionRed
        PostureStatus.UNKNOWN -> Color.White
    }

    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val headerHeight = screenHeight * 0.4f // Top 40%

    // -- Background Layer (Fixed Header) --
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // Full Header Background Image
        Image(
            painter = painterResource(id = R.drawable.posture_screen), // Ensure you have this asset
            contentDescription = "Header Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
        )

        // Header Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .height(headerHeight)
                .padding(horizontal = 24.dp, vertical = 24.dp)
        ) {
            // Logo Row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.mindfulflow_logo_white),
                    contentDescription = "Logo",
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "MindfulFlow",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Hero Text
            Column(modifier = Modifier.fillMaxWidth(0.4f)) {
                Text(
                    text = "Posture",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 32.sp),
                    color = Color.White,
                    lineHeight = 36.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Monitor and improve your sitting habits",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White.copy(alpha = 0.8f)
                )
            }
        }

        // Profile Picture Top Right
        Image(
            painter = painterResource(id = R.drawable.neutral_profile),
            contentDescription = "Profile",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .statusBarsPadding()
                .padding(top = 24.dp, end = 24.dp)
                .size(40.dp)
                .clip(CircleShape)
                .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
        )

        // -- Foreground Layer (Scrollable Bottom Sheet) --
        val scrollState = rememberScrollState()
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            // Transparent spacer to expose the header behind it
            Spacer(modifier = Modifier.height(headerHeight - 40.dp))
            
            // The Bottom Sheet Container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = screenHeight - headerHeight + 40.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 24.dp)
            ) {
                
                // ── HERO STATUS + SCORE CARD (V2 Solid Style) ─────────────────────────
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, LightBlueAccent.darken(), RoundedCornerShape(28.dp)),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = LightBlueAccent),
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
                                text = "CURRENT STATUS",
                                fontFamily = DMSansBold,
                                fontSize = 11.sp,
                                color = Color(0xCC000000),
                                letterSpacing = 1.sp
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            
                            // Black pill for status text
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color.Black)
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = postureStatus.name,
                                    color = statusColor,
                                    fontFamily = DMSansBold,
                                    fontSize = 12.sp
                                )
                            }

                            if (currentAngle != 0f) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(20.dp))
                                        .background(Color.Black)
                                        .padding(horizontal = 12.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "${"%.1f".format(currentAngle)}° angle",
                                        fontFamily = JBMonoRegular,
                                        fontSize = 11.sp,
                                        color = Color.White
                                    )
                                }
                            }
                        }

                        // Score side
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "SCORE",
                                fontFamily = DMSansBold,
                                fontSize = 11.sp,
                                color = Color(0xCC000000),
                                letterSpacing = 1.sp
                            )
                            Text(
                                text = "$postureScore",
                                fontFamily = JBMonoMedium,
                                fontWeight = FontWeight.Medium,
                                fontSize = 64.sp, // Scaled slightly to fit nice alongside pills
                                color = Color(0xFF191C1A)
                            )
                            Text(
                                text = "out of 100",
                                fontFamily = DMSansBold,
                                fontSize = 13.sp,
                                color = Color(0xCC000000)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── SLOUCH COUNT + CALIBRATION BENTO ROW (V2 Bento Cards) ───────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Slouch count (White card for clean contrast)
                    StatCard(
                        title = "Slouches",
                        value = "$slouchCount",
                        icon = Icons.Default.Warning,
                        backgroundColor = WhiteCardBg,
                        modifier = Modifier.weight(1f)
                    )

                    // Calibration status
                    val calibColor = if (isCalibrated) LimeAccent else LightBlueAccent
                    StatCard(
                        title = "Calibration",
                        value = if (isCalibrated) "Done" else "Needed",
                        icon = if (isCalibrated) Icons.Default.CheckCircle else Icons.Default.Error,
                        backgroundColor = calibColor,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ── 7-DAY TREND HEADER ────────────────────────────────────────────────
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
                        color = Color.White
                    )
                    if (isHistoryLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(16.dp),
                            strokeWidth = 2.dp,
                            color = LightBlueAccent
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))

                // ── TREND CHART (V2 Hollow Style) ─────────────────────────────────────
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LightBlueAccent.copy(alpha = 0.4f), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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

                Spacer(modifier = Modifier.height(24.dp))

                // ── QUICK CALIBRATION BUTTON (V2 Solid Outline Pill) ─────────────────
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
                        .height(56.dp)
                        .border(2.dp, LightBlueAccent.darken(), CircleShape),
                    shape = CircleShape,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = LightBlueAccent,
                        contentColor = Color(0xFF191C1A) // Dark text to match the solid V2 buttons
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

                Spacer(modifier = Modifier.height(32.dp))

                // ── EXERCISES HEADER ──────────────────────────────────────────────────
                Text(
                    text = "Recommended Exercises",
                    fontFamily = BricolageGrotesqueEB,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(12.dp))

                // ── EXERCISE CARDS (V2 Hollow Style) ──────────────────────────────────
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    recommendedExercises.forEach { (title, descAndUrl) ->
                        val (description, youtubeUrl) = descAndUrl
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .border(1.dp, LightBlueAccent.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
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
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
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
                                        .background(LightBlueAccent.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = null,
                                        tint = LightBlueAccent,
                                        modifier = Modifier.size(26.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        fontFamily = DMSansBold,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = description,
                                        fontFamily = DMSansRegular,
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.6f),
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.35f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // ── SETTINGS CARD (V2 Hollow Style) ───────────────────────────────────
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LightBlueAccent.copy(alpha = 0.4f), RoundedCornerShape(24.dp)),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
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
                                        .background(LightBlueAccent.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Settings,
                                        contentDescription = null,
                                        tint = LightBlueAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Posture Settings",
                                        fontFamily = DMSansBold,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Alerts, thresholds, quiet hours",
                                        fontFamily = DMSansRegular,
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.6f)
                                    )
                                }
                            }
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = Color.White.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        HorizontalDivider(
                            color = Color.White.copy(alpha = 0.08f),
                            modifier = Modifier.padding(vertical = 8.dp)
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
                                        .background(LightBlueAccent.copy(alpha = 0.15f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Accessibility,
                                        contentDescription = null,
                                        tint = LightBlueAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = "Posture Tracking",
                                        fontFamily = DMSansBold,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "Monitor your posture throughout the day",
                                        fontFamily = DMSansRegular,
                                        fontSize = 12.sp,
                                        color = Color.White.copy(alpha = 0.6f)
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
                                    checkedThumbColor = LightBlueAccent,
                                    checkedTrackColor = LightBlueAccent.copy(alpha = 0.4f),
                                    uncheckedThumbColor = Color.Gray,
                                    uncheckedTrackColor = Color.DarkGray
                                )
                            )
                        }
                    }
                }

                // FAB clearance
                Spacer(modifier = Modifier.height(120.dp))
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
