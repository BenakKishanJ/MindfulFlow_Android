package com.example.mindfulflow.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindfulflow.ui.components.BentoCard
import com.example.mindfulflow.ui.theme.MindfulFlowTheme

/**
 * ProfileScreen simplified to user management + system-wide settings.
 *
 * Layout structure:
 * 1. User info card (display name, email)
 * 2. Sign out button
 * 3. System-wide settings section
 *
 * Feature-specific toggles have been REMOVED (moved to dedicated pages).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val userProfile by profileViewModel.userProfile.collectAsState()
    val isLoading by profileViewModel.isLoading.collectAsState()
    val scanDuration by profileViewModel.scanDuration.collectAsState()
    val scanIntervalDistraction by profileViewModel.scanIntervalDistraction.collectAsState()
    val scanIntervalNormal by profileViewModel.scanIntervalNormal.collectAsState()

    val displayName = userProfile?.username?.takeIf { it.isNotBlank() } ?: "User"
    val email = userProfile?.email ?: "Loading..."

    var showEditProfile by remember { mutableStateOf(false) }
    var showScanSettings by remember { mutableStateOf(false) }

    if (showEditProfile) {
        EditProfileBottomSheet(
            userProfile = userProfile,
            onDismiss = { showEditProfile = false },
            onSave = { name, year, gen ->
                profileViewModel.updateProfile(name, year, gen)
                showEditProfile = false
            }
        )
    }

    if (showScanSettings) {
        ScanSettingsBottomSheet(
            currentDuration = scanDuration,
            currentIntervalDistraction = scanIntervalDistraction,
            currentIntervalNormal = scanIntervalNormal,
            onDismiss = { showScanSettings = false },
            onSave = { duration, intervalDistraction, intervalNormal ->
                profileViewModel.setScanDuration(duration)
                profileViewModel.setScanIntervalDistraction(intervalDistraction)
                profileViewModel.setScanIntervalNormal(intervalNormal)
                showScanSettings = false
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // --- HEADER ---
        item {
            Text(
                text = "Profile",
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

// --- USER INFO CARD ---
        item {
            BentoCard(isActive = true) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Avatar placeholder
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(36.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = email,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    // Edit Button
                    IconButton(onClick = { showEditProfile = true }) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Profile",
                            tint = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        // --- SIGN OUT BUTTON ---
        item {
            OutlinedButton(
                onClick = { authViewModel.logout() },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                ),
                contentPadding = PaddingValues(vertical = 14.dp)
            ) {
                Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }

        // --- SYSTEM-WIDE SETTINGS ---
        item {
            Text(
                text = "Settings",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            BentoCard {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    // Notifications
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                Toast.makeText(context, "Notifications settings coming soon", Toast.LENGTH_SHORT).show()
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Notifications,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Notifications",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Alerts, reminders, quiet hours",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f)
                    )

                    // Scan Settings
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                showScanSettings = true
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Scan Settings",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Scan duration, interval, frequency",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.1f)
                    )

                    // About
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) {
                                Toast.makeText(context, "MindfulFlow v3.0", Toast.LENGTH_SHORT).show()
                            }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(24.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "About",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Version, licenses, feedback",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.ChevronRight,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // Bottom spacer for navigation bar
        item {
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileBottomSheet(
    userProfile: com.example.mindfulflow.ui.screens.UserProfile?,
    onDismiss: () -> Unit,
    onSave: (String, Int, String) -> Unit
) {
    val modalBottomSheetState = rememberModalBottomSheetState()
    var username by remember { mutableStateOf(userProfile?.username ?: "") }
    var birthYear by remember { mutableStateOf(userProfile?.birthYear?.toString() ?: "2000") }
    var gender by remember { mutableStateOf(userProfile?.gender ?: "Prefer not to say") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modalBottomSheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Edit Profile", style = MaterialTheme.typography.titleLarge)
            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = birthYear,
                onValueChange = { if (it.length <= 4) birthYear = it.filter { c -> c.isDigit() } },
                label = { Text("Birth Year") },
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = gender,
                onValueChange = { gender = it },
                label = { Text("Gender") },
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { onSave(username, birthYear.toIntOrNull() ?: 2000, gender) },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Changes")
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScanSettingsBottomSheet(
    currentDuration: Int,
    currentIntervalDistraction: Int,
    currentIntervalNormal: Int,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Int) -> Unit
) {
    val modalBottomSheetState = rememberModalBottomSheetState()
    var duration by remember { mutableStateOf(currentDuration.toString()) }
    var intervalDistraction by remember { mutableStateOf(currentIntervalDistraction.toString()) }
    var intervalNormal by remember { mutableStateOf(currentIntervalNormal.toString()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modalBottomSheetState
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text("Scan Settings", style = MaterialTheme.typography.titleLarge)
            
            Text(
                text = "How long each scan session lasts",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = duration,
                onValueChange = { duration = it.filter { c -> c.isDigit() }.take(2) },
                label = { Text("Scan Duration (15-60 seconds)") },
                modifier = Modifier.fillMaxWidth()
            )
            
            HorizontalDivider()
            
            Text(
                text = "Time between scans when using distraction apps",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = intervalDistraction,
                onValueChange = { intervalDistraction = it.filter { c -> c.isDigit() }.take(3) },
                label = { Text("Distraction Interval (30s - 2min)") },
                modifier = Modifier.fillMaxWidth()
            )
            
            HorizontalDivider()
            
            Text(
                text = "Time between scans when using productive apps",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = intervalNormal,
                onValueChange = { intervalNormal = it.filter { c -> c.isDigit() }.take(3) },
                label = { Text("Normal Interval (1-5 min)") },
                modifier = Modifier.fillMaxWidth()
            )
            
            Button(
                onClick = {
                    val d = duration.toIntOrNull()?.coerceIn(15, 60) ?: 15
                    val dist = intervalDistraction.toIntOrNull()?.coerceIn(30, 120) ?: 120
                    val norm = intervalNormal.toIntOrNull()?.coerceIn(60, 300) ?: 300
                    onSave(d, dist, norm)
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Save Settings")
            }
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}
