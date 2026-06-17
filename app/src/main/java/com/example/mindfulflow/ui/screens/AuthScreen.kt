package com.example.mindfulflow.ui.screens

import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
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

// Safe local darken function to avoid conflict with other files
private fun Color.v2Darken(factor: Float = 0.85f): Color {
    return Color(red = this.red * factor, green = this.green * factor, blue = this.blue * factor, alpha = this.alpha)
}

@Composable
fun AuthScreen(
    viewModel: AuthViewModel = viewModel(),
    onLoginSuccess: () -> Unit
) {
    val authState by viewModel.authState.collectAsState()

    // Toggle between Login and Register views
    var isLoginMode by remember { mutableStateOf(true) }

    LaunchedEffect(authState) {
        if (authState is AuthState.Authenticated) {
            onLoginSuccess()
        }
    }

    val screenHeight = LocalConfiguration.current.screenHeightDp.dp
    val headerHeight = screenHeight * 0.4f
    val scrollState = rememberScrollState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface) // V2 Dark Surface
    ) {
        // ── Background Layer (Fixed Header) ──
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(headerHeight)
                .background(Color.Transparent), // User said remove white bg, implicitly transparent or black, let's make it transparent to not clash
            contentAlignment = Alignment.Center
        ) {
            // Remove Crossfade and padding, show single image filling top section
            Image(
                painter = painterResource(id = R.drawable.illust_auth), // Use only illust_auth.png
                contentDescription = null,
                contentScale = ContentScale.FillBounds, // Fill entire section
                modifier = Modifier
                    .fillMaxSize() // No padding within this box
            )
        }

        // ── Foreground Layer (Scrollable Bottom Sheet) ──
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
                Text(
                    text = "MindfulFlow",
                    fontFamily = BricolageGrotesqueEB,
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White
                )
                Text(
                    text = "Your Digital Wellness Companion",
                    fontFamily = DMSansRegular,
                    fontSize = 14.sp,
                    color = Color.White.copy(alpha = 0.6f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Smoothly animate between the two forms
                Crossfade(targetState = isLoginMode, label = "AuthModeAnimation") { loginMode ->
                    if (loginMode) {
                        LoginView(viewModel, authState) { isLoginMode = false }
                    } else {
                        RegisterView(viewModel, authState) { isLoginMode = true }
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))
            }
        }
    }
}

