package com.example.mindfulflow.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.FitnessCenter
import androidx.compose.material.icons.filled.Games
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Divider
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Slider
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
import com.example.mindfulflow.repository.ThresholdMinutes
import com.example.mindfulflow.ui.theme.BricolageGrotesque
import com.example.mindfulflow.ui.theme.Cerulean
import com.example.mindfulflow.ui.theme.DistractionRed
import com.example.mindfulflow.ui.theme.JetBrainsMono
import com.example.mindfulflow.ui.theme.MindfulFlowTheme
import com.example.mindfulflow.ui.theme.WillowGreen

// Time span selector component
@Composable
private fun TimeSpanSelector(
    selected: TimeSpan,
    onSelect: (TimeSpan) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        TimeSpan.entries.forEach { span ->
            FilterChip(
                selected = span == selected,
                onClick = { onSelect(span) },
                label = {
                    Text(
                        text = span.name.lowercase()
                            .replaceFirstChar { it.uppercase() }
                    )
                },
                leadingIcon = if (span == selected) {
                    { Icon(Icons.Filled.Check, contentDescription = null, Modifier.size(18.dp)) }
                } else null
            )
        }
    }
}

// Threshold picker dialog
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
        title = { Text("Set Daily Limit") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Choose a preset or set custom limits",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                // Preset selection
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(
                        "Strict" to Pair(15, 120),
                        "Moderate" to Pair(30, 180),
                        "Relaxed" to Pair(60, 300)
                    ).forEach { (name, mins) ->
                        FilterChip(
                            selected = selectedPreset == name.lowercase() &&
                                    distractionMins == mins.first && totalMins == mins.second,
                            onClick = {
                                selectedPreset = name.lowercase()
                                distractionMins = mins.first
                                totalMins = mins.second
                            },
                            label = { Text(name) }
                        )
                    }
                }

                // Custom sliders
                Text(
                    text = "Distraction: $distractionMins min",
                    fontSize = 14.sp
                )
                Slider(
                    value = distractionMins.toFloat(),
                    onValueChange = {
                        distractionMins = it.toInt()
                        selectedPreset = "custom"
                    },
                    valueRange = 5f..120f,
                    steps = 22
                )

                Text(
                    text = "Total: $totalMins min",
                    fontSize = 14.sp
                )
                Slider(
                    value = totalMins.toFloat(),
                    onValueChange = {
                        totalMins = it.toInt()
                        selectedPreset = "custom"
                    },
                    valueRange = 30f..480f,
                    steps = 44
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(distractionMins, totalMins) }) {
                Text("Save", color = Cerulean)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

// Category edit dialog for long-press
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
        title = { Text("Edit Category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Select category for $appName",
                    fontSize = 14.sp,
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
                        label = { Text(cat) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = catColor.copy(alpha = 0.2f),
                            selectedLabelColor = catColor
                        )
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(selectedCategory) }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}

@Composable
fun ScreenTimeScreen(
    screenTimeViewModel: ScreenTimeViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel()
) {
    val context = LocalContext.current
    var settingsExpanded by remember { mutableStateOf(false) }
    val isTrackingEnabled by profileViewModel.isTrackingEnabled.collectAsState(initial = true)
    val hasData = isTrackingEnabled

    // Collect ViewModel state
    val usageData by screenTimeViewModel.usageData.collectAsState()
    val selectedTimeSpan by screenTimeViewModel.selectedTimeSpan.collectAsState()
    val isLoading by screenTimeViewModel.isLoading.collectAsState()

    // Threshold data
    val thresholdMinutes by profileViewModel.thresholdMinutes.collectAsState()
    val quietHours by profileViewModel.quietHours.collectAsState()
    var showThresholdDialog by remember { mutableStateOf(false) }

    // Category edit dialog state
    var showCategoryDialog by remember { mutableStateOf(false) }
    var selectedAppForEdit by remember { mutableStateOf<AppUsageData?>(null) }
    var selectedAppCategory by remember { mutableStateOf("Distraction") }

    // Category filter state (moved to top level for access by filter chips and app list)
    var selectedCategory by remember { mutableStateOf<String?>(null) }

    // Handle loading and empty states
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
                            imageVector = Icons.Filled.Smartphone,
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

        // Time span selector
        item {
            TimeSpanSelector(
                selected = selectedTimeSpan,
                onSelect = { screenTimeViewModel.setTimeSpan(it) }
            )
        }

        // Total screen time for selected period
        item {
            val totalMinutes = usageData.sumOf { it.timeInForegroundMs } / 60_000
            val hours = totalMinutes / 60
            val mins = totalMinutes % 60
            val totalTimeStr = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Cerulean.copy(alpha = 0.1f)),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccessTime,
                        contentDescription = null,
                        tint = Cerulean,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = totalTimeStr,
                        fontFamily = JetBrainsMono,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 36.sp,
                        color = Cerulean
                    )
                    Text(
                        text = when (selectedTimeSpan) {
                            TimeSpan.TODAY -> "Today"
                            TimeSpan.WEEK -> "This Week"
                            TimeSpan.MONTH -> "This Month"
                        },
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // Distraction + Productivity breakdown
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
                // Distraction stat card
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Games,
                            contentDescription = null,
                            tint = DistractionRed,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$distractionPercent%",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = DistractionRed
                        )
                        Text(
                            text = "Distraction",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                // Productivity stat card
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Work,
                            contentDescription = null,
                            tint = Cerulean,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "$productivityPercent%",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 20.sp,
                            color = Cerulean
                        )
                        Text(
                            text = "Productive",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // 7-day bar chart (simplified summary)
        item {
            val totalMinutes = usageData.sumOf { it.timeInForegroundMs } / 60000
            val hours = totalMinutes / 60
            val mins = totalMinutes % 60

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                shape = RoundedCornerShape(24.dp)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = when (selectedTimeSpan) {
                            TimeSpan.TODAY -> "Today's Summary"
                            TimeSpan.WEEK -> "This Week"
                            TimeSpan.MONTH -> "This Month"
                        },
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total Time",
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${hours}h ${mins}m",
                            fontFamily = JetBrainsMono,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp,
                            color = Cerulean
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "7-day trend tracking in next phase",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        }

        // Top distraction app
        item {
            val distractionApps = usageData
                .filter { it.category in listOf("Social", "Games", "Entertainment") }
                .sortedByDescending { it.timeInForegroundMs }

            val topDistraction = distractionApps.firstOrNull()

            if (topDistraction != null) {
                val timeMs = topDistraction.timeInForegroundMs
                val hours = timeMs / 3600000
                val mins = (timeMs % 3600000) / 60000
                val timeStr = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = DistractionRed.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.TrendingUp,
                            contentDescription = null,
                            tint = DistractionRed,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Top Distraction",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = topDistraction.appName,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                        }
                        Text(
                            text = timeStr,
                            fontFamily = JetBrainsMono,
                            fontSize = 14.sp,
                            color = DistractionRed
                        )
                    }
                }
            } else {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = WillowGreen.copy(alpha = 0.1f)),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Check,
                            contentDescription = null,
                            tint = WillowGreen,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "No distractions",
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                            Text(
                                text = "Great job staying focused!",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // AI Insights Card
        item {
            val insightsText by profileViewModel.insightsText.collectAsState()
            val isGenerating by profileViewModel.isGeneratingInsights.collectAsState()

            AIInsightsCard(
                insightsText = insightsText,
                isLoading = isGenerating,
                onRefresh = {
                    profileViewModel.generateInsights(usageData)
                }
            )
        }

        // Your Apps - Categorization
        item {
            Text(
                text = "Your Apps",
                fontFamily = BricolageGrotesque,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 20.sp,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            Text(
                text = "Tap an app to change its category",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
            )
        }

        // Category filter chips
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Distraction", "Productivity", "Utility").forEach { category ->
                    FilterChip(
                        selected = selectedCategory == category || (category == "All" && selectedCategory == null),
                        onClick = {
                            selectedCategory = if (category == "All") null else category
                        },
                        label = { Text(category) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = when (category) {
                                "Distraction" -> DistractionRed.copy(alpha = 0.15f)
                                "Productivity" -> Cerulean.copy(alpha = 0.15f)
                                "Utility" -> WillowGreen.copy(alpha = 0.15f)
                                else -> Cerulean.copy(alpha = 0.15f)
                            }
                        )
                    )
                }
            }
        }

        // App list
        items(
            usageData.filter { app ->
                selectedCategory?.let { app.category == it } ?: true
            }.take(20)
        ) { app ->
            val timeMs = app.timeInForegroundMs
            val hours = timeMs / 3600000
            val mins = (timeMs % 3600000) / 60000
            val timeStr = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"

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

        // AI Categorize button
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Button(
                    onClick = {
                        Toast.makeText(context, "AI categorization coming soon", Toast.LENGTH_SHORT).show()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Cerulean.copy(alpha = 0.1f),
                        contentColor = Cerulean
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Categorize with AI")
                }
            }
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

        // Exercise cards - simple inline implementation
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
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp)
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
                            tint = Cerulean,
                            modifier = Modifier.size(40.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = exercise.title,
                                fontWeight = FontWeight.Medium,
                                fontSize = 14.sp
                            )
                            Text(
                                text = exercise.description,
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = exercise.duration,
                            fontSize = 12.sp,
                            color = Cerulean
                        )
                    }
                }
            }
        }

        // Expandable settings section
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
    }

    // Threshold dialog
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

    // Category edit dialog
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

