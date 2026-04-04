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
import com.example.mindfulflow.ui.theme.WillowGreen
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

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
                        .background(WillowGreen, CircleShape),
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

    // 1. Initialize ExoPlayer. 'remember' ensures we don't recreate it on every tiny UI change
    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(MediaItem.fromUri(exercise.videoUrl))
            prepare()
            playWhenReady = true // Autoplay!
        }
    }

    // 2. The crucial lifecycle block. This cleans up memory when the dialog closes.
    DisposableEffect(exoPlayer) {
        // Here is the "Skip-Friendly" completion logic!
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    onExerciseCompleted()
                }
            }
        }

        exoPlayer.addListener(listener)

        // onDispose runs exactly when the user clicks 'Close'
        onDispose {
            exoPlayer.removeListener(listener)
            exoPlayer.release() // CRITICAL: Frees up the phone's hardware decoder!
        }
    }

    // 3. Draw the full-screen dialog over the app
    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false) // Makes it truly full screen
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            // AndroidView bridges the old Android XML Views (PlayerView) into Jetpack Compose
            AndroidView(
                factory = { ctx ->
                    PlayerView(ctx).apply {
                        player = exoPlayer
                    }
                },
                modifier = Modifier.fillMaxSize()
            )

            // Close Button overlay
            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .background(Color.Black.copy(alpha = 0.5f), CircleShape)
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Close", tint = Color.White)
            }

            // Title overlay
            Text(
                text = exercise.title,
                color = Color.White,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(32.dp)
            )
        }
    }
}