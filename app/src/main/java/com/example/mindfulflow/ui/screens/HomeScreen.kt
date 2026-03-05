package com.example.mindfulflow.ui.screens

import android.app.AppOpsManager
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// 1. Data Model for the real screen time
data class AppUsageInfo(
    val appName: String,
    val packageName: String,
    val timeInForegroundMs: Long
)

@Composable
fun HomeScreen() {
    val context = LocalContext.current

    // State to track if we have permission and what the data is
    var hasPermission by remember { mutableStateOf(checkUsageStatsPermission(context)) }
    var usageStats by remember { mutableStateOf<List<AppUsageInfo>>(emptyList()) }

    // Format today's date dynamically
    val currentDate = SimpleDateFormat("EEEE, MMMM d, yyyy", Locale.getDefault()).format(Date())

    // If we have permission, fetch the data
    LaunchedEffect(hasPermission) {
        if (hasPermission) {
            usageStats = getDailyAppUsage(context)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        // --- GREETING SECTION ---
        Text(
            text = "Welcome back!",
            fontSize = 32.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
        Text(
            text = "Your mindful day at a glance",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = currentDate,
            fontSize = 14.sp,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.secondary
        )

        Spacer(modifier = Modifier.height(24.dp))

        // --- SCREEN TIME SECTION ---
        if (hasPermission) {
            // Display the real data
            if (usageStats.isEmpty()) {
                Text("No screen time data available for today yet.")
            } else {
                Text(
                    text = "Today's Screen Time",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // LazyColumn for a smooth, scrollable list of apps
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(usageStats) { appUsage ->
                        AppUsageRow(appUsage)
                    }
                }
            }
        } else {
            // The user hasn't granted permission yet. Show a friendly prompt.
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Filled.Info, contentDescription = "Info", tint = MaterialTheme.colorScheme.onErrorContainer)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "We need 'Usage Access' permission to calculate your screen time.",
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = {
                            // This opens the deep Android settings page for Usage Access!
                            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        }
                    ) {
                        Text("Grant Permission in Settings")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = { hasPermission = checkUsageStatsPermission(context) }
                    ) {
                        Text("I've granted it (Refresh)")
                    }
                }
            }
        }
    }
}

// 2. UI Component for a single row in the list
@Composable
fun AppUsageRow(appUsage: AppUsageInfo) {
    // Convert milliseconds to minutes and hours
    val totalMinutes = (appUsage.timeInForegroundMs / (1000 * 60)).toInt()
    val hours = totalMinutes / 60
    val mins = totalMinutes % 60

    val timeString = if (hours > 0) "${hours}h ${mins}m" else "${mins}m"

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(12.dp))
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = appUsage.appName,
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = timeString,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )
    }
}

// 3. Helper Logic: Check if permission is granted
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

// 4. Helper Logic: Fetch and process the data
fun getDailyAppUsage(context: Context): List<AppUsageInfo> {
    val usageStatsManager = context.getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager
    val packageManager = context.packageManager

    // Set the time range from Midnight today to Right Now
    val calendar = Calendar.getInstance()
    calendar.set(Calendar.HOUR_OF_DAY, 0)
    calendar.set(Calendar.MINUTE, 0)
    calendar.set(Calendar.SECOND, 0)
    val beginTime = calendar.timeInMillis
    val endTime = System.currentTimeMillis()

    // Query the data
    val stats = usageStatsManager.queryAndAggregateUsageStats(beginTime, endTime)
    val usageList = mutableListOf<AppUsageInfo>()

    stats.forEach { (packageName, usageStats) ->
        // Only care about apps the user actually opened (time > 0)
        if (usageStats.totalTimeInForeground > 0) {
            try {
                // Translate com.android.chrome -> "Chrome"
                val appInfo = packageManager.getApplicationInfo(packageName, 0)
                val appName = packageManager.getApplicationLabel(appInfo).toString()

                usageList.add(
                    AppUsageInfo(
                        appName = appName,
                        packageName = packageName,
                        timeInForegroundMs = usageStats.totalTimeInForeground
                    )
                )
            } catch (e: Exception) {
                // Ignore system processes or uninstalled apps that throw an error
            }
        }
    }

    // Filter out tiny usages (less than 1 minute) to keep the list clean, and sort highest to lowest!
    return usageList
        .filter { it.timeInForegroundMs > 60_000 }
        .sortedByDescending { it.timeInForegroundMs }
}