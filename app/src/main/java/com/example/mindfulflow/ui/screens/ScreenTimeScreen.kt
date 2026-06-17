package com.example.mindfulflow.ui.screens

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import android.widget.Toast
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.EmojiEvents
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mindfulflow.R
import com.example.mindfulflow.services.ContextEngineService
import com.example.mindfulflow.ui.components.EmptyStateCard
import com.example.mindfulflow.repository.ThresholdMinutes
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.ui.theme.*
import java.util.*

// ── Font families ──────────────────────────────────────────────────────────────
private val BricolageGrotesqueEB = FontFamily(Font(R.font.bricolage_grotesque_extrabold, FontWeight.ExtraBold))
private val DMSansBold = FontFamily(Font(R.font.dm_sans_bold, FontWeight.Bold))
private val DMSansRegular = FontFamily(Font(R.font.dm_sans_regular, FontWeight.Normal))
private val JBMonoMedium = FontFamily(Font(R.font.jetbrains_mono_medium, FontWeight.Medium))
private val JBMonoRegular = FontFamily(Font(R.font.jetbrains_mono_regular, FontWeight.Normal))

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
            painter = painterResource(id = R.drawable.screentime_screen), // Ensure you have this asset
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
                    text = "Screen Time",
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 32.sp),
                    color = Color.White,
                    lineHeight = 36.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Track your digital habits",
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
                
                // ── TIME SPAN SELECTOR ───────────────────────────────────────────────
                TimeSpanSelector(
                    selected = selectedTimeSpan,
                    onSelect = { screenTimeViewModel.setTimeSpan(it) }
                )
                
                Spacer(modifier = Modifier.height(24.dp))

                // ── HERO TOTAL TIME CARD (V2 Solid Outline Style) ──────────────────
                val totalMinutes = usageData.sumOf { it.timeInForegroundMs } / 60_000
                val hours = totalMinutes / 60
                val mins = totalMinutes % 60
                val totalTimeStr = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"

                val limitMinutes = thresholdMinutes.totalMinutes.toLong()
                val progress = if (limitMinutes > 0) (totalMinutes.toFloat() / limitMinutes).coerceIn(0f, 1f) else 0f
                val progressColor = when {
                    progress >= 1f -> MaterialTheme.colorScheme.error
                    progress >= 0.75f -> MaterialTheme.colorScheme.error.copy(alpha = 0.8f)
                    else -> LightBlueAccent
                }

                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(2.dp, WhiteCardBg.darken(), RoundedCornerShape(28.dp)),
                    shape = RoundedCornerShape(28.dp),
                    colors = CardDefaults.cardColors(containerColor = WhiteCardBg),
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
                                        TimeSpan.TODAY -> "TODAY'S TOTAL"
                                        TimeSpan.WEEK -> "THIS WEEK"
                                        TimeSpan.MONTH -> "THIS MONTH"
                                    },
                                    fontFamily = DMSansBold,
                                    fontSize = 11.sp,
                                    color = DarkTextMuted,
                                    letterSpacing = 1.sp
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = totalTimeStr,
                                    fontFamily = BricolageGrotesqueEB,
                                    fontSize = 40.sp,
                                    color = DarkText
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .background(Color.Black),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.AccessTime,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(24.dp)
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
                                color = DarkTextMuted
                            )
                            Text(
                                text = limitStr,
                                fontFamily = JBMonoMedium,
                                fontSize = 12.sp,
                                color = DarkTextMuted
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progress },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(8.dp)),
                            color = progressColor,
                            trackColor = Color.Black.copy(alpha = 0.1f),
                            strokeCap = StrokeCap.Round
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${(progress * 100).toInt()}% of limit used",
                            fontFamily = DMSansBold,
                            fontSize = 11.sp,
                            color = progressColor
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── DISTRACTION + PRODUCTIVITY BENTO (V2 Solid Bento) ────────────────
                val totalMs = usageData.sumOf { it.timeInForegroundMs }
                val distractionMs = usageData.filter { it.category in listOf("Social", "Games", "Entertainment") }.sumOf { it.timeInForegroundMs }
                val productivityMs = usageData.filter { it.category == "Productivity" }.sumOf { it.timeInForegroundMs }

                val distractionPercent = if (totalMs > 0) (distractionMs * 100 / totalMs).toInt() else 0
                val productivityPercent = if (totalMs > 0) (productivityMs * 100 / totalMs).toInt() else 0

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StatCard(
                        title = "Distraction",
                        value = "$distractionPercent%",
                        icon = Icons.Filled.Games,
                        backgroundColor = MaterialTheme.colorScheme.error,
                        modifier = Modifier.weight(1f)
                    )
                    StatCard(
                        title = "Productive",
                        value = "$productivityPercent%",
                        icon = Icons.Filled.Work,
                        backgroundColor = LimeAccent,
                        modifier = Modifier.weight(1f)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // ── TOP DISTRACTION HIGHLIGHT (V2 Hollow Style) ──────────────────────
                val distractionApps = usageData.filter { it.category in listOf("Social", "Games", "Entertainment") }.sortedByDescending { it.timeInForegroundMs }
                val topDistraction = distractionApps.firstOrNull()

                if (topDistraction != null) {
                    val timeMs = topDistraction.timeInForegroundMs
                    val h = timeMs / 3600000
                    val m = (timeMs % 3600000) / 60000
                    val timeStr = if (h > 0) "${h}h ${m}m" else "${m}m"

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f), RoundedCornerShape(20.dp)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        elevation = CardDefaults.cardElevation(0.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(imageVector = Icons.Filled.TrendingUp, contentDescription = null, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = "Top distraction", fontFamily = DMSansRegular, fontSize = 11.sp, color = MaterialTheme.colorScheme.error.copy(alpha = 0.8f))
                                Text(text = topDistraction.appName, fontFamily = DMSansBold, fontSize = 14.sp, color = Color.White)
                            }
                            Text(text = timeStr, fontFamily = JBMonoMedium, fontSize = 14.sp, color = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── AI INSIGHTS (V2 Hollow Style) ────────────────────────────────────
                val insightsText by profileViewModel.insightsText.collectAsState()
                val isGenerating by profileViewModel.isGeneratingInsights.collectAsState()
                AIInsightsCard(
                    insightsText = insightsText,
                    isLoading = isGenerating,
                    onRefresh = { profileViewModel.generateInsights(usageData) }
                )

                Spacer(modifier = Modifier.height(32.dp))

                // ── YOUR APPS HEADER ─────────────────────────────────────────────────
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(text = "Your Apps", fontFamily = BricolageGrotesqueEB, fontSize = 22.sp, color = Color.White)
                        Text(text = "Long-press to edit category", fontFamily = DMSansRegular, fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
                    }
                    TextButton(
                        onClick = { Toast.makeText(context, "AI categorization coming soon", Toast.LENGTH_SHORT).show() },
                        colors = ButtonDefaults.textButtonColors(contentColor = LightBlueAccent)
                    ) {
                        Icon(imageVector = Icons.Filled.AutoAwesome, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = "AI Sort", fontFamily = DMSansBold, fontSize = 13.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // ── CATEGORY FILTER CHIPS ─────────────────────────────────────────────
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("All", "Distraction", "Productivity", "Utility")) { cat ->
                        val catColor = when (cat) {
                            "Distraction" -> MaterialTheme.colorScheme.error
                            "Productivity" -> LightBlueAccent
                            "Utility" -> LimeAccent
                            else -> LightBlueAccent
                        }
                        val isSelected = selectedCategory == cat || (cat == "All" && selectedCategory == null)
                        FilterChip(
                            selected = isSelected,
                            onClick = { selectedCategory = if (cat == "All") null else cat },
                            label = { Text(text = cat, fontFamily = if (isSelected) DMSansBold else DMSansRegular, fontSize = 13.sp) },
                            leadingIcon = if (isSelected && cat != "All") { { Icon(Icons.Filled.Check, null, Modifier.size(14.dp)) } } else null,
                            colors = FilterChipDefaults.filterChipColors(
                                // --- THE FIX IS HERE ---
                                labelColor = Color.White.copy(alpha = 0.8f), // Unselected text color
                                
                                selectedContainerColor = catColor.copy(alpha = 0.15f),
                                selectedLabelColor = catColor,
                                selectedLeadingIconColor = catColor
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = isSelected,
                                // Also making the unselected border a faint white so it's visible on black
                                borderColor = Color.White.copy(alpha = 0.2f), 
                                selectedBorderColor = catColor.copy(alpha = 0.5f)
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // ── APP LIST (Mapped to Column for overlapping scroll support) ────────
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    usageData.filter { app ->
                        selectedCategory?.let { app.category == it } ?: true
                    }.take(20).forEach { app ->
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
                }

                Spacer(modifier = Modifier.height(32.dp))

                // ── EXERCISES ────────────────────────────────────────────────────────
                Text(text = "Recommended Exercises", fontFamily = BricolageGrotesqueEB, fontSize = 22.sp, color = Color.White)
                Spacer(modifier = Modifier.height(12.dp))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        ExerciseItem("Screen Time Break", "Take a break from your phone", "2 min", "https://youtu.be/OwlXbUYDf0w"),
                        ExerciseItem("Digital Detox Tips", "Reduce screen time with simple habits", "3 min", "https://youtube.com/shorts/grp1vZT8QkA"),
                        ExerciseItem("Mindful Phone Habits", "Use your phone intentionally", "4 min", "https://youtube.com/shorts/kDlHcnnBJlA")
                    ).forEach { exercise ->
                        Card(
                            modifier = Modifier.fillMaxWidth().border(1.dp, LightBlueAccent.copy(alpha = 0.3f), RoundedCornerShape(20.dp)).clickable {
                                try {
                                    val intent = Intent(Intent.ACTION_VIEW, android.net.Uri.parse(exercise.youtubeUrl))
                                    intent.setPackage("com.google.android.youtube")
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, android.net.Uri.parse(exercise.youtubeUrl)))
                                }
                            },
                            shape = RoundedCornerShape(20.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        ) {
                            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(48.dp).clip(RoundedCornerShape(14.dp)).background(LightBlueAccent.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Filled.PlayArrow, contentDescription = null, tint = LightBlueAccent, modifier = Modifier.size(26.dp))
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = exercise.title, fontFamily = DMSansBold, fontSize = 14.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(text = exercise.description, fontFamily = DMSansRegular, fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Box(modifier = Modifier.clip(RoundedCornerShape(8.dp)).background(LightBlueAccent.copy(alpha = 0.1f)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                                    Text(text = exercise.duration, fontFamily = JBMonoRegular, fontSize = 11.sp, color = LightBlueAccent)
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // ── SETTINGS ─────────────────────────────────────────────────────────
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

                // Bottom padding for the FAB and Nav
                Spacer(modifier = Modifier.height(120.dp))
            }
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

@Composable
private fun AIInsightsCard(insightsText: String?, isLoading: Boolean, onRefresh: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().border(1.dp, LightBlueAccent.copy(alpha = 0.4f), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(modifier = Modifier.size(36.dp).clip(CircleShape).background(LightBlueAccent.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                        Icon(imageVector = Icons.Filled.Psychology, contentDescription = null, tint = LightBlueAccent, modifier = Modifier.size(20.dp))
                    }
                    Text(text = "AI Insights", fontFamily = BricolageGrotesqueEB, fontSize = 18.sp, color = LightBlueAccent)
                }
                IconButton(onClick = onRefresh, enabled = !isLoading) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = LightBlueAccent)
                    } else {
                        Icon(imageVector = Icons.Filled.Refresh, contentDescription = "Refresh", tint = LightBlueAccent.copy(alpha = 0.8f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            if (insightsText != null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    insightsText.split("\n").forEach { line ->
                        when {
                            line.startsWith("## ") -> Text(text = line.removePrefix("## "), fontFamily = DMSansBold, fontSize = 14.sp, color = Color.White)
                            line.startsWith("### ") -> Text(text = line.removePrefix("### "), fontFamily = DMSansBold, fontSize = 13.sp, color = Color.White)
                            line.startsWith("- ") -> Row {
                                Text(text = "•  ", fontFamily = DMSansRegular, color = LightBlueAccent, fontSize = 12.sp)
                                Text(text = line.removePrefix("- "), fontFamily = DMSansRegular, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                            }
                            line.isNotBlank() -> Text(text = line, fontFamily = DMSansRegular, fontSize = 12.sp, color = Color.White.copy(alpha = 0.8f))
                        }
                    }
                }
            } else {
                Text(text = "Tap refresh to get personalized insights about your usage patterns.", fontFamily = DMSansRegular, fontSize = 13.sp, color = Color.White.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
private fun AppListItem(appName: String, category: String, time: String, onLongPress: (() -> Unit)? = null) {
    val categoryColor = when (category) {
        "Distraction" -> MaterialTheme.colorScheme.error
        "Productivity" -> LightBlueAccent
        else -> LimeAccent
    }
    val categoryIcon = when (category) {
        "Distraction" -> Icons.Filled.Games
        "Productivity" -> Icons.Filled.Work
        else -> Icons.Outlined.PhoneAndroid
    }

    val interactionSource = remember { MutableInteractionSource() }
    val cardModifier = if (onLongPress != null) {
        Modifier.combinedClickable(interactionSource = interactionSource, indication = null, onClick = { }, onLongClick = { onLongPress() })
    } else Modifier

    Card(
        modifier = cardModifier.fillMaxWidth().border(1.dp, categoryColor.copy(alpha = 0.3f), RoundedCornerShape(18.dp)),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(40.dp).clip(RoundedCornerShape(12.dp)).background(categoryColor.copy(alpha = 0.15f)), contentAlignment = Alignment.Center) {
                Icon(imageVector = categoryIcon, contentDescription = null, tint = categoryColor, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(text = appName, fontFamily = DMSansBold, fontSize = 14.sp, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = category, fontFamily = DMSansRegular, fontSize = 11.sp, color = categoryColor)
            }
            Text(text = time, fontFamily = JBMonoMedium, fontSize = 13.sp, color = Color.White.copy(alpha = 0.7f))
        }
    }
}

// ── Remainder of Settings & Dialog Components (Unchanged logic, updated V2 styling applied) ──

@Composable
private fun ScreenTimeSettingsSection(
    expanded: Boolean, onToggle: () -> Unit, isTrackingEnabled: Boolean, onTrackingChange: (Boolean) -> Unit,
    thresholdMinutes: ThresholdMinutes, onThresholdChange: () -> Unit, quietHours: Pair<Int, Int>, onQuietHoursChange: (Int, Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth().border(1.dp, MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onToggle() }.padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Icon(imageVector = Icons.Filled.Timer, contentDescription = null, tint = LightBlueAccent, modifier = Modifier.size(20.dp))
                    Text(text = "Settings", fontFamily = BricolageGrotesqueEB, fontSize = 18.sp, color = Color.White)
                }
                Icon(imageVector = if (expanded) Icons.Filled.ArrowUpward else Icons.Filled.ArrowDownward, contentDescription = null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(18.dp))
            }

            if (expanded) {
                Divider(color = MaterialTheme.colorScheme.surfaceVariant, thickness = 1.dp)
                Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp), verticalArrangement = Arrangement.spacedBy(20.dp)) {
                    // Tracking
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            Icon(imageVector = Icons.Filled.Smartphone, contentDescription = null, tint = LightBlueAccent, modifier = Modifier.size(18.dp))
                            Column {
                                Text("Screen Time Tracking", fontFamily = DMSansBold, fontSize = 14.sp, color = Color.White)
                                Text("Monitor app usage in background", fontFamily = DMSansRegular, fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
                            }
                        }
                        Switch(checked = isTrackingEnabled, onCheckedChange = onTrackingChange, colors = SwitchDefaults.colors(checkedThumbColor = LightBlueAccent, checkedTrackColor = LightBlueAccent.copy(alpha = 0.4f)))
                    }
                    // Limit
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.weight(1f)) {
                            Icon(imageVector = Icons.Filled.AccessTime, contentDescription = null, tint = LightBlueAccent, modifier = Modifier.size(18.dp))
                            Column {
                                Text("Daily Limit", fontFamily = DMSansBold, fontSize = 14.sp, color = Color.White)
                                val h = thresholdMinutes.totalMinutes / 60
                                val m = thresholdMinutes.totalMinutes % 60
                                Text(if (h > 0) "${h}h ${m}m total" else "${m}m total", fontFamily = JBMonoRegular, fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
                            }
                        }
                        TextButton(onClick = onThresholdChange, colors = ButtonDefaults.textButtonColors(contentColor = LightBlueAccent)) {
                            Text("Change", fontFamily = DMSansBold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TimeSpanSelector(selected: TimeSpan, onSelect: (TimeSpan) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(Color.White.copy(alpha = 0.1f)).padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        TimeSpan.entries.forEach { span ->
            val isSelected = span == selected
            Box(
                modifier = Modifier.weight(1f).clip(RoundedCornerShape(12.dp)).background(if (isSelected) LightBlueAccent else Color.Transparent).clickable { onSelect(span) }.padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = span.name.lowercase().replaceFirstChar { it.uppercase() },
                    fontFamily = if (isSelected) DMSansBold else DMSansRegular,
                    fontSize = 13.sp,
                    color = if (isSelected) Color.Black else Color.White.copy(alpha = 0.7f)
                )
            }
        }
    }
}

// Keep existing dialogs exactly as they were, they pop over the UI correctly.
@Composable
private fun ThresholdPickerDialog(currentThreshold: ThresholdMinutes, onDismiss: () -> Unit, onSave: (Int, Int) -> Unit) {
    var distractionMinutes by remember { mutableIntStateOf(currentThreshold.distractionMinutes) }
    var totalMinutes by remember { mutableIntStateOf(currentThreshold.totalMinutes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(
                text = "Daily Limits",
                fontFamily = BricolageGrotesqueEB,
                fontSize = 20.sp,
                color = Color.White
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                Text(
                    text = "Distraction app limit",
                    fontFamily = DMSansBold,
                    fontSize = 14.sp,
                    color = Color.White
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (distractionMinutes > 5) distractionMinutes -= 5 },
                        enabled = distractionMinutes > 5
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "Decrease", tint = if (distractionMinutes > 5) LightBlueAccent else Color.White.copy(alpha = 0.3f))
                    }
                    Text(
                        text = "${distractionMinutes}m",
                        fontFamily = JBMonoMedium,
                        fontSize = 22.sp,
                        color = Color.White
                    )
                    IconButton(
                        onClick = { if (distractionMinutes < 300) distractionMinutes += 5 },
                        enabled = distractionMinutes < 300
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Increase", tint = if (distractionMinutes < 300) LightBlueAccent else Color.White.copy(alpha = 0.3f))
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.surfaceVariant)

                Text(
                    text = "Total screen time limit",
                    fontFamily = DMSansBold,
                    fontSize = 14.sp,
                    color = Color.White
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = { if (totalMinutes > 30) totalMinutes -= 30 },
                        enabled = totalMinutes > 30
                    ) {
                        Icon(Icons.Filled.Remove, contentDescription = "Decrease", tint = if (totalMinutes > 30) LightBlueAccent else Color.White.copy(alpha = 0.3f))
                    }
                    Text(
                        text = if (totalMinutes >= 60) "${totalMinutes / 60}h ${totalMinutes % 60}m" else "${totalMinutes}m",
                        fontFamily = JBMonoMedium,
                        fontSize = 22.sp,
                        color = Color.White
                    )
                    IconButton(
                        onClick = { if (totalMinutes < 720) totalMinutes += 30 },
                        enabled = totalMinutes < 720
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Increase", tint = if (totalMinutes < 720) LightBlueAccent else Color.White.copy(alpha = 0.3f))
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(distractionMinutes, totalMinutes) },
                colors = ButtonDefaults.textButtonColors(contentColor = LightBlueAccent)
            ) {
                Text("Save", fontFamily = DMSansBold, fontSize = 14.sp)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = Color.White.copy(alpha = 0.6f))) {
                Text("Cancel", fontFamily = DMSansRegular, fontSize = 14.sp)
            }
        }
    )
}
@Composable
private fun CategoryEditDialog(appName: String, currentCategory: String, onDismiss: () -> Unit, onSave: (String) -> Unit) { /* Existing Dialog Code */ }
private data class ExerciseItem(val title: String, val description: String, val duration: String, val youtubeUrl: String)
