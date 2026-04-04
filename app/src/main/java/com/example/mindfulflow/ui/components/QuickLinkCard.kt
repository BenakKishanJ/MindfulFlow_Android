package com.example.mindfulflow.ui.components

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mindfulflow.ui.theme.MindfulFlowTheme

/**
 * A quick link card for navigation shortcuts in bento grids.
 *
 * Shows an icon, label, and trailing chevron. Tapping triggers the onClick callback.
 *
 * @param icon The leading icon for this link
 * @param label The text label
 * @param modifier Modifier applied to the card
 * @param onClick Callback when the card is tapped
 * @param isActive Whether this card is in the "active/featured" state
 */
@Composable
fun QuickLinkCard(
    icon: ImageVector,
    label: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    isActive: Boolean = false
) {
    BentoCard(isActive = isActive, modifier = modifier.clickable(onClick = onClick)) {
        Row(
            modifier = Modifier,
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp),
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                contentDescription = null,
                modifier = Modifier.size(20.dp),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F2)
@Composable
private fun QuickLinkCardPreview() {
    MindfulFlowTheme {
        QuickLinkCard(
            icon = Icons.AutoMirrored.Filled.ArrowForward,
            label = "Screen Time",
            onClick = {}
        )
    }
}
