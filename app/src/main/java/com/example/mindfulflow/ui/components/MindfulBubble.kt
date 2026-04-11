package com.example.mindfulflow.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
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
import androidx.compose.ui.draw.alpha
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
import com.example.mindfulflow.AlertType
import com.example.mindfulflow.AppCategory
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.OcularHealthStatus
import com.example.mindfulflow.PostureStatus
import com.example.mindfulflow.R
import com.example.mindfulflow.ui.theme.*
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun MindfulBubble(
    onClose: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    onSnooze: () -> Unit = {},
    onOpenExercises: () -> Unit = {},
    onExpandCollapse: () -> Unit = {},
    onRescan: () -> Unit = {},
    isSnoozed: Boolean = false,
    isAlerting: Boolean = false,
    modifier: Modifier = Modifier
) {
    val state = InterventionManager.state.collectAsState().value
    var isExpanded by remember { mutableStateOf(false) }
    val context = LocalContext.current

    // Visual alert state timing
    LaunchedEffect(isAlerting) {
        if (isAlerting) {
            delay(500)
        }
    }

    // Alert pulse animation — uses Cerulean base with DistractionRed pulse
    val alertBgColor by animateColorAsState(
        targetValue = if (isAlerting) DistractionRed else Cerulean,
        animationSpec = tween(300),
        label = "alertBgColor"
    )

    // Scale animation for pulse effect
    val pulseScale by animateFloatAsState(
        targetValue = if (isAlerting) 1.15f else 1f,
        animationSpec = tween(300),
        label = "pulseScale"
    )

    // Expand/collapse animation
    val expandScale by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0.8f,
        animationSpec = tween(300),
        label = "expandScale"
    )
    val expandAlpha by animateFloatAsState(
        targetValue = if (isExpanded) 1f else 0f,
        animationSpec = tween(300),
        label = "expandAlpha"
    )

    // Select Greek Philosopher Mascot Image (12 images: 3 categories × 4 states)
    val categoryPrefix = when (state.currentCategory) {
        AppCategory.PRODUCTIVITY -> "productive"
        AppCategory.DISTRACTION -> "distraction"
        else -> "utility"
    }

    val isEyeStrained = state.ocularStatus == OcularHealthStatus.STRAINED
    val isPosturePoor = state.postureStatus == PostureStatus.POOR

    val stateSuffix = when {
        isEyeStrained && isPosturePoor -> "doublestrained"
        isEyeStrained -> "eye"
        isPosturePoor -> "posture"
        else -> "healthy"
    }

    val mascotRes = context.resources.getIdentifier(
        "${categoryPrefix}_$stateSuffix",
        "drawable",
        context.packageName
    ).takeIf { it != 0 } ?: R.drawable.utility_healthy

    // Status text for display
    val statusText = when (state.ocularStatus) {
        OcularHealthStatus.HEALTHY -> "Healthy"
        OcularHealthStatus.STRAINED -> "Strained"
        OcularHealthStatus.TRACKING -> "Tracking"
        else -> "Unknown"
    }

    val statusColor = when (state.ocularStatus) {
        OcularHealthStatus.HEALTHY -> WillowGreen
        OcularHealthStatus.TRACKING -> Cerulean
        OcularHealthStatus.STRAINED -> DistractionRed
        else -> Color.Gray
    }

    if (isSnoozed) {
        return
    }

    // --- EXPANDED STATE ---
    if (isExpanded) {
        Box(
            modifier = Modifier
                .padding(16.dp)
                .scale(expandScale)
                .alpha(expandAlpha),
            contentAlignment = Alignment.TopStart
        ) {
            Column(
                modifier = Modifier
                    .width(260.dp)
                    .background(Canvas, RoundedCornerShape(24.dp))
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Section 1: Screen Time (TeaGreen header)
                SectionCard(
                    headerText = "Screen Time",
                    headerColor = TeaGreen,
                    headerIcon = Icons.Default.AccessTime,
                    contentColor = Black
                ) {
                    // Primary: Total screen time
                    Text(
                        text = "${state.totalScreenTimeMinutes}m total",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Black
                    )
                    // Secondary: Distraction time
                    Text(
                        text = "${state.distractionTimeMinutes}m distraction",
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = if (state.currentCategory == AppCategory.DISTRACTION) DistractionRed else Color.Gray
                    )
                    // Threshold proximity
                    val remainingMinutes = calculateRemainingMinutes(state.thresholdMinutes, state.distractionTimeMinutes)
                    Text(
                        text = if (state.distractionTimeMinutes >= state.thresholdMinutes) "Over limit!" else "$remainingMinutes min left",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp,
                        color = if (state.distractionTimeMinutes >= state.thresholdMinutes) DistractionRed else WillowGreen
                    )
                    // Last update timestamp
                    Text(
                        text = "Updated: ${formatTime(System.currentTimeMillis())}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                // Section 2: Eye Health (FrozenWater header)
                SectionCard(
                    headerText = "Eye Health",
                    headerColor = FrozenWater,
                    headerIcon = Icons.Default.Visibility,
                    contentColor = Black
                ) {
                    // Primary: BPM value
                    Text(
                        text = "${state.bpm} BPM",
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Black
                    )
                    // Secondary: Status
                    Text(
                        text = statusText,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        color = statusColor
                    )
                    // Last scan timestamp
                    Text(
                        text = "Last: ${formatTime(state.lastEyeScan)}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    // Next scan timestamp
                    Text(
                        text = "Next: ${formatTime(state.nextScheduledScan)}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                }

                // Section 3: Posture (WillowGreen header)
                SectionCard(
                    headerText = "Posture",
                    headerColor = WillowGreen,
                    headerIcon = Icons.Default.Accessibility,
                    contentColor = Black
                ) {
                    PostureStatusIndicator(status = state.postureStatus)

                    // Last scan timestamp
                    Text(
                        text = "Last: ${formatTime(state.lastPostureScan)}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )
                    // Next scan timestamp
                    Text(
                        text = "Next: ${formatTime(state.nextScheduledScan)}",
                        fontSize = 11.sp,
                        color = Color.Gray
                    )

                    if (state.postureStatus == PostureStatus.POOR) {
                        Spacer(modifier = Modifier.height(8.dp))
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
                            Text("Try a posture exercise", fontSize = 13.sp, color = Black)
                        }
                    }
                }

                // Rescan button
                OutlinedButton(
                    onClick = onRescan,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Cerulean)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Rescan Now", fontWeight = FontWeight.SemiBold)
                }

                // Next auto-scan indicator
                Text(
                    text = "Next auto-scan: ${formatTime(state.nextScheduledScan)}",
                    fontSize = 11.sp,
                    color = Color.Gray,
                    modifier = Modifier.fillMaxWidth()
                )

                // Action Buttons
                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = {
                        onSnooze()
                        isExpanded = false
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Cerulean)
                ) {
                    Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Snooze 30 min", fontWeight = FontWeight.SemiBold, color = FrozenWater)
                }

                Button(
                    onClick = { /* 20-20-20 break */ },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = WillowGreen)
                ) {
                    Text("Start 20-20-20 Break", fontWeight = FontWeight.SemiBold, color = Black)
                }

                Spacer(modifier = Modifier.height(8.dp))

                // DEBUG: Manual Matrix trigger button
                OutlinedButton(
                    onClick = { 
                        // Manually trigger Matrix overlay for debugging
                        InterventionManager.triggerAlert(AlertType.MATRIX_INTERVENTION)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("⚠️ Trigger Matrix (Debug)", fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = {
                        isExpanded = false
                        onExpandCollapse()
                    }) {
                        Icon(Icons.Default.Close, "Close", tint = Black.copy(alpha = 0.4f))
                    }
                }
            }
        }
    } else {
        // --- COLLAPSED BUBBLE ---
        Box(
            modifier = modifier
                .size(60.dp)
                .scale(pulseScale)
                .background(alertBgColor, CircleShape)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount.x, dragAmount.y)
                    }
                }
                .clickable {
                    isExpanded = true
                    onExpandCollapse()
                },
            contentAlignment = Alignment.Center
        ) {
            // Greek Philosopher Mascot
            Image(
                painter = painterResource(id = mascotRes),
                contentDescription = "Mindful Philosopher",
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            // Screen time counter (bottom-center)
            Text(
                text = "${state.distractionTimeMinutes}m",
                fontSize = 8.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White.copy(alpha = 0.85f),
                modifier = Modifier.align(Alignment.BottomCenter)
            )

            // Close button (top-left)
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .background(Color.Black.copy(alpha = 0.4f), CircleShape)
                    .clickable { onClose() }
                    .align(Alignment.TopStart),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * A section card for the expanded bubble with a colored header bar.
 */
@Composable
private fun SectionCard(
    headerText: String,
    headerColor: Color,
    headerIcon: androidx.compose.ui.graphics.vector.ImageVector,
    contentColor: Color = Black,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(headerColor.copy(alpha = 0.3f), RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = headerIcon,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Black
            )
            Text(
                text = headerText,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Black
            )
        }
        Column(content = content)
    }
}

/**
 * Formats a timestamp as "HH:MM AM/PM"
 */
private fun formatTime(timestamp: Long): String {
    if (timestamp == 0L) return "--:-- --"
    val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

/**
 * Calculates remaining minutes until threshold is exceeded.
 */
private fun calculateRemainingMinutes(thresholdMinutes: Int, distractionMinutes: Int): Int {
    val remaining = thresholdMinutes - distractionMinutes
    return if (remaining < 0) 0 else remaining
}
