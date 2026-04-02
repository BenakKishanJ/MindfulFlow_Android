package com.example.mindfulflow.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.mindfulflow.AppCategory
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.OcularHealthStatus
import com.example.mindfulflow.R
import com.example.mindfulflow.ui.theme.DistractionLight
import com.example.mindfulflow.ui.theme.MutedGreen
import com.example.mindfulflow.ui.theme.ProductivityLight
import com.example.mindfulflow.ui.theme.SageGreen
import com.example.mindfulflow.ui.theme.UtilityLight

@Composable
fun MindfulBubble(
    onClose: () -> Unit,
    onDrag: (Float, Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val state = InterventionManager.state.collectAsState().value
    var isExpanded by remember { mutableStateOf(false) }
    
    // Dynamic Color based on App Category
    val color = when (state.currentCategory) {
        AppCategory.DISTRACTION -> DistractionLight
        AppCategory.PRODUCTIVITY -> ProductivityLight
        else -> UtilityLight
    }

    // Select Mascot Image based on Category and Ocular Status
    val mascotRes = when (state.currentCategory) {
        AppCategory.PRODUCTIVITY -> {
            if (state.ocularStatus == OcularHealthStatus.STRAINED) R.drawable.cat_prod_strained
            else R.drawable.cat_prod_healthy
        }
        AppCategory.DISTRACTION -> {
            if (state.ocularStatus == OcularHealthStatus.STRAINED) R.drawable.cat_dist_strained
            else R.drawable.cat_dist_healthy
        }
        else -> { // UTILITY
            if (state.ocularStatus == OcularHealthStatus.STRAINED) R.drawable.cat_util_strained
            else R.drawable.cat_util_healthy
        }
    }

    // Status Text
    val statusText = when (state.ocularStatus) {
        OcularHealthStatus.HEALTHY -> "Healthy"
        OcularHealthStatus.STRAINED -> "Strained"
        OcularHealthStatus.TRACKING -> "Tracking"
        else -> "Unknown"
    }

    if (isExpanded) {
        // Expanded Intervention Hub
        Card(
            modifier = Modifier
                .width(250.dp)
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            elevation = CardDefaults.cardElevation(8.dp),
            colors = CardDefaults.cardColors(containerColor = Color.White)
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header
                Text(
                    text = "Mindful Context",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    color = Color.Black
                )
                Spacer(modifier = Modifier.height(8.dp))

                // Context Details
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("App Category:", color = Color.Gray)
                    Text(
                        text = state.currentCategory.name,
                        fontWeight = FontWeight.Bold,
                        color = if (state.currentCategory == AppCategory.DISTRACTION) Color.Red else Color.Blue
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Blink Rate:", color = Color.Gray)
                    Text(
                        text = "${state.bpm} BPM ($statusText)",
                        fontWeight = FontWeight.Bold,
                        color = if (state.ocularStatus == OcularHealthStatus.STRAINED) Color.Red else Color.Green
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Distraction Time:", color = Color.Gray)
                    Text(
                        text = "${state.distractionTimeMinutes}m",
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Action Buttons
                    Button(
                        onClick = { /* Handle 20-20-20 */ },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = SageGreen)
                    ) {
                        Text("Start 20-20-20 Break")
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { /* Handle Chat */ },
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = MutedGreen)
                    ) {
                        Text("Chat with Coach")
                    }

                Spacer(modifier = Modifier.height(8.dp))
                // Close Button
                IconButton(onClick = { isExpanded = false }) {
                    Icon(Icons.Default.Close, "Close Hub")
                }
            }
        }
    } else {
        // Collapsed Bubble
        Box(
            modifier = modifier
                .size(60.dp)
                .background(color, CircleShape)
                .pointerInput(Unit) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        onDrag(dragAmount.x, dragAmount.y)
                    }
                }
                .clickable { isExpanded = true }, // Click to expand
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = mascotRes),
                contentDescription = "Mindful Cat",
                modifier = Modifier.fillMaxSize().clip(CircleShape),
                contentScale = ContentScale.Crop
            )
            
            // Close button (Small overlay on the bubble)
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
}
