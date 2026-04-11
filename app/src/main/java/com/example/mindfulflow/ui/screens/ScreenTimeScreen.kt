package com.example.mindfulflow.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindfulflow.R
import com.example.mindfulflow.services.ContextEngineService
import com.example.mindfulflow.ui.components.EmptyStateCard
import com.example.mindfulflow.repository.ThresholdMinutes
import com.example.mindfulflow.ui.theme.BricolageGrotesque
import com.example.mindfulflow.ui.theme.Cerulean
import com.example.mindfulflow.ui.theme.DistractionRed
import com.example.mindfulflow.ui.theme.JetBrainsMono
import com.example.mindfulflow.ui.theme.MindfulFlowTheme
import com.example.mindfulflow.ui.theme.TeaGreen
import com.example.mindfulflow.ui.theme.FrozenWater
import com.example.mindfulflow.ui.theme.WillowGreen

// ── Font families ──────────────────────────────────────────────────────────────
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

// ── Time span selector ─────────────────────────────────────────────────────────
@Composable
private fun TimeSpanSelector(
    selected: TimeSpan,
    onSelect: (TimeSpan) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f))
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        TimeSpan.entries.forEach { span ->
            val isSelected = span == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        if (isSelected) MaterialTheme.colorScheme.surface
                        else Color.Transparent
                    )
                    .clickable { onSelect(span) }
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = span.name.lowercase().replaceFirstChar { it.uppercase() },
                    fontFamily = if (isSelected) DMSansBold else DMSansRegular,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 13.sp,
                    color = if (isSelected) Cerulean
                    else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ── Threshold picker dialog ───────────────────────────────────────────────────
@Composable
private fun ThresholdPickerDialog(
    currentThreshold: ThresholdMinutes,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit
) {
    var selectedPreset by remember { mutableStateOf("custom") }
    var distractionMins by remember { mutableStateOf(currentThreshold.distractionMinutes) }
    var totalMins by remember { mutableStateOf(currentThreshold.totalMinutes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Set Daily Limit",
                fontFamily = BricolageGrotesqueEB,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Choose a preset or adjust custom limits.",
                    fontFamily = DMSansRegular,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Preset chips
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "Strict" to Pair(15, 120),
                        "Moderate" to Pair(30, 180),
                        "Relaxed" to Pair(60, 300)
                    ).forEach { (name, mins) ->
                        val isActive = selectedPreset == name.lowercase() &&
                                distractionMins == mins.first && totalMins == mins.second
                        FilterChip(
                            selected = isActive,
                            onClick = {
                                selectedPreset = name.lowercase()
                                distractionMins = mins.first
                                totalMins = mins.second
                            },
                            label = {
                                Text(
                                    text = name,
                                    fontFamily = DMSansBold,
                                    fontSize = 12.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Cerulean.copy(alpha = 0.15f),
                                selectedLabelColor = Cerulean
                            )
                        )
                    }
                }

                // Distraction slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Distraction limit",
                            fontFamily = DMSansBold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$distractionMins min",
                            fontFamily = JBMonoMedium,
                            fontSize = 13.sp,
                            color = Cerulean
                        )
                    }
                    Slider(
                        value = distractionMins.toFloat(),
                        onValueChange = { distractionMins = it.toInt(); selectedPreset = "custom" },
                        valueRange = 5f..120f,
                        steps = 22
                    )
                }

                // Total slider
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Total screen time",
                            fontFamily = DMSansBold,
                            fontSize = 13.sp,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "$totalMins min",
                            fontFamily = JBMonoMedium,
                            fontSize = 13.sp,
                            color = Cerulean
                        )
                    }
                    Slider(
                        value = totalMins.toFloat(),
                        onValueChange = { totalMins = it.toInt(); selectedPreset = "custom" },
                        valueRange = 30f..480f,
                        steps = 44
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(distractionMins, totalMins) }) {
                Text(
                    text = "Save",
                    fontFamily = DMSansBold,
                    color = Cerulean
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = "Cancel",
                    fontFamily = DMSansRegular,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    )
}

