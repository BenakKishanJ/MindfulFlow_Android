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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.PhoneAndroid
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindfulflow.R
import com.example.mindfulflow.repository.AppCategoryRepository
import com.example.mindfulflow.ui.theme.*

// ── Font families & V2 Helpers ────────────────────────────────────────────────
private val BricolageGrotesqueEB = FontFamily(Font(R.font.bricolage_grotesque_extrabold, FontWeight.ExtraBold))
private val DMSansBold = FontFamily(Font(R.font.dm_sans_bold, FontWeight.Bold))
private val DMSansRegular = FontFamily(Font(R.font.dm_sans_regular, FontWeight.Normal))
private val JBMonoMedium = FontFamily(Font(R.font.jetbrains_mono_medium, FontWeight.Medium))
private val JBMonoRegular = FontFamily(Font(R.font.jetbrains_mono_regular, FontWeight.Normal))

// Safe local darken function to avoid conflict with HomeScreen's extension
private fun Color.v2Darken(factor: Float = 0.85f): Color {
    return Color(red = this.red * factor, green = this.green * factor, blue = this.blue * factor, alpha = this.alpha)
}

// --- Installed App Data ---
data class InstalledAppInfo(
    val packageName: String,
    val appName: String,
    val category: String,
    val confidence: Float
)

// --- Main Onboarding Screen ---
@Composable
fun OnboardingScreen(
    viewModel: OnboardingViewModel = viewModel(),
    onComplete: () -> Unit = {}
) {
    val state by viewModel.state.collectAsState()
    val pagerState = rememberPagerState(pageCount = { 5 })

    // Sync pager state with ViewModel
    LaunchedEffect(state.currentPage) {
        val pageIndex = when (state.currentPage) {
            is OnboardingPage.Welcome -> 0
            is OnboardingPage.Permissions -> 1
            is OnboardingPage.Thresholds -> 2
            is OnboardingPage.CategorizationReview -> 3
            is OnboardingPage.Posture -> 4
            is OnboardingPage.Complete -> 4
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
            .background(MaterialTheme.colorScheme.surface)
    ) {
        HorizontalPager(
            state = pagerState,
            userScrollEnabled = false,
            modifier = Modifier.weight(1f)
        ) { page ->
            when (page) {
                0 -> WelcomePage(onNext = { viewModel.nextPage() })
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
                4 -> PostureOnboardingPage(
                    onNext = { viewModel.nextPage() },
                    onPrevious = { viewModel.previousPage() }
                )
            }
        }

        // Page indicator dots
        PageIndicator(
            currentPage = pagerState.currentPage,
            pageCount = 5,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 32.dp, top = 8.dp)
        )
    }
}

// ── V2 2-Section Parallax Layout ──────────────────────────────────────────────
@Composable
fun V2OnboardingLayout(
    imageRes: Int,
    content: @Composable ColumnScope.() -> Unit
) {
    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val headerHeight = screenHeight * 0.4f
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface) 
    ) {
        // Background Layer (Fixed Header)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
                .background(Color.White), // White background to pad out the image width perfectly
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = null,
                contentScale = ContentScale.Fit, // Fits height, pads width automatically
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp) // Keep the image slightly padded from the hard edges
            )
        }

        // Foreground Layer (Scrollable Bottom Sheet)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            Spacer(modifier = Modifier.height(headerHeight - 40.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .defaultMinSize(minHeight = screenHeight - headerHeight + 40.dp)
                    .background(
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
                    )
                    .padding(horizontal = 24.dp, vertical = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                content()
            }
        }
    }
}


