package com.example.mindfulflow.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindfulflow.ui.theme.MindfulFlowTheme

/**
 * Full-screen centered empty state with illustration, title, description, and CTA button.
 *
 * Uses a drawable resource for the illustration (per D-01: PNG/vector drawable assets).
 *
 * @param illustration Drawable resource ID for the illustration
 * @param title Main heading text
 * @param description Supporting description text
 * @param ctaText Text for the call-to-action button
 * @param onCtaClick Callback when CTA button is clicked
 */
@Composable
fun EmptyStateCard(
    @DrawableRes illustration: Int,
    title: String,
    description: String,
    ctaText: String,
    onCtaClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            Image(
                painter = painterResource(id = illustration),
                contentDescription = null,
                modifier = Modifier.size(180.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = title,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )

            Text(
                text = description,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onCtaClick,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            ) {
                Text(ctaText, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}

/**
 * Bento-card variant of empty state for embedding within bento grid layouts.
 *
 * @param title The empty state title
 * @param message The descriptive guidance message
 * @param modifier Modifier applied to the card
 * @param icon Optional icon to display above the title
 * @param actionLabel Optional text for the action button
 * @param onAction Optional callback for the action button
 */
@Composable
fun EmptyStateCardBento(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    BentoCard(isActive = false, modifier = modifier) {
        Column(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                TextButton(onClick = onAction) {
                    Text(text = actionLabel)
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F2)
@Composable
private fun EmptyStateCardWithIconPreview() {
    MindfulFlowTheme {
        EmptyStateCardBento(
            title = "No Data Yet",
            message = "Start tracking to see your insights here.",
            icon = androidx.compose.material.icons.Icons.Default.Info,
            actionLabel = "Start Tracking",
            onAction = {}
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F2)
@Composable
private fun EmptyStateCardSimplePreview() {
    MindfulFlowTheme {
        EmptyStateCardBento(
            title = "No Posture Data",
            message = "Posture tracking data will appear after calibration."
        )
    }
}
