package com.example.mindfulflow.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindfulflow.ui.theme.WillowGreen
import com.example.mindfulflow.ui.theme.Black

@Composable
fun StreakIndicator(
    streak: Int,
    modifier: Modifier = Modifier,
    longestStreak: Int = 0
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .background(
                    if (streak > 0) WillowGreen.copy(alpha = 0.15f)
                    else Black.copy(alpha = 0.08f),
                    RoundedCornerShape(16.dp)
                )
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = null,
                modifier = Modifier.size(18.dp),
                tint = if (streak > 0) WillowGreen else Black.copy(alpha = 0.35f)
            )

            Spacer(modifier = Modifier.width(6.dp))

            Text(
                text = when {
                    streak == 0 -> "Start your streak"
                    streak >= 7 -> "$streak days!"
                    else -> "$streak day streak"
                },
                fontSize = if (streak >= 7) 14.sp else 13.sp,
                fontWeight = if (streak >= 7) FontWeight.SemiBold else FontWeight.Medium,
                color = if (streak > 0) WillowGreen else Black.copy(alpha = 0.35f)
            )
        }
    }
}
