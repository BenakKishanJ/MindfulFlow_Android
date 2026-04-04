package com.example.mindfulflow.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindfulflow.AppCategory
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.OcularHealthStatus
import com.example.mindfulflow.PostureStatus
import com.example.mindfulflow.R
import com.example.mindfulflow.ui.components.PostureStatusIndicator
import com.example.mindfulflow.ui.theme.*
import kotlinx.coroutines.delay

@Composable
fun MindfulBubble(
    onClose: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onSnooze: () -> Unit = {},
    onOpenExercises: () -> Unit = {},
    isSnoozed: Boolean = false,
    isAlerting: Boolean = false,
    modifier: Modifier = Modifier
) {
    val state = InterventionManager.state.collectAsState().value
    var isExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Haptic is handled by OverlayService's alert listener.
    // This LaunchedEffect manages visual-only alert state timing.
    LaunchedEffect(isAlerting) {
        if (isAlerting) {
            // Brief pause then reset visual animation
            delay(500)
        }
    }

    // Dynamic Color based on App Category
    val color = when (state.currentCategory) {
        AppCategory.DISTRACTION -> DistractionRed.copy(alpha = 0.15f)
        AppCategory.PRODUCTIVITY -> Cerulean.copy(alpha = 0.15f)
        else -> WillowGreen.copy(alpha = 0.15f)
    }

    // Alert color animation (pulse when threshold exceeded)
    val alertColor by animateColorAsState(
        targetValue = if (isAlerting) DistractionRed.copy(alpha = 0.4f) else color,
        animationSpec = tween(300),
        label = "alertColor"
    )

    // Scale animation for pulse effect
    val pulseScale by animateFloatAsState(
        targetValue = if (isAlerting) 1.15f else 1f,
        animationSpec = tween(300),
        label = "pulseScale"
    )

    // Eye health indicator color
    val eyeHealthColor = when (state.ocularStatus) {
        OcularHealthStatus.HEALTHY -> WillowGreen
        OcularHealthStatus.TRACKING -> Cerulean
        OcularHealthStatus.STRAINED -> DistractionRed
        else -> Color.Gray
    }

    // Posture status indicator color
    val postureStatusColor = when (state.postureStatus) {
        PostureStatus.GOOD -> WillowGreen
        PostureStatus.FAIR -> PostureFairWarning
        PostureStatus.POOR -> DistractionRed
        PostureStatus.UNKNOWN -> Color.Gray
    }

    // Select Mascot Image based on Category and Ocular Status
    val mascotRes = when (state.currentCategory) {
        AppCategory.PRODUCTIVITY -> {
            if (state.ocularStatus == OcularHealthStatus.STRAINED) R.drawable.cat_prod_strained
            else R.drawable.cat_prod_healthy
        }
        AppCategory.DISTRACTION -> {
            if (state.ocularStatus == OcularHealthStatus.STRAINED) R.drawable.cat_dist_strained
            else R.drawable.cat_dist_healthy
        }
        else -> { // UTILITY
            if (state.ocularStatus == OcularHealthStatus.STRAINED) R.drawable.cat_util_strained
            else R.drawable.cat_util_healthy
        }
    }

    // Status Text
    val statusText = when (state.ocularStatus) {
        OcularHealthStatus.HEALTHY -> "Healthy"
        OcularHealthStatus.STRAINED -> "Strained"
        OcularHealthStatus.TRACKING -> "Tracking"
        else -> "Unknown"
    }

    if (isSnoozed) {
        // Don't render anything during snooze
        return
    }

    if (isExpanded) {
        // Expanded Intervention Hub
        Card(
            modifier = Modifier
                .width(260.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(8.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Text(
                    text = "Mindful Context",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Screen Time Counter
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Screen time:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "${state.distractionTimeMinutes}m",
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))

                // App Category
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Category:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = state.currentCategory.name,
                        fontWeight = FontWeight.Bold,
                        color = when (state.currentCategory) {
                            AppCategory.DISTRACTION -> DistractionRed
                            AppCategory.PRODUCTIVITY -> Cerulean
                            else -> WillowGreen
                        }
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))

                // Blink Rate
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Blink Rate:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Text(
                        text = "${state.bpm} BPM ($statusText)",
                        fontWeight = FontWeight.Bold,
                        color = eyeHealthColor
                    )
                }

                // Posture Status
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Posture:", color = MaterialTheme.colorScheme.onSurfaceVariant)
                    PostureStatusIndicator(status = state.postureStatus)
                }

                // Posture exercise suggestion (only when posture is POOR)
                if (state.postureStatus == PostureStatus.POOR) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = {
                            onOpenExercises()
                            isExpanded = false
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = PostureFairWarning)
                    ) {
                        Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Try a posture exercise")
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Snooze Button
                Button(
                    onClick = {
                        onSnooze()
                        isExpanded = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cerulean)
                ) {
                    Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Snooze 30 min")
                }

                Spacer(modifier = Modifier.height(8.dp))

                // 20-20-20 Break
                Button(
                    onClick = { /* Handle 20-20-20 */ },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WillowGreen)
                ) {
                    Text("Start 20-20-20 Break")
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Close Button
                IconButton(onClick = { isExpanded = false }) {
                    Icon(Icons.Default.Close, "Close Hub")
                }
            }
        }
    } else {
        // Collapsed Bubble — enhanced with screen time + eye health indicator
        Box(
            modifier = modifier
                .size(60.dp)
                .scale(pulseScale)
                .background(alertColor, CircleShape)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount.x, dragAmount.y)
                    }
                }
                .clickable { isExpanded = true },
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = mascotRes),
                contentDescription = "Mindful Cat",
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            // Screen time counter (small text overlay at bottom of bubble)
            Text(
                text = "${state.distractionTimeMinutes}m",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black.copy(alpha = 0.7f),
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Eye health status indicator (small dot at top-right)
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(eyeHealthColor, CircleShape)
                    .align(Alignment.TopEnd)
            )

            // Posture status indicator (small dot at bottom-right)
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .background(postureStatusColor, CircleShape)
                    .align(Alignment.BottomEnd)
            )

            // Close button (Small overlay on the bubble)
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                    .clickable { onClose() }
                    .align(Alignment.TopStart),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