// --- Page 1: Welcome ---
@Composable
fun WelcomePage(onNext: () -> Unit) {
    V2OnboardingLayout(imageRes = R.drawable.illust_onboarding_welcome) {
        Text(
            text = "Build healthier phone habits",
            fontFamily = BricolageGrotesqueEB,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "MindfulFlow helps you understand your phone usage, protect your eyes, and build better habits — all with gentle guidance.",
            fontFamily = DMSansRegular,
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        // V2 Hollow-style benefit cards
        V2FeatureCard(Icons.Default.Timer, LavenderAccent, "Track screen time", "See exactly where your time goes")
        Spacer(modifier = Modifier.height(12.dp))
        V2FeatureCard(Icons.Default.Visibility, LightBlueAccent, "Protect your eyes", "Monitor blink rate and get eye break reminders")
        Spacer(modifier = Modifier.height(12.dp))
        V2FeatureCard(Icons.Default.SmartToy, LavenderAccent, "Personalized coaching", "AI-powered insights tailored to your patterns")
        Spacer(modifier = Modifier.height(12.dp))
        V2FeatureCard(Icons.Default.Accessibility, LimeAccent, "Monitor your posture", "Gentle reminders when you're slouching")

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Your data stays on your device. Posture analysis runs locally.",
            fontFamily = DMSansRegular,
            fontSize = 12.sp,
            color = Color.White.copy(alpha = 0.5f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick = onNext,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
                .border(2.dp, LavenderAccent.v2Darken(), CircleShape),
            shape = CircleShape,
            colors = ButtonDefaults.buttonColors(
                containerColor = LavenderAccent,
                contentColor = Color(0xFF191C1A)
            ),
            elevation = ButtonDefaults.buttonElevation(0.dp)
        ) {
            Text("Get Started", fontFamily = DMSansBold, fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(80.dp)) // Clearance for PageIndicator
    }
}

@Composable
fun V2FeatureCard(icon: ImageVector, accentColor: Color, title: String, subtitle: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, accentColor.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.03f)),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(accentColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, modifier = Modifier.size(20.dp), tint = accentColor)
            }
            Column {
                Text(title, fontFamily = DMSansBold, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                Text(subtitle, fontFamily = DMSansRegular, fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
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

    V2OnboardingLayout(imageRes = R.drawable.illust_onboarding_permissions) {
        Text(
            text = "Let's set things up",
            fontFamily = BricolageGrotesqueEB,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "We need a few permissions to work. You can revoke any permission at any time.",
            fontFamily = DMSansRegular,
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "${permissionState.currentStep + 1}/3 permissions",
            fontFamily = JBMonoMedium,
            fontSize = 13.sp,
            color = LavenderAccent,
            fontWeight = FontWeight.Medium
        )

        Spacer(modifier = Modifier.height(16.dp))

        PermissionStepBento(
            icon = Icons.Default.Phone,
            title = "Usage Access",
            description = "Track which apps you use and for how long.",
            isGranted = permissionState.usageStatsGranted,
            isSkipped = permissionState.usageStatsSkipped,
            isActive = permissionState.currentStep == 0,
            onGrant = {
                onGrantPermission("usage_stats")
                context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
            },
            onSkip = { onSkipPermission("usage_stats") }
        )

        Spacer(modifier = Modifier.height(12.dp))

        val cameraLauncher = rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
            onResult = { granted ->
                if (granted) onGrantPermission("camera")
                else onSkipPermission("camera")
            }
        )

        PermissionStepBento(
            icon = Icons.Default.CameraAlt,
            title = "Camera",
            description = "Blink rate analysis and posture monitoring. No photos saved.",
            isGranted = permissionState.cameraGranted,
            isSkipped = permissionState.cameraSkipped,
            isActive = permissionState.currentStep == 1,
            onGrant = { cameraLauncher.launch(Manifest.permission.CAMERA) },
            onSkip = { onSkipPermission("camera") },
            enabled = permissionState.currentStep >= 1
        )

        Spacer(modifier = Modifier.height(12.dp))

        PermissionStepBento(
            icon = Icons.Default.PanTool,
            title = "Display Over Apps",
            description = "Shows a bubble with your screen time and eye health status.",
            isGranted = permissionState.overlayGranted,
            isSkipped = permissionState.overlaySkipped,
            isActive = permissionState.currentStep == 2,
            onGrant = {
                onGrantPermission("overlay")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, Uri.fromParts("package", context.packageName, null))
                    context.startActivity(intent)
                }
            },
            onSkip = { onSkipPermission("overlay") },
            enabled = permissionState.currentStep >= 2
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Navigation buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onPrevious,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
            ) {
                Text("Back", fontFamily = DMSansBold)
            }

            Button(
                onClick = onNext,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = LavenderAccent,
                    contentColor = Color(0xFF191C1A)
                ),
                enabled = permissionState.allHandled
            ) {
                Text("Continue", fontFamily = DMSansBold, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(80.dp)) // Clearance for PageIndicator
    }
}