// ── Category edit dialog ───────────────────────────────────────────────────────
@Composable
private fun CategoryEditDialog(
    appName: String,
    currentCategory: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var selectedCategory by remember { mutableStateOf(currentCategory) }

    AlertDialog(
        onDismissRequest = onDismiss,
        shape = RoundedCornerShape(28.dp),
        title = {
            Text(
                text = "Edit Category",
                fontFamily = BricolageGrotesqueEB,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Assign a category for $appName",
                    fontFamily = DMSansRegular,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                listOf("Distraction", "Productivity", "Utility").forEach { cat ->
                    val catColor = when (cat) {
                        "Distraction" -> DistractionRed
                        "Productivity" -> Cerulean
                        else -> WillowGreen
                    }
                    FilterChip(
                        selected = selectedCategory == cat,
                        onClick = { selectedCategory = cat },
                        label = {
                            Text(
                                text = cat,
                                fontFamily = DMSansBold,
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = if (selectedCategory == cat) {
                            { Icon(Icons.Filled.Check, contentDescription = null, Modifier.size(16.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = catColor.copy(alpha = 0.15f),
                            selectedLabelColor = catColor,
                            selectedLeadingIconColor = catColor
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(selectedCategory) }) {
                Text("Save", fontFamily = DMSansBold, color = Cerulean)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", fontFamily = DMSansRegular, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    )
}

// ── Main screen ────────────────────────────────────────────────────────────────
@Composable
fun ScreenTimeScreen(
    screenTimeViewModel: ScreenTimeViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel()
) {
    val context = LocalContext.current
    var settingsExpanded by remember { mutableStateOf(false) }
    val isTrackingEnabled by profileViewModel.isTrackingEnabled.collectAsState(initial = true)
    val hasData = isTrackingEnabled

    val usageData by screenTimeViewModel.usageData.collectAsState()
    val selectedTimeSpan by screenTimeViewModel.selectedTimeSpan.collectAsState()
    val isLoading by screenTimeViewModel.isLoading.collectAsState()

    val thresholdMinutes by profileViewModel.thresholdMinutes.collectAsState()
    val quietHours by profileViewModel.quietHours.collectAsState()
    var showThresholdDialog by remember { mutableStateOf(false) }

    var showCategoryDialog by remember { mutableStateOf(false) }
    var selectedAppForEdit by remember { mutableStateOf<AppUsageData?>(null) }
    var selectedAppCategory by remember { mutableStateOf("Distraction") }

    var selectedCategory by remember { mutableStateOf<String?>(null) }

    // Loading / empty guards
    when {
        isLoading -> {
            EmptyStateCard(
                illustration = R.drawable.illust_empty_screentime,
                title = "Loading data...",
                description = "Fetching your screen time information.",
                ctaText = "",
                onCtaClick = { }
            )
            return
        }
        !hasData -> {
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
        usageData.isEmpty() -> {
            EmptyStateCard(
                illustration = R.drawable.illust_empty_screentime,
                title = "No usage data",
                description = "No apps used in this time period. Great job!",
                ctaText = "",
                onCtaClick = { }
            )
            return
        }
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
                    text = "Screen Time",
                    fontFamily = BricolageGrotesqueEB,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 30.sp,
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
                        painter = painterResource(id = R.drawable.screentime_screen),
                        contentDescription = "Screen time illustration",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                            .clip(RoundedCornerShape(28.dp))
                    )
                }
            }
        }

        // ── TIME SPAN SELECTOR ───────────────────────────────────────────────
        item {
            TimeSpanSelector(
                selected = selectedTimeSpan,
                onSelect = { screenTimeViewModel.setTimeSpan(it) }
            )
        }

        // ── HERO TOTAL TIME CARD ─────────────────────────────────────────────
        item {
            val totalMinutes = usageData.sumOf { it.timeInForegroundMs } / 60_000
            val hours = totalMinutes / 60
            val mins = totalMinutes % 60
            val totalTimeStr = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"

            val limitMinutes = thresholdMinutes.totalMinutes.toLong()
            val progress = if (limitMinutes > 0) (totalMinutes.toFloat() / limitMinutes).coerceIn(0f, 1f) else 0f
            val progressColor = when {
                progress >= 1f -> DistractionRed
                progress >= 0.75f -> DistractionRed.copy(alpha = 0.6f)
                else -> Cerulean
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = FrozenWater),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Text(
                                text = when (selectedTimeSpan) {
                                    TimeSpan.TODAY -> "Today's total"
                                    TimeSpan.WEEK -> "This week"
                                    TimeSpan.MONTH -> "This month"
                                },
                                fontFamily = DMSansRegular,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                letterSpacing = 0.4.sp
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = totalTimeStr,
                                fontFamily = JBMonoMedium,
                                fontWeight = FontWeight.Medium,
                                fontSize = 40.sp,
                                color = Cerulean
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Cerulean.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = null,
                                tint = Cerulean,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Progress bar vs daily limit
                    val limitHours = thresholdMinutes.totalMinutes / 60
                    val limitMins = thresholdMinutes.totalMinutes % 60
                    val limitStr = if (limitHours > 0) "${limitHours}h ${limitMins}m" else "${limitMins}m"

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Daily limit",
                            fontFamily = DMSansRegular,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = limitStr,
                            fontFamily = JBMonoRegular,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(8.dp)),
                        color = progressColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant,
                        strokeCap = StrokeCap.Round
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "${(progress * 100).toInt()}% of limit used",
                        fontFamily = DMSansRegular,
                        fontSize = 11.sp,
                        color = progressColor
                    )
                }
            }
        }

        // ── DISTRACTION + PRODUCTIVITY BENTO ────────────────────────────────
        item {
            val totalMs = usageData.sumOf { it.timeInForegroundMs }
            val distractionMs = usageData
                .filter { it.category in listOf("Social", "Games", "Entertainment") }
                .sumOf { it.timeInForegroundMs }
            val productivityMs = usageData
                .filter { it.category == "Productivity" }
                .sumOf { it.timeInForegroundMs }

            val distractionPercent = if (totalMs > 0) (distractionMs * 100 / totalMs).toInt() else 0
            val productivityPercent = if (totalMs > 0) (productivityMs * 100 / totalMs).toInt() else 0

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Distraction
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(110.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = DistractionRed.copy(alpha = 0.08f)),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Games,
                            contentDescription = null,
                            tint = DistractionRed,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "$distractionPercent%",
                                fontFamily = JBMonoMedium,
                                fontWeight = FontWeight.Medium,
                                fontSize = 26.sp,
                                color = DistractionRed
                            )
                            Text(
                                text = "Distraction",
                                fontFamily = DMSansRegular,
                                fontSize = 12.sp,
                                color = DistractionRed.copy(alpha = 0.8f)
                            )
                        }
                    }
                }

                // Productivity
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .height(110.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = TeaGreen),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Work,
                            contentDescription = null,
                            tint = WillowGreen,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = "$productivityPercent%",
                                fontFamily = JBMonoMedium,
                                fontWeight = FontWeight.Medium,
                                fontSize = 26.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Productive",
                                fontFamily = DMSansRegular,
                                fontSize = 12.sp,
                                color = WillowGreen
                            )
                        }
                    }
                }
            }
        }

        // ── TOP DISTRACTION HIGHLIGHT ────────────────────────────────────────
        item {
            val distractionApps = usageData
                .filter { it.category in listOf("Social", "Games", "Entertainment") }
                .sortedByDescending { it.timeInForegroundMs }
            val topDistraction = distractionApps.firstOrNull()

            if (topDistraction != null) {
                val timeMs = topDistraction.timeInForegroundMs
                val h = timeMs / 3600000
                val m = (timeMs % 3600000) / 60000
                val timeStr = if (h > 0) "${h}h ${m}m" else "${m}m"

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = DistractionRed.copy(alpha = 0.07f)),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(DistractionRed.copy(alpha = 0.12f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.TrendingUp,
                                contentDescription = null,
                                tint = DistractionRed,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Top distraction",
                                fontFamily = DMSansRegular,
                                fontSize = 11.sp,
                                color = DistractionRed.copy(alpha = 0.8f)
                            )
                            Text(
                                text = topDistraction.appName,
                                fontFamily = DMSansBold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Text(
                            text = timeStr,
                            fontFamily = JBMonoMedium,
                            fontSize = 14.sp,
                            color = DistractionRed
                        )
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = TeaGreen),
                    elevation = CardDefaults.cardElevation(0.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(WillowGreen.copy(alpha = 0.3f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.EmojiEvents,
                                contentDescription = null,
                                tint = WillowGreen,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text = "No distractions",
                                fontFamily = DMSansBold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "Great job staying focused!",
                                fontFamily = DMSansRegular,
                                fontSize = 12.sp,
                                color = WillowGreen
                            )
                        }
                    }
                }
            }
        }

        // ── AI INSIGHTS ──────────────────────────────────────────────────────
        item {
            val insightsText by profileViewModel.insightsText.collectAsState()
            val isGenerating by profileViewModel.isGeneratingInsights.collectAsState()
            AIInsightsCard(
                insightsText = insightsText,
                isLoading = isGenerating,
                onRefresh = { profileViewModel.generateInsights(usageData) }
            )
        }

        // ── YOUR APPS HEADER ─────────────────────────────────────────────────
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Your Apps",
                        fontFamily = BricolageGrotesqueEB,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Long-press to edit category",
                        fontFamily = DMSansRegular,
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
                // AI categorize button
                TextButton(
                    onClick = {
                        Toast.makeText(context, "AI categorization coming soon", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = Cerulean)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = "AI Sort",
                        fontFamily = DMSansBold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // ── CATEGORY FILTER CHIPS ─────────────────────────────────────────────
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(listOf("All", "Distraction", "Productivity", "Utility")) { cat ->
                    val catColor = when (cat) {
                        "Distraction" -> DistractionRed
                        "Productivity" -> Cerulean
                        "Utility" -> WillowGreen
                        else -> Cerulean
                    }
                    val isSelected = selectedCategory == cat || (cat == "All" && selectedCategory == null)
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = if (cat == "All") null else cat },
                        label = {
                            Text(
                                text = cat,
                                fontFamily = if (isSelected) DMSansBold else DMSansRegular,
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = if (isSelected && cat != "All") {
                            { Icon(Icons.Filled.Check, null, Modifier.size(14.dp)) }
                        } else null,
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = catColor.copy(alpha = 0.12f),
                            selectedLabelColor = catColor,
                            selectedLeadingIconColor = catColor
                        )
                    )
                }
            }
        }

        // ── APP LIST ─────────────────────────────────────────────────────────
        items(
            usageData.filter { app ->
                selectedCategory?.let { app.category == it } ?: true
            }.take(20)
        ) { app ->
            val timeMs = app.timeInForegroundMs
            val h = timeMs / 3600000
            val m = (timeMs % 3600000) / 60000
            val timeStr = if (h > 0) "${h}h ${m}m" else "${m}m"

            AppListItem(
                appName = app.appName,
                category = app.category,
                time = timeStr,
                onLongPress = {
                    selectedAppForEdit = app
                    selectedAppCategory = app.category
                    showCategoryDialog = true
                }
            )
        }

        // ── EXERCISES HEADER ─────────────────────────────────────────────────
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
        listOf(
            ExerciseItem("Screen Time Break", "Take a break from your phone", "2 min", "https://youtu.be/OwlXbUYDf0w"),
            ExerciseItem("Digital Detox Tips", "Reduce screen time with simple habits", "3 min", "https://youtube.com/shorts/grp1vZT8QkA"),
            ExerciseItem("Mindful Phone Habits", "Use your phone intentionally", "4 min", "https://youtube.com/shorts/kDlHcnnBJlA")
        ).forEach { exercise ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable {
                            try {
                                val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(exercise.youtubeUrl))
                                intent.setPackage("com.google.android.youtube")
                                context.startActivity(intent)
                            } catch (e: Exception) {
                                try {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(exercise.youtubeUrl)))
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
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(Cerulean.copy(alpha = 0.1f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Filled.PlayArrow,
                                contentDescription = null,
                                tint = Cerulean,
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
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(Cerulean.copy(alpha = 0.08f))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = exercise.duration,
                                fontFamily = JBMonoRegular,
                                fontSize = 11.sp,
                                color = Cerulean
                            )
                        }
                    }
                }
            }
        }

        // ── SETTINGS ─────────────────────────────────────────────────────────
        item {
            ScreenTimeSettingsSection(
                expanded = settingsExpanded,
                onToggle = { settingsExpanded = !settingsExpanded },
                isTrackingEnabled = isTrackingEnabled,
                onTrackingChange = { enabled -> profileViewModel.toggleTracking(context, enabled) },
                thresholdMinutes = thresholdMinutes,
                onThresholdChange = { showThresholdDialog = true },
                quietHours = quietHours,
                onQuietHoursChange = { start, end -> profileViewModel.saveQuietHours(start, end) }
            )
        }

        // FAB clearance padding
        item {
            Spacer(modifier = Modifier.height(96.dp))
        }
    }

    // Dialogs
    if (showThresholdDialog) {
        ThresholdPickerDialog(
            currentThreshold = thresholdMinutes,
            onDismiss = { showThresholdDialog = false },
            onSave = { distraction, total ->
                profileViewModel.saveCustomThreshold(distraction, total)
                showThresholdDialog = false
            }
        )
    }

    if (showCategoryDialog) {
        selectedAppForEdit?.let { app ->
            CategoryEditDialog(
                appName = app.appName,
                currentCategory = app.category,
                onDismiss = { showCategoryDialog = false },
                onSave = { newCat ->
                    Toast.makeText(context, "Category changed to $newCat", Toast.LENGTH_SHORT).show()
                    showCategoryDialog = false
                }
            )
        }
    }
}