@Composable
fun LoginView(viewModel: AuthViewModel, authState: AuthState, onSwitchToRegister: () -> Unit) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        V2AuthTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            keyboardType = KeyboardType.Email
        )
        Spacer(modifier = Modifier.height(16.dp))
        V2AuthTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            keyboardType = KeyboardType.Password,
            isPassword = true
        )
        Spacer(modifier = Modifier.height(32.dp))

        if (authState is AuthState.Loading) {
            // Updated to Lime color for variety alongside lavender buttons
            CircularProgressIndicator(color = LimeAccent)
        } else {
            Button(
                onClick = { viewModel.login(email, password) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(2.dp, LavenderAccent.v2Darken(), CircleShape),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LavenderAccent,
                    contentColor = DarkText // High contrast dark text
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Text(
                    text = "Log In",
                    fontFamily = DMSansBold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(
                onClick = onSwitchToRegister,
                colors = ButtonDefaults.textButtonColors(contentColor = LavenderAccent)
            ) {
                Text(
                    text = "Don't have an account? Sign Up",
                    fontFamily = DMSansBold,
                    fontSize = 14.sp
                )
            }
        }

        if (authState is AuthState.Error) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = (authState as AuthState.Error).message,
                fontFamily = DMSansBold,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterView(viewModel: AuthViewModel, authState: AuthState, onSwitchToLogin: () -> Unit) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var birthYear by remember { mutableStateOf("") }

    // Gender Dropdown State
    var expanded by remember { mutableStateOf(false) }
    var selectedGender by remember { mutableStateOf("") }
    val genderOptions = listOf("Male", "Female", "Non-binary", "Prefer not to say")

    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        V2AuthTextField(
            value = username,
            onValueChange = { username = it },
            label = "Username"
        )
        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Birth Year Input
            Box(modifier = Modifier.weight(1f)) {
                V2AuthTextField(
                    value = birthYear,
                    onValueChange = { if (it.length <= 4) birthYear = it.filter { char -> char.isDigit() } },
                    label = "Birth Year",
                    keyboardType = KeyboardType.Number,
                    isMono = true
                )
            }

            // Gender Dropdown
            Box(modifier = Modifier.weight(1.5f)) {
                V2AuthTextField(
                    value = if (selectedGender.isEmpty()) "" else selectedGender,
                    onValueChange = {},
                    label = "Gender",
                    readOnly = true,
                    onClick = { expanded = true },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.ArrowDropDown,
                            contentDescription = "Select Gender",
                            tint = LimeAccent.copy(alpha = 0.6f)
                        )
                    }
                )
                
                DropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false },
                    modifier = Modifier.background(DarkSurface)
                ) {
                    genderOptions.forEach { option ->
                        DropdownMenuItem(
                            text = { 
                                Text(
                                    text = option, 
                                    fontFamily = DMSansRegular, 
                                    color = Color.White 
                                ) 
                            },
                            onClick = {
                                selectedGender = option
                                expanded = false
                            }
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        V2AuthTextField(
            value = email,
            onValueChange = { email = it },
            label = "Email",
            keyboardType = KeyboardType.Email
        )
        Spacer(modifier = Modifier.height(16.dp))
        V2AuthTextField(
            value = password,
            onValueChange = { password = it },
            label = "Password",
            keyboardType = KeyboardType.Password,
            isPassword = true
        )
        Spacer(modifier = Modifier.height(32.dp))

        if (authState is AuthState.Loading) {
            // Updated to Lime color for variety alongside lavender buttons
            CircularProgressIndicator(color = LimeAccent)
        } else {
            Button(
                onClick = {
                    val year = birthYear.toIntOrNull() ?: 2000
                    val genderToSave = if (selectedGender.isEmpty()) "Prefer not to say" else selectedGender
                    viewModel.register(email, password, username, year, genderToSave)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp)
                    .border(2.dp, LavenderAccent.v2Darken(), CircleShape),
                shape = CircleShape,
                colors = ButtonDefaults.buttonColors(
                    containerColor = LavenderAccent,
                    contentColor = DarkText // High contrast dark text
                ),
                elevation = ButtonDefaults.buttonElevation(0.dp)
            ) {
                Text(
                    text = "Create Account",
                    fontFamily = DMSansBold,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            TextButton(
                onClick = onSwitchToLogin,
                colors = ButtonDefaults.textButtonColors(contentColor = LavenderAccent)
            ) {
                Text(
                    text = "Already have an account? Log In",
                    fontFamily = DMSansBold,
                    fontSize = 14.sp
                )
            }
        }

        if (authState is AuthState.Error) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = (authState as AuthState.Error).message,
                fontFamily = DMSansBold,
                color = MaterialTheme.colorScheme.error,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}

// ── V2 Styling Helper for TextFields ──────────────────────────────────────────
@Composable
fun V2AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    readOnly: Boolean = false,
    isMono: Boolean = false,
    trailingIcon: @Composable (() -> Unit)? = null,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    // Allows us to wrap the TextField in a Box and handle clicks (for the dropdown)
    Box(modifier = modifier) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            readOnly = readOnly,
            label = { 
                Text(
                    text = label, 
                    fontFamily = DMSansRegular, 
                    fontSize = 13.sp 
                ) 
            },
            trailingIcon = trailingIcon,
            modifier = Modifier.fillMaxWidth(),
            textStyle = LocalTextStyle.current.copy(
                fontFamily = if (isMono) JBMonoMedium else DMSansRegular,
                fontSize = 15.sp,
                color = Color.White
            ),
            singleLine = true,
            shape = RoundedCornerShape(16.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = LavenderAccent,
                unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                focusedLabelColor = LavenderAccent,
                unfocusedLabelColor = Color.White.copy(alpha = 0.6f),
                cursorColor = LavenderAccent
            )
        )
        
        // Invisible overlay intercepts touch before the readOnly TextField consumes it
        if (readOnly && onClick != null) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .background(Color.Transparent)
                    .clickable(
                        interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() },
                        indication = null,
                        onClick = onClick
                    )
            )
        }
    }
}
