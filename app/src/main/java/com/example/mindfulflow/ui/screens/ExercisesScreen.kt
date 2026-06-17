package com.example.mindfulflow.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindfulflow.ui.theme.*

@Composable
fun ExercisesScreen(
    viewModel: ExerciseViewModel = viewModel(),
    highlightedExerciseId: String? = null
) {
    // 1. Observe the list of exercises
    val exercises by viewModel.exercises.collectAsState()

    // Group them by category so we can draw horizontal rows for each!
    val groupedExercises = exercises.groupBy { it.category }

    // 2. State to track if a video should be playing
    var playingExercise by remember { mutableStateOf<Exercise?>(null) }

    // 3. Auto-open highlighted exercise from notification deep link
    LaunchedEffect(highlightedExerciseId, exercises) {
        if (highlightedExerciseId != null && exercises.isNotEmpty()) {
            val exercise = exercises.find { it.id == highlightedExerciseId }
            if (exercise != null) {
                playingExercise = exercise
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(top = 16.dp)
    ) {
        Text(
            text = "Wellness Exercises",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding( 16.dp )
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 80.dp) // Leave space for the bottom nav bar
        ) {
            groupedExercises.forEach { (category, exerciseList) ->
                item {
                    Text(
                        text = category,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    )
                }

                item {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = 16.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(bottom = 24.dp)
                    ) {
                        items(exerciseList) { exercise ->
                            ExerciseCard(
                                exercise = exercise,
                                onClick = { playingExercise = exercise }
                            )
                        }
                    }
                }
            }
        }
    }

    // 3. The Video Player Popup
    if (playingExercise != null) {
        VideoPlayerDialog(
            exercise = playingExercise!!,
            onClose = { playingExercise = null },
            onExerciseCompleted = {
                viewModel.markExerciseComplete(playingExercise!!.id)
            }
        )
    }
}

// --- UI COMPONENTS ---

@Composable
fun ExerciseCard(exercise: Exercise, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(200.dp)
            .height(140.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                // Play Icon
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.PlayArrow, contentDescription = "Play", tint = Color.White)
                }

                // Details
                Column {
                    Text(
                        text = exercise.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        maxLines = 2,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${exercise.durationMin} mins",
                        fontSize = 14.sp,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // The Completion Badge
            if (exercise.isCompleted) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(12.dp)
                        .size(24.dp)
                        .background(MaterialTheme.colorScheme.secondary, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Filled.Check, contentDescription = "Completed", tint = Color.White, modifier = Modifier.size(16.dp))
                }
            }
        }
    }
}

@Composable
fun VideoPlayerDialog(
    exercise: Exercise,
    onClose: () -> Unit,
    onExerciseCompleted: () -> Unit
) {
    val context = LocalContext.current

    // Open YouTube app with the video URL
    DisposableEffect(exercise.youtubeUrl) {
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(exercise.youtubeUrl))
            intent.setPackage("com.google.android.youtube")
            context.startActivity(intent)
        } catch (e: Exception) {
            // If YouTube app not available, try generic browser
            try {
                val browserIntent = android.content.Intent(android.content.Intent.ACTION_VIEW, android.net.Uri.parse(exercise.youtubeUrl))
                context.startActivity(browserIntent)
            } catch (e2: Exception) {
                // Ignore - can't open video
            }
        }
        onDispose { }
    }

    // Show a simple dialog indicating video is opening
    Dialog(
        onDismissRequest = {
            onClose()
            onExerciseCompleted()
        }
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp)
                .background(MaterialTheme.colorScheme.surface, RoundedCornerShape(16.dp))
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CircularProgressIndicator()
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "Opening YouTube...",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = exercise.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(16.dp))
                TextButton(onClick = {
                    onClose()
                    onExerciseCompleted()
                }) {
                    Text("Close")
                }
            }
        }
    }
}