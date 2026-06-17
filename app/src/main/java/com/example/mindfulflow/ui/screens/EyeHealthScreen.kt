package com.example.mindfulflow.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.outlined.TrackChanges
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.example.mindfulflow.OcularHealthStatus
import com.example.mindfulflow.R
import com.example.mindfulflow.services.ContextEngineService
import com.example.mindfulflow.ui.components.EmptyStateCard
import com.example.mindfulflow.ui.theme.*

// ── Font families ─────────────────────────────────────────────────────────────
private val BricolageGrotesqueEB = FontFamily(Font(R.font.bricolage_grotesque_extrabold, FontWeight.ExtraBold))
private val DMSansBold = FontFamily(Font(R.font.dm_sans_bold, FontWeight.Bold))
private val DMSansRegular = FontFamily(Font(R.font.dm_sans_regular, FontWeight.Normal))
private val JBMonoMedium = FontFamily(Font(R.font.jetbrains_mono_medium, FontWeight.Medium))
private val JBMonoRegular = FontFamily(Font(R.font.jetbrains_mono_regular, FontWeight.Normal))

// ── Screen ────────────────────────────────────────────────────────────────────
@Composable
fun EyeHealthScreen(
    profileViewModel: ProfileViewModel = viewModel()
) {
    val context = LocalContext.current
    val eyeHealthViewModel: EyeHealthViewModel = viewModel()
    val ocularState by eyeHealthViewModel.ocularState.collectAsState()
    val isTrackingEnabled by profileViewModel.isTrackingEnabled.collectAsState(initial = false)

    if (!isTrackingEnabled) {
        EmptyStateCard(
            illustration = R.drawable.illust_empty_eyehealth,
            title = "Start Eye Health Tracking",
            description = "Enable camera tracking to monitor your blink rate and get personalized eye health insights.",
            ctaText = "Enable Tracking",
            onCtaClick = {
                profileViewModel.toggleTracking(context, true)
                context.startService(Intent(context, ContextEngineService::class.java))
            }
        )
        return
    }

    val statusColor = when (ocularState.ocularStatus) {
        OcularHealthStatus.HEALTHY  -> LimeAccent
        OcularHealthStatus.STRAINED -> MaterialTheme.colorScheme.error
        OcularHealthStatus.TRACKING -> LavenderAccent
        OcularHealthStatus.UNKNOWN  -> WhiteCardBg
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
            painter = painterResource(id = R.drawable.eye_screen), 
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
                    text = "Eye Health",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 32.sp),
                    color = Color.White,
                    lineHeight = 36.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Monitor your ocular wellness",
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
                
                // ── HERO BLINK RATE CARD (V2 Solid Style) ─────────────────────────
                BlinkRateCard(
                    bpm = eyeHealthViewModel.bpm,
                    confidence = eyeHealthViewModel.confidence
                )

                Spacer(modifier = Modifier.height(16.dp))

                // ── TOTAL BLINKS + STATUS ROW (V2 Bento Cards) ───────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    StatCard(
                        title = "Total Blinks",
                        value = eyeHealthViewModel.totalBlinksFormatted,
                        icon = Icons.Filled.Visibility,
                        backgroundColor = WhiteCardBg,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Status",
                        value = eyeHealthViewModel.statusText,
                        icon = Icons.Outlined.TrackChanges,
                        backgroundColor = statusColor,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ── NEXT SESSION CARD (V2 Hollow Style) ──────────────────────────
                NextSessionCard(nextSession = eyeHealthViewModel.nextSessionTime)

                Spacer(modifier = Modifier.height(32.dp))

                // ── EYE EXERCISES HEADER ──────────────────────────────────────────────
                Text(
                    text = "Eye Exercises",
                    fontFamily = BricolageGrotesqueEB,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 22.sp,
                    color = Color.White
                )
                Spacer(modifier = Modifier.height(12.dp))

                // ── EXERCISE CARDS (V2 Hollow Style) ──────────────────────────────────
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        EyeExerciseItem("20-20-20 Rule", "Every 20 min, look 20 feet away for 20 seconds", "Ongoing", "https://youtu.be/rPfCtJ1PX9I"),
                        EyeExerciseItem("Palming", "Rub hands warm, cup over closed eyes for 30 seconds", "2 min", "https://youtube.com/shorts/NIxBt_Hhf7c"),
                        EyeExerciseItem("Eye Rolls", "Slowly roll eyes in circles, 5 each direction", "1 min", "https://youtube.com/shorts/3uRlBpoNWz4")
                    ).forEach { exercise ->
                        EyeExerciseCard(exercise = exercise)
                    }
                }

                // FAB clearance
                Spacer(modifier = Modifier.height(120.dp))
            }
        }
    }
}

