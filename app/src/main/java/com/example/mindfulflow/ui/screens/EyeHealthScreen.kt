package com.example.mindfulflow.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.filled.CheckCircle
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
import com.example.mindfulflow.ui.theme.Cerulean
import com.example.mindfulflow.ui.theme.DistractionRed
import com.example.mindfulflow.ui.theme.FrozenWater
import com.example.mindfulflow.ui.theme.MindfulFlowTheme
import com.example.mindfulflow.ui.theme.TeaGreen
import com.example.mindfulflow.ui.theme.WillowGreen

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
        OcularHealthStatus.HEALTHY  -> WillowGreen
        OcularHealthStatus.STRAINED -> DistractionRed
        OcularHealthStatus.TRACKING -> Cerulean
        OcularHealthStatus.UNKNOWN  -> FrozenWater
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(
            horizontal = 20.dp, vertical = 20.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        // ── PAGE TITLE ───────────────────────────────────────────────────────
        item {
            Text(
                text = "Eye Health",
                fontFamily = BricolageGrotesqueEB,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 30.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // ── ILLUSTRATION ─────────────────────────────────────────────────────
        item {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.eye_screen),
                    contentDescription = "Eye health illustration",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth(0.8f)
                        .height(200.dp)
                        .clip(RoundedCornerShape(28.dp))
                )
            }
        }

        // ── HERO BLINK RATE CARD ─────────────────────────────────────────────
        item {
            BlinkRateCard(
                bpm = eyeHealthViewModel.bpm,
                confidence = eyeHealthViewModel.confidence
            )
        }

        // ── TOTAL BLINKS + STATUS ROW ─────────────────────────────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EyeStatCard(
                    label = "Total Blinks",
                    value = eyeHealthViewModel.totalBlinksFormatted,
                    icon = Icons.Filled.RemoveRedEye,
                    iconTint = FrozenWater,
                    containerColor = FrozenWater.copy(alpha = 0.15f),
                    modifier = Modifier.weight(1f)
                )
                EyeStatCard(
                    label = "Status",
                    value = eyeHealthViewModel.statusText,
                    icon = Icons.Outlined.TrackChanges,
                    iconTint = statusColor,
                    valueColor = statusColor,
                    containerColor = statusColor.copy(alpha = 0.08f),
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // ── NEXT SESSION CARD ─────────────────────────────────────────────────
        item {
            NextSessionCard(nextSession = eyeHealthViewModel.nextSessionTime)
        }

        // ── EYE EXERCISES HEADER ──────────────────────────────────────────────
        item {
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Eye Exercises",
                fontFamily = BricolageGrotesqueEB,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        // ── EXERCISE CARDS ────────────────────────────────────────────────────
        items(
            listOf(
                EyeExerciseItem(
                    "20-20-20 Rule",
                    "Every 20 min, look 20 feet away for 20 seconds",
                    "Ongoing",
                    "https://youtu.be/rPfCtJ1PX9I"
                ),
                EyeExerciseItem(
                    "Palming",
                    "Rub hands warm, cup over closed eyes for 30 seconds",
                    "2 min",
                    "https://youtube.com/shorts/NIxBt_Hhf7c"
                ),
                EyeExerciseItem(
                    "Eye Rolls",
                    "Slowly roll eyes in circles, 5 each direction",
                    "1 min",
                    "https://youtube.com/shorts/3uRlBpoNWz4"
                )
            )
        ) { exercise ->
            EyeExerciseCard(exercise = exercise)
        }

        // FAB clearance
        item { Spacer(modifier = Modifier.height(96.dp)) }
    }
}

// ── Blink rate hero card ───────────────────────────────────────────────────────
@Composable
private fun BlinkRateCard(bpm: Int, confidence: String) {
    val confidenceColor = when (confidence) {
        "High"   -> WillowGreen
        "Medium" -> Cerulean
        else     -> DistractionRed
    }

    // Healthy blink rate hint
    val bpmHint = when {
        bpm == 0      -> "Measuring…"
        bpm < 12      -> "Below average — take a break"
        bpm in 12..20 -> "Healthy range"
        else          -> "Above average"
    }
    val bpmHintColor = when {
        bpm == 0      -> MaterialTheme.colorScheme.onSurfaceVariant
        bpm < 12      -> DistractionRed
        bpm in 12..20 -> WillowGreen
        else          -> Cerulean
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = Cerulean),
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
                Icon(
                    imageVector = Icons.Filled.RemoveRedEye,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Blink Rate",
                    fontFamily = DMSansRegular,
                    fontSize = 13.sp,
                    color = Color.White.copy(alpha = 0.85f),
                    letterSpacing = 0.4.sp
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Big BPM value
            Text(
                text = "$bpm",
                fontFamily = JBMonoMedium,
                fontWeight = FontWeight.Medium,
                fontSize = 72.sp,
                color = Color.White
            )
            Text(
                text = "blinks / min",
                fontFamily = DMSansRegular,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.7f)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Bottom pills row
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // BPM status pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(bpmHintColor.copy(alpha = 0.18f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = bpmHint,
                        fontFamily = DMSansBold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }

                // Confidence pill
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(20.dp))
                        .background(confidenceColor.copy(alpha = 0.18f))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "$confidence confidence",
                        fontFamily = DMSansBold,
                        fontSize = 12.sp,
                        color = Color.White
                    )
                }
            }
        }
    }
}

// ── Stat card ─────────────────────────────────────────────────────────────────
@Composable
private fun EyeStatCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    modifier: Modifier = Modifier,
    valueColor: Color = MaterialTheme.colorScheme.onBackground,
    containerColor: Color = MaterialTheme.colorScheme.surface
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

// ── Next session card ─────────────────────────────────────────────────────────
@Composable
private fun NextSessionCard(nextSession: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = FrozenWater.copy(alpha = 0.4f)),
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
                    .background(Cerulean.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Schedule,
                    contentDescription = null,
                    tint = Cerulean,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Next Session",
                    fontFamily = DMSansRegular,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = nextSession,
                    fontFamily = DMSansBold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = Cerulean
                )
            }
        }
    }
}

// ── Exercise card ─────────────────────────────────────────────────────────────
@Composable
private fun EyeExerciseCard(exercise: EyeExerciseItem) {
    val context = LocalContext.current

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
                    .background(WillowGreen.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = null,
                    tint = WillowGreen,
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
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = exercise.description,
                    fontFamily = DMSansRegular,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            // Duration pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(WillowGreen.copy(alpha = 0.1f))
                    .padding(horizontal = 8.dp, vertical = 4.dp)
            ) {
                Text(
                    text = exercise.duration,
                    fontFamily = JBMonoRegular,
                    fontSize = 11.sp,
                    color = WillowGreen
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