package com.example.mindfulflow.ui.screens

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.mindfulflow.R
import com.example.mindfulflow.navigation.Screen
import com.example.mindfulflow.services.ContextEngineService
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun HomeScreen(
    viewModel: ScreenTimeViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel(),
    homeViewModel: HomeViewModel = viewModel(),
    navController: NavController
) {
    val context = LocalContext.current
    val interventionState by InterventionManager.state.collectAsState()
    val userProfile by profileViewModel.userProfile.collectAsState()
    val isTrackingEnabled by profileViewModel.isTrackingEnabled.collectAsState()
    
    var hasPermission by remember { mutableStateOf(checkPermission(context)) }

    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when {
            hour < 12 -> "Good morning"
            hour < 17 -> "Good afternoon"
            else -> "Good evening"
        }
    }

    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val headerHeight = screenHeight * 0.4f // Top 40%

    // -- Background Layer (Fixed Header) --
    Box(
        modifier = Modifier
            .fillMaxSize()
            // Keep the background color as a safe fallback for the bottom area
            .background(MaterialTheme.colorScheme.background) 
    ) {
        // 1. NEW: Full Header Background Image
        Image(
            painter = painterResource(id = R.drawable.home_screen),
            contentDescription = "Header Background",
            contentScale = ContentScale.Crop, // Crops perfectly to fill the width & height
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
        )

        // Header Content
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
                .padding(horizontal = 24.dp, vertical = 42.dp)
        ) {
            // Logo Row
            Row(verticalAlignment = Alignment.CenterVertically) {
                Image(
                    painter = painterResource(id = R.drawable.mindfulflow_logo_white),
                    contentDescription = "Logo",
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "MindfulFlow",
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            // Greeting Row (Cleaned up, floating Mascot removed)
            Column(
    modifier = Modifier
        .fillMaxWidth(0.5f)   // Use only 50% of available width
) {
    Text(
        text = greeting,
        style = MaterialTheme.typography.headlineMedium,
        color = Color.White,
        lineHeight = 32.sp
    )

    Text(
        text = "How's your flow today?",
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
                .padding(top = 42.dp, end = 24.dp)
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
            
            // ... (The rest of your Bottom Sheet code goes here exactly as before)
            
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
                
                // 1. Tracking Toggle Button (Pulsing)
                TrackingButton(
                    isTracking = isTrackingEnabled == true,
                    onClick = {
                        if (isTrackingEnabled == true) {
                            context.stopService(Intent(context, ContextEngineService::class.java))
                            profileViewModel.toggleTracking(context, false)
                        } else {
                            context.startService(Intent(context, ContextEngineService::class.java))
                            profileViewModel.toggleTracking(context, true)
                        }
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // 2. Bento Stats Grid
                val distractionTime = interventionState.distractionTimeMinutes
                val blinkRate = if (interventionState.bpm > 0) "${interventionState.bpm}" else "--"
                val postureStatus = interventionState.postureStatus.name.lowercase().replaceFirstChar { it.uppercase() }

                // Row 1: Screentime (Full width)
                StatCard(
                    title = "screen time",
                    value = "${distractionTime}m",
                    icon = Icons.Default.Smartphone,
                    backgroundColor = WhiteCardBg,
                    isHorizontal = true, // <-- Turns on the new Row layout!
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { navController.navigate(Screen.ScreenTime.route) }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Row 2: Eye Health & Posture (Half width)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    StatCard(
                        title = "blinks/min",
                        value = blinkRate,
                        icon = Icons.Default.Visibility,
                        backgroundColor = LightBlueAccent,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { navController.navigate(Screen.EyeHealth.route) }
                    )
                    StatCard(
                        title = "posture",
                        value = postureStatus,
                        icon = Icons.Default.AccessibilityNew,
                        backgroundColor = LimeAccent,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { navController.navigate(Screen.Posture.route) }
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                // 3. Neo Insight Card
                NeoInsightCard()

                // 4. Permissions Banner (If needed)
                if (!hasPermission) {
                    Spacer(modifier = Modifier.height(24.dp))
                    PermissionBanner(context) { hasPermission = checkPermission(context) }
                }

                // Bottom spacer for the floating nav bar
                Spacer(modifier = Modifier.height(120.dp))
            }
        }
    }
}

// A handy extension function to automatically calculate a darker border tone
fun Color.darken(factor: Float = 0.85f): Color {
    return Color(
        red = this.red * factor,
        green = this.green * factor,
        blue = this.blue * factor,
        alpha = this.alpha
    )
}

@Composable
fun StatCard(
    title: String,
    value: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    backgroundColor: Color, 
    isHorizontal: Boolean = false, // NEW: Controls the layout direction
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .height(if (isHorizontal) 100.dp else 140.dp) // Make the horizontal card slightly slimmer
            // 1. Adds the border using our new darken() function!
            .border(2.dp, backgroundColor.darken(), RoundedCornerShape(24.dp)),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        if (isHorizontal) {
            // -- WIDE ROW LAYOUT (For Screen Time) --
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Left side: Icon + Title
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Text(
                        text = title.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xCC000000) 
                    )
                }
                
                // Right side: The big number
                Text(
                    text = value,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 32.sp),
                    color = Color(0xFF191C1A) 
                )
            }
        } else {
            // -- SQUARE COLUMN LAYOUT (For Eye Health & Posture) --
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(Color.Black),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Column {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.headlineMedium.copy(fontSize = 28.sp),
                        color = Color(0xFF191C1A) 
                    )
                    Text(
                        text = title.uppercase(),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xCC000000) 
                    )
                }
            }
        }
    }
}

@Composable
fun TrackingButton(isTracking: Boolean, onClick: () -> Unit) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 0.2f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            // Uses the same darken() logic for the button border
            .border(2.dp, MaterialTheme.colorScheme.primary.darken(), CircleShape),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary 
        ),
        shape = CircleShape,
        elevation = ButtonDefaults.buttonElevation(0.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(
                        if (isTracking) Color.White.copy(alpha = alpha) 
                        else Color.White.copy(alpha = 0.3f)
                    )
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = if (isTracking) "TRACKING — TAP TO PAUSE" else "PAUSED — TAP TO START",
                style = MaterialTheme.typography.labelMedium.copy(
                    letterSpacing = 1.sp,
                    fontWeight = FontWeight.Bold
                ),
                color = Color.White 
            )
        }
    }
}

@Composable
fun NeoInsightCard() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = TransparentLavender20),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.Top
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = "Neo Insight",
                    tint = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = "NEO SAYS",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "You've been looking down for 40 min. Time for a neck stretch!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = Color.White
                )
            }
        }
    }
}

@Composable
fun PermissionBanner(context: Context, onRecheck: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = LightBlueAccent),
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Info, contentDescription = null, tint = DarkText)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Permission Required", style = MaterialTheme.typography.titleMedium, color = DarkText)
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                "Usage Access is needed to monitor your screen time accurately.",
                style = MaterialTheme.typography.bodyMedium,
                color = DarkTextMuted,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS)) },
                colors = ButtonDefaults.buttonColors(containerColor = DarkSurface)
            ) {
                Text("Open Settings")
            }
            TextButton(onClick = onRecheck) {
                Text("I've granted permission", color = DarkTextMuted)
            }
        }
    }
}

// Ensure this permission check function remains at the bottom
private fun checkPermission(context: Context): Boolean {
    val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
    val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        appOps.unsafeCheckOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
    } else {
        appOps.checkOpNoThrow(AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName)
    }
    return mode == AppOpsManager.MODE_ALLOWED
}