@Composable
fun PermissionStepBento(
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
    val accentColor = if (isGranted) LimeAccent else LavenderAccent
    val bgColor = when {
        isGranted -> LimeAccent.copy(alpha = 0.05f)
        isActive -> LavenderAccent.copy(alpha = 0.08f)
        else -> Color.White.copy(alpha = 0.02f)
    }
    val borderColor = when {
        isGranted -> LimeAccent.copy(alpha = 0.4f)
        isActive -> LavenderAccent.copy(alpha = 0.5f)
        else -> Color.White.copy(alpha = 0.1f)
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, borderColor, RoundedCornerShape(20.dp)),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(if (isActive || isGranted) accentColor.copy(alpha = 0.15f) else Color.White.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isGranted) Icons.Default.CheckCircle else icon,
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                        tint = if (isActive || isGranted) accentColor else Color.White.copy(alpha = 0.4f)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(title, fontFamily = DMSansBold, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    Text(description, fontFamily = DMSansRegular, fontSize = 12.sp, color = Color.White.copy(alpha = 0.6f))
                }
            }

            if (isActive && !isGranted && !isSkipped) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onGrant,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = LavenderAccent,
                            contentColor = Color(0xFF191C1A)
                        ),
                        enabled = enabled
                    ) {
                        Text("Grant", fontFamily = DMSansBold, fontSize = 14.sp)
                    }
                    OutlinedButton(
                        onClick = onSkip,
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f)),
                        enabled = enabled
                    ) {
                        Text("Skip", fontFamily = DMSansBold, fontSize = 14.sp)
                    }
                }
            } else if (isGranted) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("✓ Granted", fontFamily = DMSansBold, fontSize = 13.sp, color = LimeAccent, modifier = Modifier.padding(start = 56.dp))
            } else if (isSkipped) {
                Spacer(modifier = Modifier.height(12.dp))
                Text("Skipped — reduced features", fontFamily = DMSansRegular, fontSize = 13.sp, color = Color.White.copy(alpha = 0.5f), modifier = Modifier.padding(start = 56.dp))
            }
        }
    }
}

// --- Page 3: Thresholds (No Image, keeps its original full screen design) ---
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
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Text(
            text = "Set your limits",
            fontFamily = BricolageGrotesqueEB,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Choose how often you'd like to be nudged. Your usage data is processed locally and never leaves your device.",
            fontFamily = DMSansRegular,
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f),
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text("Quick presets", fontFamily = DMSansBold, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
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
            Spacer(modifier = Modifier.height(12.dp))
        }

        TextButton(
            onClick = onToggleCustomize,
            modifier = Modifier.align(Alignment.CenterHorizontally),
            colors = ButtonDefaults.textButtonColors(contentColor = LavenderAccent)
        ) {
            Text(if (state.isCustomizing) "Use presets instead" else "Customize", fontFamily = DMSansBold)
        }

        if (state.isCustomizing) {
            Spacer(modifier = Modifier.height(8.dp))

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, LavenderAccent.copy(alpha = 0.4f), RoundedCornerShape(20.dp)),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text("Custom thresholds", fontFamily = DMSansBold, fontWeight = FontWeight.Bold, color = Color.White)
                    Spacer(modifier = Modifier.height(16.dp))

                    V2OnboardingTextField(
                        value = distractionMinutes.toString(),
                        onValueChange = { distractionMinutes = it.toIntOrNull() ?: 0 },
                        label = "Distraction limit (min)",
                        keyboardType = KeyboardType.Number
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    V2OnboardingTextField(
                        value = totalMinutes.toString(),
                        onValueChange = { totalMinutes = it.toIntOrNull() ?: 0 },
                        label = "Total limit (min)",
                        keyboardType = KeyboardType.Number
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Button(
                        onClick = { onSaveCustom(distractionMinutes, totalMinutes) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = LavenderAccent, contentColor = Color(0xFF191C1A))
                    ) {
                        Text("Save Custom", fontFamily = DMSansBold)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onPrevious,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
            ) {
                Text("Back", fontFamily = DMSansBold)
            }
            Button(
                onClick = onNext,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LavenderAccent, contentColor = Color(0xFF191C1A))
            ) {
                Text("Continue", fontFamily = DMSansBold, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(80.dp)) // Clearance for PageIndicator
    }
}

