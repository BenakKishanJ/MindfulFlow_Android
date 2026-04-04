package com.example.mindfulflow.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Help
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindfulflow.PostureStatus
import com.example.mindfulflow.ui.theme.DistractionRed
import com.example.mindfulflow.ui.theme.PostureFairWarning
import com.example.mindfulflow.ui.theme.WillowGreen

// --- Compact inline indicator (icon + label) ---

@Composable
fun PostureStatusIndicator(
    status: PostureStatus,
    modifier: Modifier = Modifier
) {
    val (icon, label, color) = when (status) {
        PostureStatus.GOOD -> Triple(Icons.Default.CheckCircle, "Good", WillowGreen)
        PostureStatus.FAIR -> Triple(Icons.Default.Warning, "Fair", PostureFairWarning)
        PostureStatus.POOR -> Triple(Icons.Default.Error, "Poor", DistractionRed)
        PostureStatus.UNKNOWN -> Triple(Icons.Default.Help, "Unknown", Color.Gray)
    }

    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = color,
            modifier = Modifier.size(16.dp)
        )
        Text(
            text = label,
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = color
        )
    }
}

// --- Larger badge for settings/calibration screens ---

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)

@Composable
fun PostureStatusBadge(
    status: PostureStatus,
    modifier: Modifier = Modifier
) {
    val (icon, label, bgColor, textColor) = when (status) {
        PostureStatus.GOOD -> Quadruple(Icons.Default.CheckCircle, "Good", WillowGreen.copy(alpha = 0.15f), WillowGreen)
        PostureStatus.FAIR -> Quadruple(Icons.Default.Warning, "Fair", PostureFairWarning.copy(alpha = 0.15f), PostureFairWarning)
        PostureStatus.POOR -> Quadruple(Icons.Default.Error, "Poor", DistractionRed.copy(alpha = 0.15f), DistractionRed)
        PostureStatus.UNKNOWN -> Quadruple(Icons.Default.Help, "Unknown", Color.Gray.copy(alpha = 0.15f), Color.Gray)
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = bgColor),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
        }
    }
}
