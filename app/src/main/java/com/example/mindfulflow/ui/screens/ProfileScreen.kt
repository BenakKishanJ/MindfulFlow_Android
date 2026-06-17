package com.example.mindfulflow.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindfulflow.R
import com.example.mindfulflow.ui.theme.*

// ── Font families ─────────────────────────────────────────────────────────────
private val BricolageGrotesqueEB = FontFamily(Font(R.font.bricolage_grotesque_extrabold, FontWeight.ExtraBold))
private val DMSansBold = FontFamily(Font(R.font.dm_sans_bold, FontWeight.Bold))
private val DMSansRegular = FontFamily(Font(R.font.dm_sans_regular, FontWeight.Normal))
private val JBMonoMedium = FontFamily(Font(R.font.jetbrains_mono_medium, FontWeight.Medium))
private val JBMonoRegular = FontFamily(Font(R.font.jetbrains_mono_regular, FontWeight.Normal))

// ── Screen ────────────────────────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    authViewModel: AuthViewModel = viewModel(),
    profileViewModel: ProfileViewModel = viewModel()
) {
    val context = LocalContext.current
    val userProfile by profileViewModel.userProfile.collectAsState()
    val isLoading by profileViewModel.isLoading.collectAsState()
    val scanDuration by profileViewModel.scanDuration.collectAsState()
    val scanIntervalDistraction by profileViewModel.scanIntervalDistraction.collectAsState()
    val scanIntervalNormal by profileViewModel.scanIntervalNormal.collectAsState()

    val displayName = userProfile?.username?.takeIf { it.isNotBlank() } ?: "User"
    val email = userProfile?.email ?: "Loading..."

    // Derive avatar initials
    val initials = displayName.split(" ")
        .take(2)
        .mapNotNull { it.firstOrNull()?.uppercaseChar() }
        .joinToString("")
        .ifBlank { "U" }

    var showEditProfile by remember { mutableStateOf(false) }
    var showScanSettings by remember { mutableStateOf(false) }
    var showSignOutDialog by remember { mutableStateOf(false) }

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

    if (showSignOutDialog) {
        AlertDialog(
            onDismissRequest = { showSignOutDialog = false },
            shape = RoundedCornerShape(28.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error
                )
            },
            title = {
                Text(
                    text = "Sign out?",
                    fontFamily = BricolageGrotesqueEB,
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 20.sp,
                    color = Color.White
                )
            },
            text = {
                Text(
                    text = "You'll need to sign back in to access your data.",
                    fontFamily = DMSansRegular,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.8f)
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showSignOutDialog = false
                        authViewModel.logout()
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(
                        text = "Sign out",
                        fontFamily = DMSansBold,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showSignOutDialog = false },
                    colors = ButtonDefaults.textButtonColors(contentColor = Color.White.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = "Cancel",
                        fontFamily = DMSansRegular
                    )
                }
            }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            // Using surface directly to maintain the dark V2 background
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding(), // Ensures the top content respects the camera hole
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 32.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp)
    ) {

        // ── PAGE TITLE ───────────────────────────────────────────────────────
        item {
            Text(
                text = "Profile",
                fontFamily = BricolageGrotesqueEB,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 32.sp,
                color = Color.White
            )
        }

        // ── USER INFO CARD (V2 Solid Style) ──────────────────────────────────
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(2.dp, LavenderAccent.darken(), RoundedCornerShape(28.dp)),
                shape = RoundedCornerShape(28.dp),
                colors = CardDefaults.cardColors(containerColor = LavenderAccent),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(24.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Initials avatar
                    Box(
                        modifier = Modifier
                            .size(64.dp)
                            .clip(CircleShape)
                            .background(Color.Black),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initials,
                            fontFamily = BricolageGrotesqueEB,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 24.sp,
                            color = Color.White
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = displayName,
                            fontFamily = BricolageGrotesqueEB,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp,
                            color = DarkText // High contrast text
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = email,
                            fontFamily = DMSansRegular,
                            fontSize = 13.sp,
                            color = DarkTextMuted
                        )
                    }

                    // Edit button
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Color.Black)
                            .clickable { showEditProfile = true },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = "Edit Profile",
                            tint = LavenderAccent,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }

        // ── SETTINGS SECTION LABEL ────────────────────────────────────────────
        item {
            Text(
                text = "Settings",
                fontFamily = BricolageGrotesqueEB,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = Color.White
            )
        }

        // ── SETTINGS CARD (V2 Hollow Style) ───────────────────────────────────
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, LavenderAccent.copy(alpha = 0.4f), RoundedCornerShape(24.dp)),
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                ) {
                    // Notifications
                    SettingsRow(
                        icon = Icons.Default.Notifications,
                        iconTint = LavenderAccent,
                        iconBackground = LavenderAccent.copy(alpha = 0.15f),
                        title = "Notifications",
                        subtitle = "Alerts, reminders, quiet hours",
                        onClick = {
                            Toast.makeText(context, "Notifications settings coming soon", Toast.LENGTH_SHORT).show()
                        }
                    )

                    RowDivider()

                    // Scan Settings
                    SettingsRow(
                        icon = Icons.Default.CameraAlt,
                        iconTint = LimeAccent,
                        iconBackground = LimeAccent.copy(alpha = 0.15f),
                        title = "Scan Settings",
                        subtitle = "Scan duration, interval, frequency",
                        onClick = { showScanSettings = true }
                    )

                    RowDivider()

                    // About
                    SettingsRow(
                        icon = Icons.Default.Info,
                        iconTint = LightBlueAccent,
                        iconBackground = LightBlueAccent.copy(alpha = 0.15f),
                        title = "About",
                        subtitle = "Version, licenses, feedback",
                        onClick = {
                            Toast.makeText(context, "MindfulFlow v3.0", Toast.LENGTH_SHORT).show()
                        }
                    )
                }
            }
        }

        // ── SIGN OUT CARD (V2 Hollow Red Style) ───────────────────────────────
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.4f), RoundedCornerShape(20.dp))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { showSignOutDialog = true },
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                elevation = CardDefaults.cardElevation(0.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.error.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Text(
                        text = "Sign Out",
                        fontFamily = DMSansBold,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        }

        // Bottom padding to clear navigation bar
        item { Spacer(modifier = Modifier.height(120.dp)) }
    }
}

