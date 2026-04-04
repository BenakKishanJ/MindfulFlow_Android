package com.example.mindfulflow.ui.screens

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindfulflow.repository.AppCategoryRepository
import com.example.mindfulflow.ui.theme.*

// --- Installed App Data ---
data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val category: String,
    val confidence: Float // 0.0-1.0, low confidence = needs review
)

// --- Main Onboarding Screen ---
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel = viewModel(),
    onComplete: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val pagerState = rememberPagerState(pageCount = { 4 })
    val context = LocalContext.current

    // Sync pager state with ViewModel
    LaunchedEffect(state.currentPage) {
        val pageIndex = when (state.currentPage) {
            is OnboardingPage.Welcome -> 0
            is OnboardingPage.Permissions -> 1
            is OnboardingPage.Thresholds -> 2
            is OnboardingPage.CategorizationReview -> 3
            is OnboardingPage.Complete -> 3
        }
        if (pagerState.currentPage != pageIndex) {
            pagerState.animateScrollToPage(pageIndex)
        }
    }

    // Handle completion
    LaunchedEffect(state.currentPage) {
        if (state.currentPage is OnboardingPage.Complete) {
            onComplete()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = false // Force button navigation
        ) { page ->
            when (page) {
                0 -> WelcomePage(
                    onNext = { viewModel.nextPage() }
                )
                1 -> PermissionsPage(
                    permissionState = state.permissionState,
                    onGrantPermission = { viewModel.grantPermission(it) },
                    onSkipPermission = { viewModel.skipPermission(it) },
                    onNext = { viewModel.nextPage() },
                    onPrevious = { viewModel.previousPage() }
                )
                2 -> ThresholdsPage(
                    state = state,
                    onSavePreset = { viewModel.saveThresholdPreset(it) },
                    onSaveCustom = { d, t -> viewModel.saveCustomThresholds(d, t) },
                    onSaveQuietHours = { s, e -> viewModel.saveQuietHours(s, e) },
                    onToggleCustomize = { viewModel.toggleCustomize() },
                    onNext = { viewModel.nextPage() },
                    onPrevious = { viewModel.previousPage() }
                )
                3 -> CategorizationReviewPage(
                    viewModel = viewModel,
                    onNext = { viewModel.nextPage() },
                    onPrevious = { viewModel.previousPage() },
                    onCategoryChange = { packageName, newCategory ->
                        viewModel.updateAppCategory(packageName, newCategory)
                    }
                )
            }
        }

        // Page indicator dots
        Spacer(modifier = Modifier.height(16.dp))
        PageIndicator(
            currentPage = pagerState.currentPage,
            pageCount = 4,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(modifier = Modifier.height(24.dp))
    }
}

