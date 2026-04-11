package com.example.mindfulflow.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BrightnessLow
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.RemoveRedEye
import androidx.compose.material.icons.filled.Visibility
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindfulflow.R
import com.example.mindfulflow.OcularHealthStatus
import com.example.mindfulflow.services.ContextEngineService
import com.example.mindfulflow.ui.components.BentoCard
import com.example.mindfulflow.ui.components.EmptyStateCard
import com.example.mindfulflow.ui.theme.BricolageGrotesque
import com.example.mindfulflow.ui.theme.Cerulean
import com.example.mindfulflow.ui.theme.DistractionRed
import com.example.mindfulflow.ui.theme.FrozenWater
import com.example.mindfulflow.ui.theme.JetBrainsMono
import com.example.mindfulflow.ui.theme.MindfulFlowTheme
import com.example.mindfulflow.ui.theme.WillowGreen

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
        OcularHealthStatus.HEALTHY -> WillowGreen
        OcularHealthStatus.STRAINED -> DistractionRed
        OcularHealthStatus.TRACKING -> Cerulean
        OcularHealthStatus.UNKNOWN -> FrozenWater
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(
                    text = "Eye Health",
                    fontFamily = BricolageGrotesque,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                
                // Illustration image
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.eye_screen),
                        contentDescription = "Eye health illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(28.dp))
                    )
                }
            }
        }

        item {
            BlinkRateCard(
                bpm = eyeHealthViewModel.bpm,
                confidence = eyeHealthViewModel.confidence
            )
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                EyeStatCard(
                    label = "Total Blinks",
                    value = eyeHealthViewModel.totalBlinksFormatted,
                    modifier = Modifier.weight(1f)
                )
                EyeStatCard(
                    label = "Status",
                    value = eyeHealthViewModel.statusText,
                    valueColor = statusColor,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        item {
            NextSessionCard(nextSession = eyeHealthViewModel.nextSessionTime)
        }

        item {
            Text(
                text = "Eye Exercises",
                fontFamily = BricolageGrotesque,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(listOf(
            EyeExerciseItem("20-20-20 Rule", "Every 20 min, look 20 feet away for 20 seconds", "Ongoing", "https://youtu.be/rPfCtJ1PX9I"),
            EyeExerciseItem("Palming", "Rub hands warm, cup over closed eyes for 30 seconds", "2 min", "https://youtube.com/shorts/NIxBt_Hhf7c"),
            EyeExerciseItem("Eye Rolls", "Slowly roll eyes in circles, 5 each direction", "1 min", "https://youtube.com/shorts/3uRlBpoNWz4")
        )) { exercise ->
            EyeExerciseCard(exercise = exercise)
        }
    }
}

@Composable
private fun BlinkRateCard(bpm: Int, confidence: String) {
    val confidenceColor = when (confidence) {
        "High" -> WillowGreen
        "Medium" -> Cerulean
        else -> DistractionRed
    }

    BentoCard(isActive = true) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.RemoveRedEye,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = FrozenWater
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Blink Rate",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = FrozenWater
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "$bpm",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 56.sp,
                color = FrozenWater
            )
            Text(
                text = "BPM",
                fontSize = 14.sp,
                color = FrozenWater.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(confidenceColor.copy(alpha = 0.2f))
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "$confidence confidence",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = confidenceColor
                )
            }
        }
    }
}

@Composable
private fun EyeStatCard(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    valueColor: androidx.compose.ui.graphics.Color = FrozenWater
) {
    BentoCard(modifier = modifier) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                color = valueColor
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun NextSessionCard(nextSession: String) {
    BentoCard(isActive = false) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Visibility,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = Cerulean
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Next Session",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = nextSession,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium,
                    color = Cerulean
                )
            }
        }
    }
}

@Composable
private fun EyeExerciseCard(exercise: EyeExerciseItem) {
    val context = LocalContext.current
    BentoCard(isActive = false) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null
                ) {
                    try {
                        val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(exercise.youtubeUrl))
                        intent.setPackage("com.google.android.youtube")
                        context.startActivity(intent)
                    } catch (e: Exception) {
                        try {
                            val browserIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(exercise.youtubeUrl))
                            context.startActivity(browserIntent)
                        } catch (e2: Exception) {
                            Toast.makeText(context, "Cannot open video", Toast.LENGTH_SHORT).show()
                        }
                    }
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.FitnessCenter,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = WillowGreen
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = exercise.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = exercise.description,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = exercise.duration,
                    fontFamily = JetBrainsMono,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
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