@Composable
fun PresetCard(label: String, description: String, isSelected: Boolean, onClick: () -> Unit) {
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) LavenderAccent else Color.White.copy(alpha = 0.15f),
        label = "presetBorder"
    )
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) LavenderAccent.copy(alpha = 0.1f) else Color.Transparent,
        label = "presetBg"
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(if (isSelected) 2.dp else 1.dp, borderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(label, fontFamily = DMSansBold, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                Text(description, fontFamily = DMSansRegular, fontSize = 13.sp, color = Color.White.copy(alpha = 0.6f))
            }
            RadioButton(
                selected = isSelected,
                onClick = onClick,
                colors = RadioButtonDefaults.colors(
                    selectedColor = LavenderAccent,
                    unselectedColor = Color.White.copy(alpha = 0.4f)
                )
            )
        }
    }
}

// --- Page 4: Categorization Review (No Image, keeps full screen LazyColumn design) ---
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

    LaunchedEffect(Unit) {
        viewModel.categorizeAppsWithAI(context)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 32.dp)
    ) {
        Text(
            text = "Review your apps",
            fontFamily = BricolageGrotesqueEB,
            fontSize = 28.sp,
            fontWeight = FontWeight.ExtraBold,
            color = Color.White
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "We've categorized your apps. Tap any app to change its category if needed.",
            fontFamily = DMSansRegular,
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f)
        )

        Spacer(modifier = Modifier.height(24.dp))

        if (isCategorizing) {
            Box(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(color = LavenderAccent)
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(
                        text = "Analyzing your apps...",
                        fontFamily = DMSansRegular,
                        fontSize = 16.sp,
                        color = Color.White.copy(alpha = 0.6f)
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp),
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

        Spacer(modifier = Modifier.height(16.dp))

        // Navigation
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onPrevious,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
            ) {
                Text("Back", fontFamily = DMSansBold)
            }
            Button(
                onClick = onNext,
                modifier = Modifier.weight(1f).height(52.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LavenderAccent, contentColor = Color(0xFF191C1A))
            ) {
                Text("Continue", fontFamily = DMSansBold, fontWeight = FontWeight.Bold)
            }
        }
        Spacer(modifier = Modifier.height(80.dp)) // Clearance for PageIndicator
    }
}

@Composable
fun AppCategoryReviewRow(
    app: InstalledAppInfo,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onCategoryChange: (String, String) -> Unit
) {
    // Reusing Screen Time Screen colored icons
    val categoryColor = when (app.category) {
        AppCategoryRepository.CATEGORY_DISTRACTION -> DistractionRed
        AppCategoryRepository.CATEGORY_PRODUCTIVITY -> LightBlueAccent
        else -> LimeAccent
    }
    val categoryIcon = when (app.category) {
        AppCategoryRepository.CATEGORY_DISTRACTION -> Icons.Filled.Games
        AppCategoryRepository.CATEGORY_PRODUCTIVITY -> Icons.Filled.Work
        else -> Icons.Outlined.PhoneAndroid
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, if (isSelected) LavenderAccent.copy(alpha = 0.5f) else Color.White.copy(alpha = 0.1f), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) LavenderAccent.copy(alpha = 0.05f) else Color.White.copy(alpha = 0.02f)
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Colored Icon Box
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(categoryColor.copy(alpha = 0.15f)),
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
                    Text(app.appName, fontFamily = DMSansBold, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = Color.White)
                    Text(app.category, fontFamily = DMSansRegular, fontSize = 12.sp, color = categoryColor)
                    
                    if (app.confidence < 0.7f) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Review suggested",
                            fontFamily = DMSansRegular,
                            fontSize = 11.sp,
                            color = DistractionRed
                        )
                    }
                }
                IconButton(
                    onClick = onSelect,
                    modifier = Modifier.background(Color.White.copy(alpha = 0.05f), CircleShape)
                ) {
                    Icon(Icons.Default.Edit, "Change category", tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
                }
            }

            if (isSelected) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CategoryChip("Distraction", DistractionRed, app.category == AppCategoryRepository.CATEGORY_DISTRACTION) {
                        onCategoryChange(app.packageName, AppCategoryRepository.CATEGORY_DISTRACTION)
                    }
                    CategoryChip("Productive", LightBlueAccent, app.category == AppCategoryRepository.CATEGORY_PRODUCTIVITY) {
                        onCategoryChange(app.packageName, AppCategoryRepository.CATEGORY_PRODUCTIVITY)
                    }
                    CategoryChip("Utility", LimeAccent, app.category == AppCategoryRepository.CATEGORY_UTILITY) {
                        onCategoryChange(app.packageName, AppCategoryRepository.CATEGORY_UTILITY)
                    }
                }
            }
        }
    }
}

