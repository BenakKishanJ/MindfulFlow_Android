package com.example.mindfulflow.ui.screens

import android.content.Intent
import android.widget.Toast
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindfulflow.R
import com.example.mindfulflow.services.ContextEngineService
import com.example.mindfulflow.ui.components.EmptyStateCard
import com.example.mindfulflow.ui.theme.BricolageGrotesque
import com.example.mindfulflow.ui.theme.Cerulean
import com.example.mindfulflow.ui.theme.DistractionRed
import com.example.mindfulflow.ui.theme.JetBrainsMono
import com.example.mindfulflow.ui.theme.MindfulFlowTheme
import com.example.mindfulflow.ui.theme.WillowGreen

@Composable
fun ScreenTimeScreen(
    profileViewModel: ProfileViewModel = viewModel()
) {
    val context = LocalContext.current
    var settingsExpanded by remember { mutableStateOf(false) }
    val isTrackingEnabled by profileViewModel.isTrackingEnabled.collectAsState(initial = true)
    val hasData = isTrackingEnabled

    if (!hasData) {
        EmptyStateCard(
            illustration = R.drawable.illust_empty_screentime,
            title = "No screen time data yet",
            description = "Start tracking to see your daily usage patterns and build healthier phone habits.",
            ctaText = "Enable Tracking",
            onCtaClick = {
                profileViewModel.toggleTracking(context, true)
                context.startService(Intent(context, ContextEngineService::class.java))
            }
        )
        return
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header with placeholder illustration
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Screen Time",
                    fontFamily = BricolageGrotesque,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 28.sp,
                    color = MaterialTheme.colorScheme.onBackground
                )
                // Placeholder illustration box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Filled.Spa,
                            contentDescription = null,
                            modifier = Modifier.size(48.dp),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Illustration placeholder",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }
            }
        }

        // Today's total screen time
        item {
            ScreenTimeTotalCard(totalMinutes = 263) // 4h 23m placeholder
        }

        // Distraction + Productivity breakdown
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ScreenTimeStatCard(
                    label = "Distraction",
                    value = "38%",
                    icon = Icons.Filled.Games,
                    iconTint = DistractionRed,
                    modifier = Modifier.weight(1f)
                )
                ScreenTimeStatCard(
                    label = "Productive",
                    value = "45%",
                    icon = Icons.Filled.Work,
                    iconTint = Cerulean,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // 7-day bar chart
        item {
            ScreenTimeBarChartCard()
        }

        // Top distraction app
        item {
            TopDistractionAppCard(appName = "Instagram", time = "1h 12m")
        }

        // Recommended exercises
        item {
            Text(
                text = "Recommended Exercises",
                fontFamily = BricolageGrotesque,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        items(listOf(
            ExerciseItem("Digital Detox", "Take a 15-min break from all screens", "15 min"),
            ExerciseItem("Mindful Scrolling", "Set intention before opening social apps", "5 min"),
            ExerciseItem("App Audit", "Review and categorize your most-used apps", "10 min")
        )) { exercise ->
            ExerciseCard(exercise = exercise)
        }

        // Expandable settings section
        item {
            ExpandableSettingsSection(
                expanded = settingsExpanded,
                onToggle = { settingsExpanded = !settingsExpanded },
                isTrackingEnabled = isTrackingEnabled,
                onTrackingChange = { enabled -> profileViewModel.toggleTracking(context, enabled) }
            )
        }
    }
}

@Composable
private fun ScreenTimeTotalCard(totalMinutes: Int) {
    val hours = totalMinutes / 60
    val mins = totalMinutes % 60

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Today's Screen Time",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "${hours}h ${mins}m",
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 48.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.ArrowUpward,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = DistractionRed
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "+12% vs 7-day avg",
                    fontSize = 14.sp,
                    color = DistractionRed,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

@Composable
private fun ScreenTimeStatCard(
    label: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = iconTint
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 24.sp,
                color = MaterialTheme.colorScheme.onSurface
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
private fun ScreenTimeBarChartCard() {
    val days = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    val hours = listOf(3.5f, 4.2f, 2.8f, 5.1f, 4.0f, 3.2f, 4.4f)
    val maxHours = hours.maxOrNull() ?: 1f

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "7-Day Trend",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth().height(120.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                days.forEachIndexed { index, day ->
                    val barHeight = (hours[index] / maxHours) * 100.dp.value
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .height(barHeight.dp)
                                .clip(RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                                .background(
                                    if (index == 6) Cerulean else Cerulean.copy(alpha = 0.4f)
                                )
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = day,
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TopDistractionAppCard(appName: String, time: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = DistractionRed.copy(alpha = 0.1f)
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Games,
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                    tint = DistractionRed
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = "Top Distraction",
                        fontSize = 12.sp,
                        color = DistractionRed.copy(alpha = 0.7f)
                    )
                    Text(
                        text = appName,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = DistractionRed
                    )
                }
            }
            Text(
                text = time,
                fontFamily = JetBrainsMono,
                fontWeight = FontWeight.Medium,
                fontSize = 16.sp,
                color = DistractionRed
            )
        }
    }
}

@Composable
private fun ExerciseCard(exercise: ExerciseItem) {
    val context = LocalContext.current
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                Toast.makeText(context, "Starting: ${exercise.title}", Toast.LENGTH_SHORT).show()
            },
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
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
            Spacer(modifier = Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = exercise.duration,
                    fontFamily = JetBrainsMono,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Icon(
                    imageVector = Icons.Filled.PlayArrow,
                    contentDescription = "Start exercise",
                    modifier = Modifier.size(24.dp),
                    tint = WillowGreen
                )
            }
        }
    }
}

@Composable
private fun ExpandableSettingsSection(
    expanded: Boolean,
    onToggle: () -> Unit,
    isTrackingEnabled: Boolean,
    onTrackingChange: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggle)
                    .padding(vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Settings",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (expanded) {
                Divider(color = MaterialTheme.colorScheme.outlineVariant)
                Spacer(modifier = Modifier.height(12.dp))

                // Daily limit setting
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Daily Limit",
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "4 hours",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { /* TODO */ }) {
                        Text("Change", color = Cerulean)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Quiet hours setting
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Quiet Hours",
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "10 PM - 7 AM",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    TextButton(onClick = { /* TODO */ }) {
                        Text("Change", color = Cerulean)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Tracking toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Screen Time Tracking",
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Monitor your app usage",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isTrackingEnabled,
                        onCheckedChange = onTrackingChange,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = WillowGreen,
                            checkedTrackColor = WillowGreen.copy(alpha = 0.5f)
                        )
                    )
                }
            }
        }
    }
}

private data class ExerciseItem(
    val title: String,
    val description: String,
    val duration: String
)

@Preview(showBackground = true)
@Composable
private fun ScreenTimeScreenPreview() {
    MindfulFlowTheme {
        Surface {
            ScreenTimeScreen()
        }
    }
}