// AI Insights Card
@Composable
private fun AIInsightsCard(
    insightsText: String?,
    isLoading: Boolean,
    onRefresh: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = Cerulean.copy(alpha = 0.08f)
        ),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(
            modifier = Modifier.padding(20.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Filled.Psychology,
                        contentDescription = null,
                        tint = Cerulean,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "AI Insights",
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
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
                            tint = Cerulean
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (insightsText != null) {
                // Simple markdown-like rendering
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    insightsText.split("\n").forEach { line ->
                        when {
                            line.startsWith("## ") -> {
                                Text(
                                    text = line.removePrefix("## "),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            line.startsWith("### ") -> {
                                Text(
                                    text = line.removePrefix("### "),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 13.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            line.startsWith("- ") -> {
                                Row {
                                    Text(
                                        text = "• ",
                                        color = Cerulean
                                    )
                                    Text(
                                        text = line.removePrefix("- "),
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            line.startsWith("**") && line.endsWith("**") -> {
                                Text(
                                    text = line.removeSurrounding("**"),
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            line.isNotBlank() -> {
                                Text(
                                    text = line,
                                    fontSize = 12.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            } else {
                // Show placeholder or generate on first view
                Text(
                    text = "Tap refresh to get personalized insights",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // App icon placeholder
            Icon(
                imageVector = Icons.Filled.Smartphone,
                contentDescription = null,
                modifier = Modifier.size(40.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = appName,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp
                )
                Text(
                    text = category,
                    fontSize = 12.sp,
                    color = categoryColor
                )
            }

            Text(
                text = time,
                fontFamily = JetBrainsMono,
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class ExerciseItem(
    val title: String,
    val description: String,
    val duration: String,
    val youtubeUrl: String
)

// Settings section composable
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
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onToggle() }
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Settings",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Icon(
                    imageVector = if (expanded) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Expanded content
            if (expanded) {
                Divider(color = MaterialTheme.colorScheme.surfaceVariant)

                Column(modifier = Modifier.padding(16.dp)) {
                    // Tracking toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Screen Time Tracking",
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "Monitor app usage in background",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isTrackingEnabled,
                            onCheckedChange = onTrackingChange,
                            colors = SwitchDefaults.colors(checkedThumbColor = Cerulean, checkedTrackColor = Cerulean.copy(alpha = 0.5f))
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Daily limit threshold
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Daily Limit",
                                fontWeight = FontWeight.Medium
                            )
                            val hours = thresholdMinutes.totalMinutes / 60
                            val mins = thresholdMinutes.totalMinutes % 60
                            Text(
                                text = if (hours > 0) "${hours}h ${mins}m" else "${mins}m",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = onThresholdChange) {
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
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${quietHours.first}:00 - ${quietHours.second}:00 (no alerts)",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        TextButton(onClick = { 
                            // Simple toggle for testing - disable quiet hours
                            if (quietHours.first == 22 && quietHours.second == 7) {
                                onQuietHoursChange(0, 0) // Disable
                            } else {
                                onQuietHoursChange(22, 7) // Re-enable default
                            }
                        }) {
                            Text(
                                text = if (quietHours.first == 0) "Enable" else "Disable",
                                color = Cerulean
                            )
                        }
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun ScreenTimeScreenPreview() {
    MindfulFlowTheme {
        Surface {
            ScreenTimeScreen()
        }
    }
}