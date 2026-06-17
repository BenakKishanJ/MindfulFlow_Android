package com.example.mindfulflow.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import android.util.Log

// --- V1: Legacy Light Scheme ---
private val LegacyLightColorScheme = lightColorScheme(
    primary = Cerulean,
    onPrimary = FrozenWater,
    primaryContainer = Cerulean,
    onPrimaryContainer = FrozenWater,
    secondary = WillowGreen,
    onSecondary = BlackLegacy,
    secondaryContainer = FrozenWater,
    onSecondaryContainer = EyeHealthLabel,
    tertiary = TeaGreen,
    onTertiary = BlackLegacy,
    tertiaryContainer = TeaGreen,
    onTertiaryContainer = ScreenTimeLabel,
    background = Canvas,
    onBackground = BlackLegacy,
    surface = Canvas,
    onSurface = BlackLegacy,
    surfaceVariant = TeaGreen,
    onSurfaceVariant = BlackLegacy,
    surfaceTint = Color.Unspecified,
    error = DistractionRed,
    onError = Color.White,
    errorContainer = DistractionRed.copy(0.15f),
    onErrorContainer = DistractionRed,
    outline = Border,
    outlineVariant = Border,
    scrim = BlackLegacy.copy(0.32f),
    inverseSurface = BlackLegacy,
    inverseOnSurface = Canvas,
    inversePrimary = Cerulean,
)

// --- V2: New Dark Scheme ---
private val V2DarkColorScheme = darkColorScheme(
    primary = LavenderAccent,
    onPrimary = White,
    secondary = LimeAccent,
    onSecondary = DarkText,
    tertiary = LightBlueAccent,
    onTertiary = DarkText,
    background = LavenderAccent, 
    onBackground = White,
    surface = DarkSurface,       
    onSurface = White,
    surfaceVariant = WhiteCardBg,
    onSurfaceVariant = DarkText,
    error = DistractionRed,
    onError = White,
    errorContainer = DistractionRed.copy(0.15f),
    onErrorContainer = DistractionRed,
    outline = LavenderAccent
)

@Composable
fun MindfulFlowTheme(
    useV2Theme: Boolean = false, // Defaults to false to protect old screens!
    content: @Composable () -> Unit
) {
    val colorScheme = if (useV2Theme) V2DarkColorScheme else LegacyLightColorScheme
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val context = view.context
            if (context is Activity) {
                val window = context.window
                
                // 1. Tell Android to let the app draw behind the system bars
                WindowCompat.setDecorFitsSystemWindows(window, false)
                
                // 2. Make the status bar completely transparent
                window.statusBarColor = android.graphics.Color.TRANSPARENT
                
                // Keep your existing icon color logic
                val useDarkIcons = !useV2Theme
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = useDarkIcons
            } else {
                Log.d("MindfulFlowTheme", "Skipping status bar styling — context is not an Activity (${context::class.java.simpleName})")
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}

// Convenience wrapper for newly migrated screens
@Composable
fun MindfulFlowV2Theme(content: @Composable () -> Unit) {
    MindfulFlowTheme(useV2Theme = true, content = content)
}
