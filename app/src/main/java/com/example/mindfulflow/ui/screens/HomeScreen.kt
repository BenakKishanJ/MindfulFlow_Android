package com.example.mindfulflow.ui.screens

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.os.Process
import android.os.VibrationEffect
import android.os.Vibrator
import android.provider.Settings
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.example.mindfulflow.repository.AppCategoryRepository
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(viewModel: ScreenTimeViewModel = viewModel()) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val repo = AppCategoryRepository(context, FirebaseFirestore.getInstance())

    // Check for the system permission
    var hasPermission by remember { mutableStateOf(checkUsageStatsPermission(context)) }

    // Collect our ViewModel data
    val usageData by viewModel.usageData.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val selectedTimeSpan by viewModel.selectedTimeSpan.collectAsState()
    
    // Auth State for User ID
    val authViewModel: AuthViewModel = viewModel()
    val authState by authViewModel.authState.collectAsState()
    
    // Categorization State
    var showAllApps by remember { mutableStateOf(false) }
    var selectedAppPackage by remember { mutableStateOf<String?>(null) }
    val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator

    val currentDate = remember { SimpleDateFormat("EEEE, MMMM d", Locale.getDefault()).format(Date()) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        // --- HEADER ---
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Dashboard",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f)
            )
            
            // --- TOGGLE: Show All Apps ---
            Switch(
                checked = showAllApps,
                onCheckedChange = { showAllApps = it },
                modifier = Modifier.padding(end = 8.dp)
            )
            Text("Show All", fontSize = 12.sp)
        }
        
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
            // We need to observe categories to filter properly
            val categories by repo.getAllCategories().collectAsState(initial = emptyMap())
            
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 80.dp) // Leave room for bottom nav bar
            ) {
                items(usageData) { appData ->
                    val category = categories[appData.packageName] ?: AppCategoryRepository.CATEGORY_UTILITY
                    
                    // Filter Logic: Only show if Distraction OR Productivity, OR showAllApps is true
                    if (showAllApps || category != AppCategoryRepository.CATEGORY_UTILITY) {
                        AppCategoryRow(
                            appData = appData,
                            currentCategory = category,
                            isSelected = selectedAppPackage == appData.packageName,
                            onLongPress = {
                                selectedAppPackage = appData.packageName
                                // Haptic feedback
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                    vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
                                } else {
                                    vibrator.vibrate(50)
                                }
                            },
                            onCategorySelected = { newCategory ->
                                coroutineScope.launch {
                                    val userId = (authState as? AuthState.Authenticated)?.userId
                                    if (userId != null) {
                                        repo.updateCategory(userId, appData.packageName, newCategory)
                                    }
                                    selectedAppPackage = null
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AppCategoryRow(
    appData: AppUsageData,
    currentCategory: String,
    isSelected: Boolean,
    onLongPress: () -> Unit,
    onCategorySelected: (String) -> Unit
) {
    val bgColor = when (currentCategory) {
        AppCategoryRepository.CATEGORY_DISTRACTION -> Color(0xFFFFEBEE) // Light Red
        AppCategoryRepository.CATEGORY_PRODUCTIVITY -> Color(0xFFE3F2FD) // Light Blue
        else -> MaterialTheme.colorScheme.surface
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (isSelected) Color.Gray.copy(alpha = 0.2f) else bgColor, RoundedCornerShape(16.dp))
            .combinedClickable(
                onLongClick = onLongPress,
                onClick = {} // No click action yet
            )
            .padding(12.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            // App Icon
            val imageBitmap = remember(appData.icon) { appData.icon?.toBitmap()?.asImageBitmap() }
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp).clip(CircleShape)
                )
            } else {
                Box(modifier = Modifier.size(48.dp).background(Color.LightGray, CircleShape))
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(appData.appName, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(currentCategory, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }

            Text(
                text = formatTime(appData.timeInForegroundMs),
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        // Categorization Menu (Visible only on selection)
        if (isSelected) {
            Row(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = { onCategorySelected(AppCategoryRepository.CATEGORY_DISTRACTION) },
                    modifier = Modifier.background(Color.Red.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Games, "Distraction", tint = Color.Red)
                }
                IconButton(
                    onClick = { onCategorySelected(AppCategoryRepository.CATEGORY_PRODUCTIVITY) },
                    modifier = Modifier.background(Color.Blue.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Work, "Productivity", tint = Color.Blue)
                }
                IconButton(
                    onClick = { onCategorySelected(AppCategoryRepository.CATEGORY_UTILITY) }, // "Ignore" / Reset
                    modifier = Modifier.background(Color.Gray.copy(alpha = 0.2f), CircleShape)
                ) {
                    Icon(Icons.Default.Close, "Ignore", tint = Color.Gray)
                }
            }
        }
    }
}

// --- UI COMPONENTS (Kept from previous version) ---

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