// ── Reusable settings row ─────────────────────────────────────────────────────
@Composable
private fun SettingsRow(
    icon: ImageVector,
    iconTint: Color,
    iconBackground: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            )
            .padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(CircleShape)
                .background(iconBackground),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                fontFamily = DMSansBold,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp,
                color = Color.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                fontFamily = DMSansRegular,
                fontSize = 13.sp,
                color = Color.White.copy(alpha = 0.6f)
            )
        }
        Icon(
            imageVector = Icons.Default.ChevronRight,
            contentDescription = null,
            tint = Color.White.copy(alpha = 0.4f),
            modifier = Modifier.size(20.dp)
        )
    }
}

// ── Thin divider between settings rows ───────────────────────────────────────
@Composable
private fun RowDivider() {
    HorizontalDivider(
        color = Color.White.copy(alpha = 0.08f),
        modifier = Modifier.padding(start = 60.dp)
    )
}

// ── Edit Profile bottom sheet ─────────────────────────────────────────────────
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileBottomSheet(
    userProfile: UserProfile?,
    onDismiss: () -> Unit,
    onSave: (String, Int, String) -> Unit
) {
    val modalBottomSheetState = rememberModalBottomSheetState()
    var username by remember { mutableStateOf(userProfile?.username ?: "") }
    var birthYear by remember { mutableStateOf(userProfile?.birthYear?.toString() ?: "2000") }
    var gender by remember { mutableStateOf(userProfile?.gender ?: "Prefer not to say") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = modalBottomSheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Edit Profile",
                fontFamily = BricolageGrotesqueEB,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = Color.White
            )

            OutlinedTextField(
                value = username,
                onValueChange = { username = it },
                label = { Text("Username", fontFamily = DMSansRegular, fontSize = 13.sp) },
                textStyle = LocalTextStyle.current.copy(fontFamily = DMSansRegular, fontSize = 15.sp, color = Color.White),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LavenderAccent,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                    focusedLabelColor = LavenderAccent,
                    unfocusedLabelColor = Color.White.copy(alpha = 0.6f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = birthYear,
                onValueChange = { if (it.length <= 4) birthYear = it.filter { c -> c.isDigit() } },
                label = { Text("Birth Year", fontFamily = DMSansRegular, fontSize = 13.sp) },
                textStyle = LocalTextStyle.current.copy(fontFamily = JBMonoRegular, fontSize = 15.sp, color = Color.White),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LavenderAccent,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                    focusedLabelColor = LavenderAccent,
                    unfocusedLabelColor = Color.White.copy(alpha = 0.6f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = gender,
                onValueChange = { gender = it },
                label = { Text("Gender", fontFamily = DMSansRegular, fontSize = 13.sp) },
                textStyle = LocalTextStyle.current.copy(fontFamily = DMSansRegular, fontSize = 15.sp, color = Color.White),
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = LavenderAccent,
                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                    focusedLabelColor = LavenderAccent,
                    unfocusedLabelColor = Color.White.copy(alpha = 0.6f)
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = { onSave(username, birthYear.toIntOrNull() ?: 2000, gender) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(2.dp, LavenderAccent.darken(), CircleShape),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LavenderAccent,
                    contentColor = DarkText // High contrast for the solid button
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Text(
                    text = "Save Changes",
                    fontFamily = DMSansBold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

// ── Scan Settings bottom sheet ────────────────────────────────────────────────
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
        sheetState = modalBottomSheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp)
                .padding(bottom = 40.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Scan Settings",
                fontFamily = BricolageGrotesqueEB,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 22.sp,
                color = Color.White
            )

            // Scan duration
            ScanSettingField(
                label = "Scan Duration",
                sublabel = "How long each scan session lasts (15–60 sec)",
                value = duration,
                onValueChange = { duration = it.filter { c -> c.isDigit() }.take(2) },
                placeholder = "15–60"
            )

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            // Distraction interval
            ScanSettingField(
                label = "Distraction Interval",
                sublabel = "Time between scans on distraction apps (30–120 sec)",
                value = intervalDistraction,
                onValueChange = { intervalDistraction = it.filter { c -> c.isDigit() }.take(3) },
                placeholder = "30–120"
            )

            HorizontalDivider(color = Color.White.copy(alpha = 0.08f))

            // Normal interval
            ScanSettingField(
                label = "Normal Interval",
                sublabel = "Time between scans on productive apps (60–300 sec)",
                value = intervalNormal,
                onValueChange = { intervalNormal = it.filter { c -> c.isDigit() }.take(3) },
                placeholder = "60–300"
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val d    = duration.toIntOrNull()?.coerceIn(15, 60)   ?: 15
                    val dist = intervalDistraction.toIntOrNull()?.coerceIn(30, 120) ?: 120
                    val norm = intervalNormal.toIntOrNull()?.coerceIn(60, 300)      ?: 300
                    onSave(d, dist, norm)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(2.dp, LimeAccent.darken(), CircleShape),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LimeAccent, // Used LimeAccent here to match the settings list icon
                    contentColor = DarkText
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Text(
                    text = "Save Settings",
                    fontFamily = DMSansBold,
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp
                )
            }
        }
    }
}

// ── Scan setting field helper ─────────────────────────────────────────────────
@Composable
private fun ScanSettingField(
    label: String,
    sublabel: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = label,
            fontFamily = DMSansBold,
            fontWeight = FontWeight.Bold,
            fontSize = 15.sp,
            color = Color.White
        )
        Text(
            text = sublabel,
            fontFamily = DMSansRegular,
            fontSize = 13.sp,
            color = Color.White.copy(alpha = 0.6f)
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            placeholder = {
                Text(
                    text = placeholder,
                    fontFamily = JBMonoRegular,
                    color = Color.White.copy(alpha = 0.3f)
                )
            },
            textStyle = LocalTextStyle.current.copy(
                fontFamily = JBMonoMedium,
                fontSize = 16.sp,
                color = Color.White
            ),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LimeAccent,
                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ProfileScreenPreview() {
    MindfulFlowTheme {
        ProfileScreen()
    }
}