@Composable
fun CategoryChip(label: String, color: Color, isSelected: Boolean, onClick: () -> Unit) {
    val bgColor = if (isSelected) color.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.05f)
    val textColor = if (isSelected) color else Color.White.copy(alpha = 0.6f)
    val borderColor = if (isSelected) color.copy(alpha = 0.5f) else Color.Transparent

    Surface(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(12.dp))
            .clickable { onClick() },
        color = Color.Transparent,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            fontFamily = DMSansBold,
            fontSize = 12.sp,
            color = textColor
        )
    }
}

// --- Page 5: Posture ---
@Composable
fun PostureOnboardingPage(
    onNext: () -> Unit,
    onPrevious: () -> Unit
) {
    V2OnboardingLayout(imageRes = R.drawable.illust_onboarding_posture) {
        Text(
            text = "Posture monitoring",
            fontFamily = BricolageGrotesqueEB,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            color = Color.White,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "MindfulFlow gently monitors your posture and reminds you when you slouch — protecting your neck and spine.",
            fontFamily = DMSansRegular,
            fontSize = 14.sp,
            color = Color.White.copy(alpha = 0.7f),
            textAlign = TextAlign.Center,
            lineHeight = 20.sp
        )

        Spacer(modifier = Modifier.height(32.dp))

        V2FeatureCard(Icons.Default.Tune, LightBlueAccent, "Quick calibration", "Hold your phone normally for 5 seconds to set your baseline")
        Spacer(modifier = Modifier.height(12.dp))
        V2FeatureCard(Icons.Default.Notifications, LavenderAccent, "Gentle reminders", "Get nudged when you slouch — not punished, just reminded")
        Spacer(modifier = Modifier.height(12.dp))
        V2FeatureCard(Icons.Default.TrendingUp, LimeAccent, "Track your progress", "See your posture score improve over time with charts")
        Spacer(modifier = Modifier.height(12.dp))
        V2FeatureCard(Icons.Default.Lock, LightBlueAccent, "Privacy first", "Posture data stays on your device — never shared or uploaded")

        Spacer(modifier = Modifier.height(32.dp))

        // Navigation buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedButton(
                onClick = onPrevious,
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.3f))
            ) {
                Text("Back", fontFamily = DMSansBold, fontSize = 15.sp)
            }
            Button(
                onClick = onNext,
                modifier = Modifier.weight(1f).height(56.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = LavenderAccent, contentColor = Color(0xFF191C1A))
            ) {
                Text("Finish Setup", fontFamily = DMSansBold, fontWeight = FontWeight.Bold, fontSize = 15.sp)
            }
        }
        Spacer(modifier = Modifier.height(80.dp)) // Clearance for PageIndicator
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
                        color = if (index == currentPage) LavenderAccent else Color.White.copy(alpha = 0.2f),
                        shape = CircleShape
                    )
            )
        }
    }
}

// --- V2 Text Field Helper ---
@Composable
fun V2OnboardingTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontFamily = DMSansRegular, fontSize = 13.sp) },
        modifier = Modifier.fillMaxWidth(),
        textStyle = LocalTextStyle.current.copy(
            fontFamily = JBMonoMedium,
            fontSize = 15.sp,
            color = Color.White
        ),
        singleLine = true,
        shape = RoundedCornerShape(16.dp),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = LavenderAccent,
            unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
            focusedLabelColor = LavenderAccent,
            unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
            cursorColor = LavenderAccent
        )
    )
}

// --- Helper: Get installed apps ---
fun getInstalledAppsInfo(context: Context): List<InstalledAppInfo> {
    val packageManager = context.packageManager
    val apps = packageManager.getInstalledApplications(PackageManager.GET_META_DATA)

    return apps
        .filter { appInfo ->
            packageManager.getLaunchIntentForPackage(appInfo.packageName) != null
        }
        .map { appInfo ->
            val appName = packageManager.getApplicationLabel(appInfo).toString()
            val category = AppCategoryRepository.CATEGORY_UTILITY
            InstalledAppInfo(
                packageName = appInfo.packageName,
                appName = appName,
                category = category,
                confidence = 0.5f
            )
        }
        .sortedBy { it.appName.lowercase() }
        .take(30)
}