// --- Page 1: Welcome ---
@Composable
fun WelcomePage(onNext: () -> Unit) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Mascot placeholder (cat stays as temporary placeholder)
        Icon(
            imageVector = Icons.Default.Pets,
            contentDescription = null,
            modifier = Modifier.size(80.dp),
            tint = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Build healthier phone habits",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "MindfulFlow helps you understand your phone usage, protect your eyes, and build better habits — all with gentle guidance, not punishment.",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Benefit cards
        BenefitCard(
            icon = Icons.Default.Timer,
            title = "Track screen time",
            description = "See exactly where your time goes with per-app tracking"
        )

        Spacer(modifier = Modifier.height(12.dp))

        BenefitCard(
            icon = Icons.Default.Visibility,
            title = "Protect your eyes",
            description = "Monitor blink rate and get reminders to take eye breaks"
        )

        Spacer(modifier = Modifier.height(12.dp))

        BenefitCard(
            icon = Icons.Default.SmartToy,
            title = "Get personalized coaching",
            description = "AI-powered insights tailored to your usage patterns"
        )

        Spacer(modifier = Modifier.height(12.dp))

        BenefitCard(
            icon = Icons.Default.Accessibility,
            title = "Monitor your posture",
            description = "Get gentle reminders when you're slouching — protect your neck and spine"
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Privacy note
        Text(
            text = "Your data stays on your device. Posture analysis runs locally using your front camera.",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onNext,
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
        ) {
            Text("Get Started", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
fun BenefitCard(icon: ImageVector, title: String, description: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(32.dp),
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text(description, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

// --- Page 2: Permissions ---
@Composable
fun PermissionsPage(
    permissionState: PermissionState,
    onGrantPermission: (String) -> Unit,
    onSkipPermission: (String) -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Let's set things up",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "We need a few permissions to work. You can revoke any permission at any time from your device settings.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Progress indicator
        Text(
            text = "${permissionState.currentStep + 1}/3 permissions",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Permission 1: Usage Stats
        PermissionStep(
            icon = Icons.Default.Phone,
            title = "Usage Access",
            description = "Lets us track which apps you use and for how long — the core of MindfulFlow.",
            isGranted = permissionState.usageStatsGranted,
            isSkipped = permissionState.usageStatsSkipped,
            isActive = permissionState.currentStep == 0,
            onGrant = {
                onGrantPermission("usage_stats")
                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            },
            onSkip = { onSkipPermission("usage_stats") }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Permission 2: Camera
        val cameraLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
            onResult = { granted ->
                if (granted) onGrantPermission("camera")
                else onSkipPermission("camera")
            }
        )

        PermissionStep(
            icon = Icons.Default.CameraAlt,
            title = "Camera",
            description = "Used for blink rate analysis and posture monitoring. No photos or videos are saved — all analysis runs locally.",
            isGranted = permissionState.cameraGranted,
            isSkipped = permissionState.cameraSkipped,
            isActive = permissionState.currentStep == 1,
            onGrant = {
                cameraLauncher.launch(Manifest.permission.CAMERA)
            },
            onSkip = { onSkipPermission("camera") },
            enabled = permissionState.currentStep >= 1
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Permission 3: Overlay
        PermissionStep(
            icon = Icons.Default.PanTool,
            title = "Display Over Other Apps",
            description = "Shows a small bubble with your screen time and eye health status while you use your phone.",
            isGranted = permissionState.overlayGranted,
            isSkipped = permissionState.overlaySkipped,
            isActive = permissionState.currentStep == 2,
            onGrant = {
                onGrantPermission("overlay")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                        Uri.fromParts("package", context.packageName, null))
                    context.startActivity(intent)
                }
            },
            onSkip = { onSkipPermission("overlay") },
            enabled = permissionState.currentStep >= 2
        )

        // Posture monitoring info card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(
                containerColor = WillowGreen.copy(alpha = 0.15f)
            ),
            elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.Accessibility,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = WillowGreen
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        "Posture monitoring",
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 16.sp
                    )
                    Text(
                        "After setup, you'll calibrate your normal viewing angle. We'll gently nudge you when you slouch.",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Spacer(modifier = Modifier.weight(1f))

        // Navigation buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onPrevious,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Back")
            }

            Button(
                onClick = onNext,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                enabled = permissionState.allHandled
            ) {
                Text("Continue")
            }
        }
    }
}

@Composable
fun PermissionStep(
    icon: ImageVector,
    title: String,
    description: String,
    isGranted: Boolean,
    isSkipped: Boolean,
    isActive: Boolean,
    onGrant: () -> Unit,
    onSkip: () -> Unit,
    enabled: Boolean = true
) {
    val bgColor = when {
        isGranted -> WillowGreen.copy(alpha = 0.15f)
        isSkipped -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        isActive -> MaterialTheme.colorScheme.surface
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isActive) 2.dp else 0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (isGranted) Icons.Default.CheckCircle else icon,
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                    tint = if (isGranted) WillowGreen else MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Text(description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }

            if (isActive && !isGranted && !isSkipped) {
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = onGrant,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        enabled = enabled
                    ) {
                        Text("Grant", fontSize = 14.sp)
                    }
                    TextButton(
                        onClick = onSkip,
                        shape = RoundedCornerShape(12.dp),
                        enabled = enabled
                    ) {
                        Text("Skip for now", fontSize = 14.sp)
                    }
                }
            } else if (isGranted) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("✓ Granted", fontSize = 12.sp, color = WillowGreen, fontWeight = FontWeight.Medium)
            } else if (isSkipped) {
                Spacer(modifier = Modifier.height(4.dp))
                Text("Skipped — reduced features", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f))
            }
        }
    }
}

