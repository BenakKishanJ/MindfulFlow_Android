package com.example.mindfulflow.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.R

@Composable
fun MindfulBubble(
    onClose: () -> Unit,
    onDrag: (Float, Float) -> Unit, // Callback for dragging
    modifier: Modifier = Modifier
) {
    val state = InterventionManager.state.collectAsState().value
    
    val color = when {
        state.ocularStatus == com.example.mindfulflow.OcularHealthStatus.STRAINED -> Color.Red
        state.currentCategory == com.example.mindfulflow.AppCategory.DISTRACTION -> Color.Yellow
        else -> Color.Blue
    }

    Box(
        modifier = modifier
            .size(60.dp)
            .background(color, CircleShape)
            .pointerInput(Unit) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDrag(dragAmount.x, dragAmount.y)
                }
            },
        contentAlignment = Alignment.Center
    ) {
        // Mascot image replacing the Text "Cat"
        // Replace 'cat_util_healthy' with other mascot assets based on state if needed
        Image(
            painter = painterResource(id = R.drawable.cat_util_healthy),
            contentDescription = "Mindful Cat",
            modifier = Modifier.fillMaxSize().clip(CircleShape),
            contentScale = ContentScale.Crop
        )
        
        // Close button
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                .clickable { onClose() }
                .align(Alignment.TopEnd),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Close,
                contentDescription = "Close",
                tint = Color.White,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
