package com.example.mindfulflow.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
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

// ── Font families ─────────────────────────────────────────────────────────────
private val BricolageGrotesqueEB = FontFamily(Font(R.font.bricolage_grotesque_extrabold, FontWeight.ExtraBold))
private val DMSansBold = FontFamily(Font(R.font.dm_sans_bold, FontWeight.Bold))
private val DMSansRegular = FontFamily(Font(R.font.dm_sans_regular, FontWeight.Normal))
private val JBMonoMedium = FontFamily(Font(R.font.jetbrains_mono_medium, FontWeight.Medium))
private val JBMonoRegular = FontFamily(Font(R.font.jetbrains_mono_regular, FontWeight.Normal))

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
        if (isAlerting) delay(500)
    }

    // Alert pulse animation — uses Lavender base with MaterialTheme.colorScheme.error pulse for V2
    val alertBgColor by animateColorAsState(
        targetValue = if (isAlerting) MaterialTheme.colorScheme.error else LavenderAccent,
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

    // Select Mascot Image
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

    // Fallback to the new Neo mascot if specific category images aren't present
    val mascotRes = context.resources.getIdentifier(
        "${categoryPrefix}_$stateSuffix",
        "drawable",
        context.packageName
    ).takeIf { it != 0 } ?: R.drawable.home_screen 

    if (isSnoozed) return

    // --- EXPANDED STATE (V2 Dashboard) ---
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
                    .width(280.dp)
                    .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(28.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.15f), RoundedCornerShape(28.dp))
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                // Header row with title and close button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Current Flow",
                        fontFamily = BricolageGrotesqueEB,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = Color.White
                    )
                    IconButton(
                        onClick = {
                            isExpanded = false
                            onExpandCollapse()
                        },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.1f))
                    ) {
                        Icon(Icons.Default.Close, "Close", tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }

                // Section 1: Screen Time (Lavender Accent)
                SectionCard(
                    headerText = "Screen Time",
                    headerColor = LavenderAccent,
                    headerIcon = Icons.Default.AccessTime
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text(
                                text = "${state.totalScreenTimeMinutes}m total",
                                fontFamily = JBMonoMedium,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${state.distractionTimeMinutes}m distraction",
                                fontFamily = DMSansRegular,
                                fontSize = 12.sp,
                                color = if (state.currentCategory == AppCategory.DISTRACTION) MaterialTheme.colorScheme.error else Color.White.copy(alpha = 0.6f)
                            )
                        }
                        val remainingMinutes = calculateRemainingMinutes(state.thresholdMinutes, state.distractionTimeMinutes)
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (state.distractionTimeMinutes >= state.thresholdMinutes) MaterialTheme.colorScheme.error.copy(alpha = 0.15f) else LavenderAccent.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = if (state.distractionTimeMinutes >= state.thresholdMinutes) "Over limit!" else "${remainingMinutes}m left",
                                fontFamily = JBMonoMedium,
                                fontSize = 11.sp,
                                color = if (state.distractionTimeMinutes >= state.thresholdMinutes) MaterialTheme.colorScheme.error else LavenderAccent
                            )
                        }
                    }
                }

                // Section 2: Eye Health (Light Blue Accent)
                val eyeStatusColor = when (state.ocularStatus) {
                    OcularHealthStatus.HEALTHY -> LimeAccent
                    OcularHealthStatus.TRACKING -> LightBlueAccent
                    OcularHealthStatus.STRAINED -> MaterialTheme.colorScheme.error
                    else -> Color.White.copy(alpha = 0.6f)
                }
                SectionCard(
                    headerText = "Eye Health",
                    headerColor = LightBlueAccent,
                    headerIcon = Icons.Default.Visibility
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${state.bpm} BPM",
                            fontFamily = JBMonoMedium,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = Color.White
                        )
                        Text(
                            text = state.ocularStatus.name,
                            fontFamily = DMSansBold,
                            fontSize = 12.sp,
                            color = eyeStatusColor
                        )
                    }
                }

                // Section 3: Posture (Lime Accent)
                val postureColor = when (state.postureStatus) {
                    PostureStatus.GOOD -> LimeAccent
                    PostureStatus.FAIR -> LightBlueAccent
                    PostureStatus.POOR -> MaterialTheme.colorScheme.error
                    else -> Color.White.copy(alpha = 0.6f)
                }
                SectionCard(
                    headerText = "Posture",
                    headerColor = LimeAccent,
                    headerIcon = Icons.Default.Accessibility
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = state.postureStatus.name,
                            fontFamily = DMSansBold,
                            fontSize = 14.sp,
                            color = postureColor
                        )
                    }

                    if (state.postureStatus == PostureStatus.POOR) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                onOpenExercises()
                                isExpanded = false
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(40.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error.copy(alpha = 0.15f),
                                contentColor = MaterialTheme.colorScheme.error
                            ),
                            elevation = ButtonDefaults.buttonElevation(0.dp)
                        ) {
                            Icon(Icons.Default.Favorite, contentDescription = null, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Try a posture exercise", fontFamily = DMSansBold, fontSize = 12.sp)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                // Action Buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onRescan,
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Rescan", fontFamily = DMSansBold, fontSize = 12.sp)
                    }

                    Button(
                        onClick = {
                            onSnooze()
                            isExpanded = false
                        },
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LavenderAccent,
                            contentColor = DarkText // High contrast text
                        ),
                        elevation = ButtonDefaults.buttonElevation(0.dp)
                    ) {
                        Icon(Icons.Default.Pause, contentDescription = null, modifier = Modifier.size(14.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Snooze", fontFamily = DMSansBold, fontSize = 12.sp)
                    }
                }
            }
        }
    } else {
        // --- COLLAPSED BUBBLE (V2 Style) ---
        Box(
            modifier = modifier
                .size(64.dp)
                .scale(pulseScale)
                .background(alertBgColor, CircleShape)
                .border(2.dp, Color.White.copy(alpha = 0.2f), CircleShape)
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
            // Mascot
            Image(
                painter = painterResource(id = mascotRes),
                contentDescription = "Mindful Coach",
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
                    .clip(CircleShape),
                contentScale = ContentScale.Crop
            )

            // Screen time counter badge (bottom-center)
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .offset(y = 6.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color.Black)
                    .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "${state.distractionTimeMinutes}m",
                    fontFamily = JBMonoMedium,
                    fontSize = 9.sp,
                    color = Color.White
                )
            }

            // Close button (top-right for easier reach)
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .offset(x = 4.dp, y = (-4).dp)
                    .background(DarkText, CircleShape)
                    .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                    .clickable { onClose() }
                    .align(Alignment.TopEnd),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Close",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

/**
 * V2 Hollow Style Section Card for the expanded bubble.
 */
@Composable
private fun SectionCard(
    headerText: String,
    headerColor: Color,
    headerIcon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, headerColor.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.03f), RoundedCornerShape(20.dp))
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(CircleShape)
                    .background(headerColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = headerIcon,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = headerColor
                )
            }
            Text(
                text = headerText,
                fontFamily = DMSansBold,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp,
                color = Color.White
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