// --- Page 3: Thresholds ---
@Composable
fun ThresholdsPage(
    state: OnboardingState,
    onSavePreset: (String) -> Unit,
    onSaveCustom: (Int, Int) -> Unit,
    onSaveQuietHours: (Int, Int) -> Unit,
    onToggleCustomize: () -> Unit,
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    var distractionMinutes by remember { mutableIntStateOf(30) }
    var totalMinutes by remember { mutableIntStateOf(180) }
    var quietStart by remember { mutableIntStateOf(state.quietHoursStart) }
    var quietEnd by remember { mutableIntStateOf(state.quietHoursEnd) }
    var quietHoursEnabled by remember { mutableStateOf(true) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Set your alert thresholds",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Choose how often you'd like to be nudged. Your usage data is processed locally and never leaves your device.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Preset selector
        Text("Quick presets", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
        Spacer(modifier = Modifier.height(12.dp))

        val presets = listOf(
            Triple(AppCategoryRepository.PRESET_STRICT, "Strict", "15m social, 2h total"),
            Triple(AppCategoryRepository.PRESET_MODERATE, "Moderate", "30m social, 3h total"),
            Triple(AppCategoryRepository.PRESET_RELAXED, "Relaxed", "60m social, 5h total")
        )

        presets.forEach { (key, label, desc) ->
            val isSelected = state.selectedPreset == key && !state.isCustomizing
            PresetCard(
                label = label,
                description = desc,
                isSelected = isSelected,
                onClick = { onSavePreset(key) }
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        // Customize toggle
        TextButton(onClick = onToggleCustomize, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text(if (state.isCustomizing) "Use presets instead" else "Customize")
        }

        if (state.isCustomizing) {
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Custom thresholds", fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = distractionMinutes.toString(),
                        onValueChange = { distractionMinutes = it.toIntOrNull() ?: 0 },
                        label = { Text("Distraction app limit (minutes)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    OutlinedTextField(
                        value = totalMinutes.toString(),
                        onValueChange = { totalMinutes = it.toIntOrNull() ?: 0 },
                        label = { Text("Total daily limit (minutes)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Button(
                        onClick = { onSaveCustom(distractionMinutes, totalMinutes) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save Custom Thresholds")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Quiet hours
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Quiet hours", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                    Switch(
                        checked = quietHoursEnabled,
                        onCheckedChange = { quietHoursEnabled = it }
                    )
                }

                if (quietHoursEnabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedTextField(
                            value = quietStart.toString(),
                            onValueChange = { quietStart = it.toIntOrNull()?.coerceIn(0, 23) ?: 0 },
                            label = { Text("Start (hour)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                        Text("to", fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        OutlinedTextField(
                            value = quietEnd.toString(),
                            onValueChange = { quietEnd = it.toIntOrNull()?.coerceIn(0, 23) ?: 0 },
                            label = { Text("End (hour)") },
                            modifier = Modifier.weight(1f),
                            singleLine = true
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { onSaveQuietHours(quietStart, quietEnd) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Save Quiet Hours")
                    }
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        // Navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onPrevious,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Back")
            }
            Button(
                onClick = onNext,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Continue")
            }
        }
    }
}

@Composable
fun PresetCard(label: String, description: String, isSelected: Boolean, onClick: () -> Unit) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else Color.Transparent,
        label = "presetBorder"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 2.dp else 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .border(1.5.dp, borderColor, RoundedCornerShape(12.dp))
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(label, fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
                Text(description, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            RadioButton(
                selected = isSelected,
                onClick = onClick
            )
        }
    }
}

// --- Page 4: Categorization Review ---
@Composable
fun CategorizationReviewPage(
    viewModel: OnboardingViewModel,
    onNext: () -> Unit,
    onPrevious: () -> Unit,
    onCategoryChange: (String, String) -> Unit
) {
    val context = LocalContext.current
    val isCategorizing by viewModel.isCategorizing.collectAsState()
    val categorizedApps by viewModel.categorizedApps.collectAsState()
    var selectedApp by remember { mutableStateOf<String?>(null) }

    // Trigger AI categorization when the page is first shown
    LaunchedEffect(Unit) {
        viewModel.categorizeAppsWithAI(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Review your apps",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "We've categorized your apps. Tap any app to change its category if needed.",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (isCategorizing) {
            // Loading state while AI categorizes apps
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Analyzing your apps...",
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                items(categorizedApps) { app ->
                    AppCategoryReviewRow(
                        app = app,
                        isSelected = selectedApp == app.packageName,
                        onSelect = { selectedApp = if (selectedApp == app.packageName) null else app.packageName },
                        onCategoryChange = onCategoryChange
                    )
                }
            }
        }

        // Navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onPrevious,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Back")
            }
            Button(
                onClick = onNext,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Finish Setup")
            }
        }
    }
}

@Composable
fun AppCategoryReviewRow(
    app: InstalledAppInfo,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onCategoryChange: (String, String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.08f)
            else MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(app.appName, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                    if (app.confidence < 0.7f) {
                        Text(
                            text = "Review suggested",
                            fontSize = 11.sp,
                            color = DistractionRed,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
                IconButton(onClick = onSelect) {
                    Icon(Icons.Default.Edit, "Change category", tint = MaterialTheme.colorScheme.primary)
                }
            }

            if (isSelected) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryChip(
                        label = "Distraction",
                        color = DistractionRed,
                        isSelected = app.category == AppCategoryRepository.CATEGORY_DISTRACTION,
                        onClick = { onCategoryChange(app.packageName, AppCategoryRepository.CATEGORY_DISTRACTION) }
                    )
                    CategoryChip(
                        label = "Productivity",
                        color = Cerulean,
                        isSelected = app.category == AppCategoryRepository.CATEGORY_PRODUCTIVITY,
                        onClick = { onCategoryChange(app.packageName, AppCategoryRepository.CATEGORY_PRODUCTIVITY) }
                    )
                    CategoryChip(
                        label = "Utility",
                        color = WillowGreen,
                        isSelected = app.category == AppCategoryRepository.CATEGORY_UTILITY,
                        onClick = { onCategoryChange(app.packageName, AppCategoryRepository.CATEGORY_UTILITY) }
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryChip(label: String, color: Color, isSelected: Boolean, onClick: () -> Unit) {
    val bgColor = if (isSelected) color.copy(alpha = 0.2f) else color.copy(alpha = 0.08f)
    val textColor = if (isSelected) color else color.copy(alpha = 0.6f)

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(bgColor)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal,
            color = textColor
        )
    }
}

// --- Page Indicator ---
@Composable
fun PageIndicator(currentPage: Int, pageCount: Int, modifier: Modifier = Modifier) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        repeat(pageCount) { index ->
            Box(
                modifier = Modifier
                    .size(if (index == currentPage) 10.dp else 8.dp)
                    .background(
                        color = if (index == currentPage) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.3f),
                        shape = CircleShape
                    )
            )
        }
    }
}

// --- Helper: Get installed apps ---
fun getInstalledAppsInfo(context: Context): List<InstalledAppInfo> {
    val packageManager = context.packageManager
    val apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)

    return apps
        .filter { appInfo ->
            // Only show apps with launcher icons (user-facing apps)
            packageManager.getLaunchIntentForPackage(appInfo.packageName) != null
        }
        .map { appInfo ->
            val appName = packageManager.getApplicationLabel(appInfo).toString()
            // Default category — AI categorization will override these
            val category = AppCategoryRepository.CATEGORY_UTILITY

            InstalledAppInfo(
                packageName = appInfo.packageName,
                appName = appName,
                category = category,
                confidence = 0.5f
            )
        }
        .sortedBy { it.appName.lowercase() }
        .take(30) // Limit for performance during onboarding
}
