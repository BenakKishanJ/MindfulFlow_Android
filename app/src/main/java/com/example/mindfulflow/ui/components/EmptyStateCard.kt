package com.example.mindfulflow.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mindfulflow.ui.theme.MindfulFlowTheme

/**
 * An empty state card for displaying guidance when no tracking data exists.
 *
 * Spans full width by default. Shows an optional icon, title, message, and action button.
 *
 * @param title The empty state title
 * @param message The descriptive guidance message
 * @param modifier Modifier applied to the card
 * @param icon Optional icon to display above the title
 * @param actionLabel Optional text for the action button
 * @param onAction Optional callback for the action button (shown only when both actionLabel and onAction are non-null)
 */
@Composable
fun EmptyStateCard(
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
        EmptyStateCard(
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
        EmptyStateCard(
            title = "No Posture Data",
            message = "Posture tracking data will appear after calibration."
        )
    }
}
