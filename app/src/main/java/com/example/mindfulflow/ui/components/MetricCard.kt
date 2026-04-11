package com.example.mindfulflow.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * A metric card for displaying prominent values with semantic colors.
 *
 * @param value The primary metric value (e.g., "4h 23m", "14/min")
 * @param label The descriptive label (e.g., "Today's Screen Time", "Blink Rate")
 * @param containerColor Background color for the card
 * @param labelColor Color for the label text
 * @param modifier Modifier applied to the card
 */
@Composable
fun MetricCard(
    value: String,
    label: String,
    containerColor: Color,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                fontSize = 14.sp,
                color = labelColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

/**
 * A row-level metric card for side-by-side display (smaller variant).
 *
 * @param value The primary metric value (e.g., "14/min", "Good")
 * @param label The descriptive label (e.g., "Blink Rate", "Posture")
 * @param containerColor Background color for the card
 * @param labelColor Color for the label text
 * @param modifier Modifier applied to the card
 */
@Composable
fun MetricRowCard(
    value: String,
    label: String,
    containerColor: Color,
    labelColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = value,
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.Black
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                color = labelColor,
                fontWeight = FontWeight.Medium
            )
        }
    }
}