// ── Blink rate hero card (V2 Adaptation) ──────────────────────────────────────
@Composable
private fun BlinkRateCard(bpm: Int, confidence: String) {
    val confidenceColor = when (confidence) {
        "High"   -> LimeAccent
        "Medium" -> LavenderAccent
        else     -> MaterialTheme.colorScheme.error
    }

    // Healthy blink rate hint
    val bpmHint = when {
        bpm == 0      -> "Measuring…"
        bpm < 12      -> "Below average — take a break"
        bpm in 12..20 -> "Healthy range"
        else          -> "Above average"
    }
    val bpmHintColor = when {
        bpm == 0      -> Color.White
        bpm < 12      -> MaterialTheme.colorScheme.error
        bpm in 12..20 -> LimeAccent
        else          -> LavenderAccent
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(2.dp, LavenderAccent.darken(), RoundedCornerShape(28.dp)),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = LavenderAccent),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Header row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.RemoveRedEye,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                Text(
                    text = "BLINK RATE",
                    fontFamily = DMSansBold,
                    fontSize = 11.sp,
                    color = DarkTextMuted,
                    letterSpacing = 1.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Big BPM value
            Text(
                text = "$bpm",
                fontFamily = JBMonoMedium,
                fontWeight = FontWeight.Medium,
                fontSize = 72.sp,
                color = DarkText // Dark text for bright background
            )
            Text(
                text = "blinks / min",
                fontFamily = DMSansBold,
                fontSize = 13.sp,
                color = DarkTextMuted
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Bottom pills row (Black pills for high contrast)
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // BPM status pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = bpmHint,
                        fontFamily = DMSansBold,
                        fontSize = 12.sp,
                        color = bpmHintColor // Colored text pops on black
                    )
                }

                // Confidence pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.Black)
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "$confidence confidence",
                        fontFamily = DMSansBold,
                        fontSize = 12.sp,
                        color = confidenceColor
                    )
                }
            }
        }
    }
}

// ── Next session card (V2 Hollow Style) ───────────────────────────────────────
@Composable
private fun NextSessionCard(nextSession: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, LavenderAccent.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(LavenderAccent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = LavenderAccent,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Next Session",
                    fontFamily = DMSansRegular,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.7f)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = nextSession,
                    fontFamily = DMSansBold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Color.White
                )
            }
        }
    }
}

// ── Exercise card (V2 Hollow Style) ───────────────────────────────────────────
@Composable
private fun EyeExerciseCard(exercise: EyeExerciseItem) {
    val context = LocalContext.current

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, LimeAccent.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                try {
                    val intent = android.content.Intent(
                        android.content.Intent.ACTION_VIEW,
                        android.net.Uri.parse(exercise.youtubeUrl)
                    )
                    intent.setPackage("com.google.android.youtube")
                    context.startActivity(intent)
                } catch (e: Exception) {
                    try {
                        context.startActivity(
                            android.content.Intent(
                                android.content.Intent.ACTION_VIEW,
                                android.net.Uri.parse(exercise.youtubeUrl)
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Play icon box
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(LimeAccent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = LimeAccent,
                    modifier = Modifier.size(26.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.title,
                    fontFamily = DMSansBold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = exercise.description,
                    fontFamily = DMSansRegular,
                    fontSize = 12.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Duration pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(LimeAccent.copy(alpha = 0.15f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = exercise.duration,
                    fontFamily = JBMonoRegular,
                    fontSize = 11.sp,
                    color = LimeAccent
                )
            }
        }
    }
}

private data class EyeExerciseItem(
    val title: String,
    val description: String,
    val duration: String,
    val youtubeUrl: String
)

@Preview(showBackground = true)
@Composable
private fun EyeHealthScreenPreview() {
    MindfulFlowTheme {
        Surface {
            EyeHealthScreen()
        }
    }
}
