package com.example.mindfulflow.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import java.util.concurrent.Executors
import com.example.mindfulflow.ui.theme.SageGreen

@Composable
fun InsightsScreen() {
    val context = LocalContext.current
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    var blinkCount by remember { mutableIntStateOf(0) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var showPreview by remember { mutableStateOf(false) }

    // NEW: Master toggle for the camera tracking. Defaults to false so it doesn't auto-start.
    var isCameraActive by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted -> hasCameraPermission = isGranted }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // NEW: The timer now only ticks up IF the camera is active!
    LaunchedEffect(isCameraActive, hasCameraPermission) {
        if (hasCameraPermission && isCameraActive) {
            while (true) {
                delay(1000L)
                elapsedSeconds++
            }
        }
    }

    val bpm = if (elapsedSeconds > 0) {
        (blinkCount * 60) / elapsedSeconds
    } else {
        0
    }

    val showWarning = elapsedSeconds > 15 && bpm < 12

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "Your Insights",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        if (hasCameraPermission) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    // NEW: Header Row with the LIVE indicator
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Eye Care & Strain",
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )

                        // NEW: The "Hidden" Camera Feed Fix
                        if (isCameraActive) {
                            val cameraModifier = if (showPreview) {
                                Modifier
                                    .fillMaxWidth()
                                    .height(300.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            } else {
                                // The Fix: Shrink it to 1 pixel and make it 100% transparent.
                                // This prevents the Android measurement glitch while keeping the math running!
                                Modifier
                                    .size(1.dp)
                                    .alpha(0f)
                            }

                            // We pass the modifier directly to the feed and remove the Box wrapper
                            CameraPreviewFeed(
                                modifier = cameraModifier,
                                onBlinkDetected = { blinkCount++ }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBox(title = "Total Blinks", value = "$blinkCount")
                        StatBox(title = "Blink Rate", value = "$bpm BPM")
                        StatBox(title = "Time", value = "${elapsedSeconds}s") // Added time to help with testing
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (showWarning) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Icon(Icons.Filled.Warning, "Warning", tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Low blink rate! Take a 20-second break.", color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    } else if (elapsedSeconds > 0) {
                        Text("Your blink rate is healthy.", color = SageGreen, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // NEW: Side-by-side buttons for tracking control and preview toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { isCameraActive = !isCameraActive },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isCameraActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(if (isCameraActive) "Stop" else "Start")
                        }

                        OutlinedButton(
                            onClick = { showPreview = !showPreview },
                            modifier = Modifier.weight(1f),
                            enabled = isCameraActive // Disable preview button if camera is off
                        ) {
                            Text(if (showPreview) "Hide Cam" else "Show Cam")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // NEW: The camera only exists in the UI tree IF isCameraActive is true
            if (isCameraActive) {
                val cameraModifier = if (showPreview) {
                    Modifier.fillMaxWidth().height(300.dp).clip(RoundedCornerShape(16.dp))
                } else {
                    Modifier.size(0.dp)
                }

                Box(modifier = cameraModifier) {
                    CameraPreviewFeed(onBlinkDetected = { blinkCount++ })
                }
            }

        } else {
            // Empty state for no camera permission
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 48.dp)
            ) {
                Icon(
                    Icons.Default.CameraAlt,
                    contentDescription = null,
                    modifier = Modifier.size(48.dp),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                )
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    "Eye tracking unavailable",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    "Enable camera permission in settings to monitor your blink rate and protect your eye health.",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 24.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                    Text("Grant Permission")
                }
            }
        }
    }
}

@Composable
fun StatBox(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

// ... Keep your existing CameraPreviewFeed function exactly the same here ...
@Composable
fun CameraPreviewFeed(modifier: Modifier = Modifier, onBlinkDetected: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val cameraAnalysisExecutor = remember { Executors.newSingleThreadExecutor() }

    AndroidView(
        modifier = modifier, // 2. Use the passed-in modifier here instead of fillMaxSize()
        factory = { ctx ->
            val previewView = PreviewView(ctx)
            val mainExecutor = ContextCompat.getMainExecutor(ctx)

            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()

                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val imageAnalysis = ImageAnalysis.Builder()
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .build()
                    .also { analysisUseCase ->
                        analysisUseCase.setAnalyzer(
                            cameraAnalysisExecutor,
                            BlinkAnalyzer { onBlinkDetected() }
                        )
                    }

                val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageAnalysis)
                } catch (e: Exception) {
                    Log.e("CameraPreview", "Camera binding failed", e)
                }
            }, mainExecutor)

            previewView
        }
    )
}