// ── AI Insights Card ──────────────────────────────────────────────────────────
@Composable
private fun AIInsightsCard(
    insightsText: String?,
    isLoading: Boolean,
    onRefresh: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Cerulean.copy(alpha = 0.07f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Cerulean.copy(alpha = 0.12f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Psychology,
                            contentDescription = null,
                            tint = Cerulean,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "AI Insights",
                        fontFamily = BricolageGrotesqueEB,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = Cerulean
                    )
                }
                IconButton(
                    onClick = onRefresh,
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.dp,
                            color = Cerulean
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Filled.Refresh,
                            contentDescription = "Refresh insights",
                            tint = Cerulean.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (insightsText != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    insightsText.split("\n").forEach { line ->
                        when {
                            line.startsWith("## ") -> Text(
                                text = line.removePrefix("## "),
                                fontFamily = DMSansBold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            line.startsWith("### ") -> Text(
                                text = line.removePrefix("### "),
                                fontFamily = DMSansBold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            line.startsWith("- ") -> Row {
                                Text(
                                    text = "•  ",
                                    fontFamily = DMSansRegular,
                                    color = Cerulean,
                                    fontSize = 12.sp
                                )
                                Text(
                                    text = line.removePrefix("- "),
                                    fontFamily = DMSansRegular,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            line.startsWith("**") && line.endsWith("**") -> Text(
                                text = line.removeSurrounding("**"),
                                fontFamily = DMSansBold,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            line.isNotBlank() -> Text(
                                text = line,
                                fontFamily = DMSansRegular,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            } else {
                Text(
                    text = "Tap refresh to get personalized insights about your usage patterns.",
                    fontFamily = DMSansRegular,
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

// ── App list item ─────────────────────────────────────────────────────────────
@Composable
private fun AppListItem(
    appName: String,
    category: String,
    time: String,
    onLongPress: (() -> Unit)? = null
) {
    val categoryColor = when (category) {
        "Distraction" -> DistractionRed
        "Productivity" -> Cerulean
        else -> WillowGreen
    }
    val categoryIcon = when (category) {
        "Distraction" -> Icons.Filled.Games
        "Productivity" -> Icons.Filled.Work
        else -> Icons.Outlined.PhoneAndroid
    }

    val interactionSource = remember { MutableInteractionSource() }
    val cardModifier = if (onLongPress != null) {
        Modifier.combinedClickable(
            interactionSource = interactionSource,
            indication = null,
            onClick = { },
            onLongClick = { onLongPress() }
        )
    } else Modifier

    Card(
        modifier = cardModifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Category-coloured icon container
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(categoryColor.copy(alpha = 0.1f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon,
                    contentDescription = null,
                    tint = categoryColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appName,
                    fontFamily = DMSansBold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = category,
                    fontFamily = DMSansRegular,
                    fontSize = 11.sp,
                    color = categoryColor
                )
            }

            Text(
                text = time,
                fontFamily = JBMonoMedium,
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// ── Settings section ──────────────────────────────────────────────────────────
@Composable
private fun ScreenTimeSettingsSection(
    expanded: Boolean,
    onToggle: () -> Unit,
    isTrackingEnabled: Boolean,
    onTrackingChange: (Boolean) -> Unit,
    thresholdMinutes: ThresholdMinutes,
    onThresholdChange: () -> Unit,
    quietHours: Pair<Int, Int>,
    onQuietHoursChange: (Int, Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column {
            // Collapsible header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() }
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Timer,
                        contentDescription = null,
                        tint = Cerulean,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Settings",
                        fontFamily = BricolageGrotesqueEB,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp)
                )
            }

            if (expanded) {
                Divider(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    thickness = 1.dp
                )

                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    // Tracking toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Smartphone,
                                contentDescription = null,
                                tint = Cerulean,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "Screen Time Tracking",
                                    fontFamily = DMSansBold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "Monitor app usage in background",
                                    fontFamily = DMSansRegular,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isTrackingEnabled,
                            onCheckedChange = onTrackingChange,
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Cerulean,
                                checkedTrackColor = Cerulean.copy(alpha = 0.4f)
                            )
                        )
                    }

                    // Daily limit
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AccessTime,
                                contentDescription = null,
                                tint = Cerulean,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "Daily Limit",
                                    fontFamily = DMSansBold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                val h = thresholdMinutes.totalMinutes / 60
                                val m = thresholdMinutes.totalMinutes % 60
                                Text(
                                    text = if (h > 0) "${h}h ${m}m total" else "${m}m total",
                                    fontFamily = JBMonoRegular,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        TextButton(
                            onClick = onThresholdChange,
                            colors = ButtonDefaults.textButtonColors(contentColor = Cerulean)
                        ) {
                            Text(
                                text = "Change",
                                fontFamily = DMSansBold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    // Quiet hours
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = if (quietHours.first == 0) Icons.Filled.NotificationsOff
                                else Icons.Filled.NotificationsActive,
                                contentDescription = null,
                                tint = Cerulean,
                                modifier = Modifier.size(18.dp)
                            )
                            Column {
                                Text(
                                    text = "Quiet Hours",
                                    fontFamily = DMSansBold,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (quietHours.first == 0) "Disabled"
                                    else "${quietHours.first}:00 - ${quietHours.second}:00",
                                    fontFamily = DMSansRegular,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        TextButton(
                            onClick = {
                                if (quietHours.first == 22 && quietHours.second == 7)
                                    onQuietHoursChange(0, 0)
                                else
                                    onQuietHoursChange(22, 7)
                            },
                            colors = ButtonDefaults.textButtonColors(contentColor = Cerulean)
                        ) {
                            Text(
                                text = if (quietHours.first == 0) "Enable" else "Disable",
                                fontFamily = DMSansBold,
                                fontSize = 13.sp
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class ExerciseItem(
    val title: String,
    val description: String,
    val duration: String,
    val youtubeUrl: String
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