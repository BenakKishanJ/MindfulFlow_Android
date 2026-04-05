package com.example.mindfulflow.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val LightColorScheme = lightColorScheme(
    primary = Cerulean,
    onPrimary = FrozenWater,
    primaryContainer = Cerulean,
    onPrimaryContainer = FrozenWater,
    secondary = WillowGreen,
    onSecondary = Black,
    secondaryContainer = FrozenWater,
    onSecondaryContainer = EyeHealthLabel,
    tertiary = TeaGreen,
    onTertiary = Black,
    tertiaryContainer = TeaGreen,
    onTertiaryContainer = ScreenTimeLabel,
    background = Canvas,
    onBackground = Black,
    surface = Canvas,
    onSurface = Black,
    surfaceVariant = TeaGreen,
    onSurfaceVariant = Black,
    surfaceTint = Color.Unspecified,
    error = DistractionRed,
    onError = Color.White,
    errorContainer = DistractionRed.copy(0.15f),
    onErrorContainer = DistractionRed,
    outline = Border,
    outlineVariant = Border,
    scrim = Black.copy(0.32f),
    inverseSurface = Black,
    inverseOnSurface = Canvas,
    inversePrimary = Cerulean,
)

@Composable
fun MindfulFlowTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = LightColorScheme
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
