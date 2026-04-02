package com.example.mindfulflow.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ThumbDown
import androidx.compose.material.icons.filled.ThumbUp
import androidx.compose.material.icons.outlined.ThumbDown
import androidx.compose.material.icons.outlined.ThumbUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindfulflow.Recommendation
import com.example.mindfulflow.ui.theme.PrimaryGreen
import com.example.mindfulflow.ui.theme.SageGreen

@Composable
fun RecommendationCard(
    recommendation: Recommendation,
    onFeedback: (String, Boolean) -> Unit,
    onDismiss: () -> Unit,
    onExerciseClick: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    var feedbackGiven by remember { mutableStateOf(false) }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Header row: title + close button
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = recommendation.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        Icons.Default.Close,
                        contentDescription = "Dismiss",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Recommendation message
            Text(
                text = recommendation.message,
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 20.sp
            )

            // Exercise suggestion link (when available)
            if (recommendation.suggestedExerciseTitle != null && recommendation.suggestedExerciseId != null) {
                TextButton(
                    onClick = { onExerciseClick?.invoke(recommendation.suggestedExerciseId) },
                    contentPadding = PaddingValues(horizontal = 0.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "Try: ${recommendation.suggestedExerciseTitle}",
                        color = PrimaryGreen,
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Feedback buttons (thumbs up / down)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        onFeedback(recommendation.id, true)
                        feedbackGiven = true
                    },
                    enabled = !feedbackGiven,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (feedbackGiven) Icons.Filled.ThumbUp else Icons.Outlined.ThumbUp,
                        contentDescription = "Helpful",
                        tint = if (feedbackGiven) SageGreen else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                IconButton(
                    onClick = {
                        onFeedback(recommendation.id, false)
                        feedbackGiven = true
                    },
                    enabled = !feedbackGiven,
                    modifier = Modifier.size(24.dp)
                ) {
                    Icon(
                        imageVector = if (feedbackGiven) Icons.Filled.ThumbDown else Icons.Outlined.ThumbDown,
                        contentDescription = "Not helpful",
                        tint = if (feedbackGiven) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun RecommendationLoadingCard(modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(24.dp),
                strokeWidth = 2.dp,
                color = SageGreen
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = "Getting a suggestion...",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
