package com.example.mindfulflow.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.mindfulflow.ui.theme.PrimaryGreen
import kotlinx.coroutines.delay

/**
 * A subtle encouragement animation that plays once when the user stays within their daily limit.
 *
 * Shows a green circle that expands and fades, with a checkmark that draws in with a spring scale.
 * Auto-hides after the animation completes (~2 seconds).
 */
@Composable
fun EncouragementAnimation(
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
    circleColor: Color = PrimaryGreen.copy(alpha = 0.15f),
    checkmarkColor: Color = PrimaryGreen,
    onAnimationComplete: () -> Unit = {}
) {
    // Circle scale: 0f -> 1f (expands from center)
    val circleScale = remember { Animatable(0f) }
    // Circle alpha: 0f -> 1f -> 0f (fade in, then fade out)
    val circleAlpha = remember { Animatable(0f) }
    // Checkmark scale: 0f -> 1f with slight overshoot (spring-like)
    val checkmarkScale = remember { Animatable(0f) }
    // Checkmark alpha: 0f -> 1f -> 0f
    val checkmarkAlpha = remember { Animatable(0f) }

    var animationStarted by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        if (animationStarted) return@LaunchedEffect
        animationStarted = true

        // Phase 1: Circle expands and fades in
        circleScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 400)
        )
        circleAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 300)
        )

        // Phase 2: Checkmark scales in with slight delay
        delay(200)
        checkmarkScale.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 400)
        )
        checkmarkAlpha.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 300)
        )

        // Phase 3: Hold briefly, then fade everything out
        delay(800)
        circleAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 500)
        )
        checkmarkAlpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 500)
        )

        onAnimationComplete()
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val canvasSize = size.toPx()
            val circleRadius = (canvasSize / 2) * 0.85f * circleScale.value

            // Draw expanding green circle
            drawCircle(
                color = circleColor.copy(alpha = circleColor.alpha * circleAlpha.value),
                radius = circleRadius,
                center = Offset(canvasSize / 2, canvasSize / 2)
            )

            // Draw checkmark path with scale
            if (checkmarkAlpha.value > 0f) {
                val checkmarkPath = Path().apply {
                    val cx = canvasSize / 2
                    val cy = canvasSize / 2
                    val s = canvasSize * 0.18f * checkmarkScale.value

                    // Checkmark shape: left-bottom to center, then to right-top
                    moveTo(cx - s, cy)
                    lineTo(cx - s * 0.3f, cy + s * 0.7f)
                    lineTo(cx + s, cy - s * 0.5f)
                }

                drawPath(
                    path = checkmarkPath,
                    color = checkmarkColor.copy(alpha = checkmarkAlpha.value),
                    style = Stroke(
                        width = 4.dp.toPx(),
                        cap = androidx.compose.ui.graphics.StrokeCap.Round,
                        join = androidx.compose.ui.graphics.StrokeJoin.Round
                    )
                )
            }
        }
    }
}
