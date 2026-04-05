package com.example.mindfulflow.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.TrendingFlat
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindfulflow.ui.theme.JetBrainsMono
import com.example.mindfulflow.ui.theme.MindfulFlowTheme

/**
 * Direction of a trend indicator on a [StatCard].
 */
enum class TrendDirection {
    Up,
    Down,
    Neutral
}

/**
 * A stat card for displaying a single metric value with an optional trend indicator.
 *
 * @param value The primary metric value (e.g., "4h 23m", "12 BPM")
 * @param label The descriptive label (e.g., "Screen Time", "Blink Rate")
 * @param modifier Modifier applied to the card
 * @param trend Optional trend text (e.g., "+12%", "-5%")
 * @param trendDirection Direction of the trend arrow
 * @param isActive Whether this card is in the "active/featured" state
 * @param trendColor Optional custom color for the trend text/icon
 */
@Composable
fun StatCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier,
    trend: String? = null,
    trendDirection: TrendDirection? = null,
    isActive: Boolean = false,
    trendColor: Color? = null
) {
    BentoCard(isActive = isActive, modifier = modifier) {
        Text(
            text = value,
            fontFamily = JetBrainsMono,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 28.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
        if (trend != null && trendDirection != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                val arrowIcon = when (trendDirection) {
                    TrendDirection.Up -> Icons.Default.ArrowUpward
                    TrendDirection.Down -> Icons.Default.ArrowDownward
                    TrendDirection.Neutral -> Icons.Default.TrendingFlat
                }
                val arrowColor = trendColor ?: when (trendDirection) {
                    TrendDirection.Up -> MaterialTheme.colorScheme.primary
                    TrendDirection.Down -> MaterialTheme.colorScheme.error
                    TrendDirection.Neutral -> MaterialTheme.colorScheme.onSurfaceVariant
                }
                Icon(
                    imageVector = arrowIcon,
                    contentDescription = null,
                    modifier = Modifier.size(14.dp),
                    tint = arrowColor
                )
                Text(
                    text = trend,
                    style = MaterialTheme.typography.labelMedium,
                    color = arrowColor
                )
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F2)
@Composable
private fun StatCardWithTrendPreview() {
    MindfulFlowTheme {
        StatCard(
            value = "4h 23m",
            label = "Screen Time",
            trend = "+12%",
            trendDirection = TrendDirection.Up
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFF5F7F2)
@Composable
private fun StatCardWithoutTrendPreview() {
    MindfulFlowTheme {
        StatCard(
            value = "12 BPM",
            label = "Blink Rate",
            isActive = true
        )
    }
}
