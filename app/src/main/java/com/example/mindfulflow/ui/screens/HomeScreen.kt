package com.example.mindfulflow.ui.screens

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import androidx.lifecycle.viewmodel.compose.viewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(viewModel: ScreenTimeViewModel = viewModel()) {
    val context = LocalContext.current

    // Check for the system permission
    var hasPermission by remember { mutableStateOf(checkUsageStatsPermission(context)) }

    // Collect our ViewModel data
    val usageData by viewModel.usageData.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val selectedTimeSpan by viewModel.selectedTimeSpan.collectAsState()

    val currentDate = remember { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // --- HEADER ---
        Text(
            text = "Dashboard",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = currentDate,
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(bottom = 24.dp)
        )

        if (!hasPermission) {
            PermissionRequestCard(context) { hasPermission = checkUsageStatsPermission(context) }
            return@Column
        }

        // --- OVERLAY SERVICE TRIGGER ---
        Button(
            onClick = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && !Settings.canDrawOverlays(context)) {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.parse("package:${context.packageName}"))
                    context.startActivity(intent)
                } else {
                    context.startService(Intent(context, com.example.mindfulflow.services.OverlayService::class.java))
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Launch Mindful Bubble")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // --- TIME SPAN TOGGLES ---
        TimeSpanSelector(
            selectedSpan = selectedTimeSpan,
            onSpanSelected = { viewModel.setTimeSpan(it) }
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (isLoading) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else if (usageData.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No screen time data available.", color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        } else {
            // Calculate total time for percentages
            val totalTimeMs = usageData.sumOf { it.timeInForegroundMs }

            // --- CUSTOM CATEGORY BAR GRAPH ---
            CategoryBarGraph(usageData = usageData, totalTimeMs = totalTimeMs)

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Most Used Apps",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // --- DETAILED APP LIST ---
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp) // Leave room for bottom nav bar
            ) {
                items(usageData) { appData ->
                    AppUsageRow(appData = appData, totalTimeMs = totalTimeMs)
                }
            }
        }
    }
}

// --- UI COMPONENTS ---

@Composable
fun TimeSpanSelector(selectedSpan: TimeSpan, onSpanSelected: (TimeSpan) -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(50)),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TimeSpan.values().forEach { span ->
            val isSelected = span == selectedSpan
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent)
                    .clickable { onSpanSelected(span) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = span.name.lowercase().replaceFirstChar { it.uppercase() },
                    color = if (isSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun CategoryBarGraph(usageData: List<AppUsageData>, totalTimeMs: Long) {
    // Group apps by category and sum their times
    val categoryData = usageData.groupBy { it.category }
        .mapValues { entry -> entry.value.sumOf { it.timeInForegroundMs } }
        .toList()
        .sortedByDescending { it.second }
        .take(5) // Show top 5 categories

    val maxCategoryTime = categoryData.maxOfOrNull { it.second } ?: 1L

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(24.dp)
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Screen Time Breakdown", fontWeight = FontWeight.Bold, fontSize = 16.sp)
            Text(formatTime(totalTimeMs), fontSize = 28.sp, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.primary)

            Spacer(modifier = Modifier.height(24.dp))

            // The Graph Area
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.Bottom
            ) {
                categoryData.forEach { (category, timeMs) ->
                    // Animate the bar growing from the bottom
                    val targetFraction = (timeMs.toFloat() / maxCategoryTime.toFloat()).coerceIn(0f, 1f)
                    val animatedFraction by animateFloatAsState(
                        targetValue = targetFraction,
                        animationSpec = tween(durationMillis = 1000),
                        label = "barAnimation"
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.weight(1f)
                    ) {
                        // The Bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(0.6f)
                                .fillMaxHeight(animatedFraction)
                                .background(MaterialTheme.colorScheme.primary, RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        // Category Label
                        Text(
                            text = category,
                            fontSize = 10.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppUsageRow(appData: AppUsageData, totalTimeMs: Long) {
    val percentage = (appData.timeInForegroundMs.toFloat() / totalTimeMs.toFloat())

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // 1. Convert Android Drawable to Compose ImageBitmap!
        val imageBitmap = remember(appData.icon) {
            appData.icon?.toBitmap()?.asImageBitmap()
        }

        if (imageBitmap != null) {
            Image(
                bitmap = imageBitmap,
                contentDescription = appData.appName,
                modifier = Modifier.size(48.dp).clip(CircleShape)
            )
        } else {
            // Fallback if no icon exists
            Box(modifier = Modifier.size(48.dp).background(Color.LightGray, CircleShape))
        }

        Spacer(modifier = Modifier.width(16.dp))

        // 2. App Name and Progress Bar
        Column(modifier = Modifier.weight(1f)) {
            Text(appData.appName, fontWeight = FontWeight.Bold, fontSize = 16.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(appData.category, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)

            Spacer(modifier = Modifier.height(6.dp))

            LinearProgressIndicator(
                progress = { percentage },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(50)),
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primaryContainer
            )
        }

        Spacer(modifier = Modifier.width(16.dp))

        // 3. Formatted Time
        Text(
            text = formatTime(appData.timeInForegroundMs),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun PermissionRequestCard(context: Context, onRefresh: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Filled.Info, "Info", tint = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(modifier = Modifier.height(8.dp))
            Text("Usage Access is required to view your screen time dashboard.", color = MaterialTheme.colorScheme.onErrorContainer, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(16.dp))
            Button(onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) }) {
                Text("Open Settings")
            }
            TextButton(onClick = onRefresh) {
                Text("I've granted permission")
            }
        }
    }
}

// --- UTILITY FUNCTIONS ---

fun formatTime(ms: Long): String {
    val totalMinutes = (ms / (1000 * 60)).toInt()
    val hours = totalMinutes / 60
    val mins = totalMinutes % 60
    return if (hours > 0) "${hours}h ${mins}m" else "${mins}m"
}

fun checkUsageStatsPermission(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
    } else {
        @Suppress("DEPRECATION")
        appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
    }
    return mode == AppOpsManager.MODE_ALLOWED
}