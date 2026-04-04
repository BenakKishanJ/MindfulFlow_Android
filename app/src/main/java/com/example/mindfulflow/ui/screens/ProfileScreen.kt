package com.example.mindfulflow.ui.screens

import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Process
import android.provider.Settings
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindfulflow.R
import com.example.mindfulflow.ui.theme.MutedGreen
import com.example.mindfulflow.ui.theme.PrimaryGreen
import com.example.mindfulflow.ui.theme.SecondaryBlue
import com.example.mindfulflow.ui.theme.SageGreen
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel()
) {
    val context = LocalContext.current
    val userProfile by profileViewModel.userProfile.collectAsState()
    val isLoading by profileViewModel.isLoading.collectAsState()
    val updateMessage by profileViewModel.updateMessage.collectAsState()
    val isTrackingEnabled by profileViewModel.isTrackingEnabled.collectAsState()
    val isPostureEnabled by profileViewModel.isPostureEnabled.collectAsState()

    // Check permissions
    val hasCameraPermission = checkCameraPermission(context)
    val hasUsageStatsPermission = checkUsageStatsPermission(context)
    val hasOverlayPermission = checkOverlayPermission(context)

    val allPermissionsGranted = hasCameraPermission && hasUsageStatsPermission && hasOverlayPermission

    // Local state for editing fields
    var editUsername by remember { mutableStateOf("") }
    var editBirthYear by remember { mutableStateOf("") }
    var editGender by remember { mutableStateOf("") }
    var expanded by remember { mutableStateOf(false) }
    val genderOptions = listOf("Male", "Female", "Non-binary", "Prefer not to say")

    // When the Firestore data arrives, populate our editable fields!
    LaunchedEffect(userProfile) {
        userProfile?.let {
            editUsername = it.username
            editBirthYear = it.birthYear.toString()
            editGender = it.gender
        }
    }

    // Clear the success/error message after 3 seconds
    LaunchedEffect(updateMessage) {
        if (updateMessage != null) {
            delay(3000)
            profileViewModel.clearMessage()
        }
    }

    if (isLoading && userProfile == null) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(32.dp))

        // --- AVATAR & HEADER ---
        val avatarResource = when (userProfile?.gender) {
            "Male" -> R.drawable.male_profile
            "Female" -> R.drawable.female_profile
            else -> R.drawable.neutral_profile
        }

        Image(
            painter = painterResource(id = avatarResource),
            contentDescription = "Profile Picture",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceVariant)
        )
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Text(
            text = userProfile?.email ?: "Loading...",
            fontSize = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(32.dp))

        // --- EDITABLE DEMOGRAPHICS FORM ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text("Edit Profile", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
                Spacer(modifier = Modifier.height(16.dp))

                OutlinedTextField(
                    value = editUsername,
                    onValueChange = { editUsername = it },
                    label = { Text("Username") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )
                
                Spacer(modifier = Modifier.height(16.dp))

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    OutlinedTextField(
                        value = editBirthYear,
                        onValueChange = { if (it.length <= 4) editBirthYear = it.filter { char -> char.isDigit() } },
                        label = { Text("Birth Year") },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    Box(modifier = Modifier.weight(1.5f)) {
                        OutlinedTextField(
                            value = editGender,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Gender") },
                            trailingIcon = {
                                IconButton(onClick = { expanded = !expanded }) {
                                    Icon(
                                        if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                                        "Select gender"
                                    )
                                }
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false }
                        ) {
                            genderOptions.forEach { option ->
                                DropdownMenuItem(
                                    text = { Text(option) },
                                    onClick = {
                                        editGender = option
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Button(
                    onClick = {
                        val year = editBirthYear.toIntOrNull() ?: 2000
                        profileViewModel.updateProfile(editUsername, year, editGender)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !isLoading
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Color.White)
                    } else {
                        Text("Save Changes")
                    }
                }

                if (updateMessage != null) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = updateMessage!!,
                        color = if (updateMessage!!.contains("success", true)) PrimaryGreen else MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- TRACKING SETTINGS ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Mindful Tracking", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Switch(
                        checked = isTrackingEnabled,
                        enabled = allPermissionsGranted || !isTrackingEnabled, // Allow disabling even if permissions missing
                        onCheckedChange = { 
                            profileViewModel.toggleTracking(context, it)
                        }
                    )
                }

                // Only show permission status if tracking is enabled but permissions are missing
                if (isTrackingEnabled && !allPermissionsGranted) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Missing Permissions:", fontWeight = FontWeight.Medium, fontSize = 14.sp)
                    Spacer(modifier = Modifier.height(8.dp))
                    
                    if (!hasCameraPermission) {
                        PermissionRow("Camera Access (Blink Analysis)") {
                            // Request Camera Permission
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                                intent.data = android.net.Uri.fromParts("package", context.packageName, null)
                                context.startActivity(intent)
                            }
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    
                    if (!hasUsageStatsPermission) {
                        PermissionRow("Usage Access (App Tracking)") {
                            context.startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                    
                    if (!hasOverlayPermission) {
                        PermissionRow("Overlay Display (Bubble)") {
                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.fromParts("package", context.packageName, null))
                                context.startActivity(intent)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Text(
                        text = "Please grant all permissions to enable tracking.",
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- OVERLAY SETTINGS ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Bubble Overlay", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (!hasOverlayPermission) {
TextButton(onClick = {
                             if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                                 val intent = Intent(Settings.ACTION_MANAGE_OVERLAY_PERMISSION, android.net.Uri.fromParts("package", context.packageName, null))
                                 context.startActivity(intent)
                             }
                         }) {
Text("Enable", color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
                         }
                     } else {
                         Text("Active", color = SecondaryBlue, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Text(
                    text = if (hasOverlayPermission) "Shows screen time and eye health in a floating bubble" else "Enable to see your screen time and eye health status while using other apps",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- EYE HEALTH SETTINGS ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Eye Health Tracking", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    if (!hasCameraPermission) {
                        TextButton(onClick = {
                            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
                            intent.data = android.net.Uri.fromParts("package", context.packageName, null)
                            context.startActivity(intent)
                        }) {
                            Text("Enable", color = PrimaryGreen, fontWeight = FontWeight.SemiBold)
                        }
                    } else {
                        Text("Active", color = MutedGreen, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                    }
                }
                Text(
                    text = if (hasCameraPermission) "Blink rate analysis via front camera" else "Eye tracking unavailable — enable camera in settings to monitor blink rate",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- POSTURE TRACKING SETTINGS ---
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Posture Monitoring", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Switch(
                        checked = isPostureEnabled,
                        onCheckedChange = {
                            profileViewModel.togglePostureTracking(context, it)
                        }
                    )
                }
                Text(
                    text = if (isPostureEnabled) "Sensor fusion posture detection active — slouch alerts enabled" else "Detect slouching and forward head posture using camera + IMU sensors",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isPostureEnabled) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = SageGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Active — runs during blink analysis sampling windows",
                            fontSize = 12.sp,
                            color = SageGreen,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(48.dp))

        // --- LOG OUT BUTTON ---
        OutlinedButton(
            onClick = { authViewModel.logout() },
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            shape = RoundedCornerShape(12.dp)
        ) {
            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Log Out")
            Spacer(modifier = Modifier.width(8.dp))
            Text("Log Out", fontWeight = FontWeight.Bold)
        }
        
        Spacer(modifier = Modifier.height(40.dp)) // Padding for bottom nav bar
    }
}

@Composable
fun PermissionRow(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = Icons.Default.Warning,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = label,
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.error
        )
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "Tap to Fix",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.error,
            fontWeight = FontWeight.Medium
        )
    }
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

fun checkOverlayPermission(context: Context): Boolean {
    return Settings.canDrawOverlays(context)
}

fun checkCameraPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        android.Manifest.permission.CAMERA
    ) == android.content.pm.PackageManager.PERMISSION_GRANTED
}
