package com.example.mindfulflow.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.mindfulflow.ui.theme.MindfulFlowTheme

/**
 * A reusable bento card container with 24dp rounded corners and solid color backgrounds.
 *
 * Cards come in two visual states:
 * - **Inactive** (default): Uses `secondaryContainer` (FrozenWater) — for standard content cards
 * - **Active**: Uses `surfaceVariant` (TeaGreen) — for featured/selected cards
 *
 * No elevation, no borders, no gradients — solid color only.
 *
 * @param modifier Modifier applied to the Surface
 * @param isActive Whether this card is in the "active/featured" state
 * @param content The card content, scoped to ColumnScope for layout flexibility
 */
@Composable
fun BentoCard(
    modifier: Modifier = Modifier,
    isActive: Boolean = false,
    content: @Composable ColumnScope.() -> Unit
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = if (isActive) {
            androidx.compose.material3.MaterialTheme.colorScheme.surfaceVariant
        } else {
            androidx.compose.material3.MaterialTheme.colorScheme.secondaryContainer
        }
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            content = content
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F2)
@Composable
private fun BentoCardInactivePreview() {
    MindfulFlowTheme {
        BentoCard(isActive = false) {
            androidx.compose.material3.Text("Inactive Card")
            androidx.compose.material3.Text("Secondary content goes here")
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F2)
@Composable
private fun BentoCardActivePreview() {
    MindfulFlowTheme {
        BentoCard(isActive = true) {
            androidx.compose.material3.Text("Active Card")
            androidx.compose.material3.Text("Featured content goes here")
        }
    }
}
