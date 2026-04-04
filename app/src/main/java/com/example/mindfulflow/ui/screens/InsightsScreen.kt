package com.example.mindfulflow.ui.screens

import android.Manifest
import android.annotation.SuppressLint
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.BarChart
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindfulflow.ui.theme.WillowGreen
import com.example.mindfulflow.ui.theme.Cerulean
import com.example.mindfulflow.ui.theme.Black
import com.example.mindfulflow.ui.theme.DistractionRed
import com.example.mindfulflow.ui.theme.PostureFairWarning
import com.example.mindfulflow.ui.theme.Border
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.PostureStatus
import com.example.mindfulflow.detection.MergedCameraAnalyzer
import com.example.mindfulflow.engine.PostureFusionEngine
import com.example.mindfulflow.sensors.ImuTiltSensor
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberColumnCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.layer.rememberLineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.columnSeries
import com.patrykandpatrick.vico.compose.cartesian.data.lineSeries
import kotlinx.coroutines.delay
import java.util.concurrent.Executors

@Composable
fun InsightsScreen(
    analyticsViewModel: AnalyticsViewModel = viewModel()
) {
    val context = LocalContext.current

    // 1. Analytics state from ViewModel
    val dailyAggregates by analyticsViewModel.dailyAggregates.collectAsState()
    val selectedTimeSpan by analyticsViewModel.selectedTimeSpan.collectAsState()
    val isLoading by analyticsViewModel.isLoading.collectAsState()
    val screenTimeComparison = analyticsViewModel.screenTimeComparison
    val blinkRateComparison = analyticsViewModel.blinkRateComparison
    val eyeHealthConfidence = analyticsViewModel.eyeHealthConfidence

    // 2. Camera state (existing logic preserved)
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var blinkCount by remember { mutableIntStateOf(0) }
    var elapsedSeconds by remember { mutableIntStateOf(0) }
    var showPreview by remember { mutableStateOf(false) }
    var isCameraActive by remember { mutableStateOf(false) }

    // Posture debug state
    var postureEulerX by remember { mutableFloatStateOf(0f) }
    var postureEulerY by remember { mutableFloatStateOf(0f) }
    var postureEulerZ by remember { mutableFloatStateOf(0f) }
    var postureIPD by remember { mutableFloatStateOf(0f) }
    var postureFusedAngle by remember { mutableFloatStateOf(0f) }
    var postureImuTilt by remember { mutableFloatStateOf(0f) }
    var postureConfidence by remember { mutableFloatStateOf(0f) }
    var postureSource by remember { mutableStateOf("unknown") }
    var postureIsFHP by remember { mutableStateOf(false) }
    var postureFaceDetected by remember { mutableStateOf(false) }
    var postureReadingCount by remember { mutableIntStateOf(0) }
    var showPosturePreview by remember { mutableStateOf(false) }
    var isPostureCameraActive by remember { mutableStateOf(false) }
    var postureElapsedSeconds by remember { mutableIntStateOf(0) }

    // Real fusion engine for debug card
    val debugFusionEngine = remember { PostureFusionEngine() }
    val debugImuSensor = remember { ImuTiltSensor(context) }
    val debugFusedReading by debugFusionEngine.fusedPosture.collectAsState()

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { isGranted -> hasCameraPermission = isGranted }
    )

    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    // Timer only ticks when camera is active
    LaunchedEffect(isCameraActive, hasCameraPermission) {
        if (hasCameraPermission && isCameraActive) {
            while (true) {
                delay(1000L)
                elapsedSeconds++
            }
        }
    }

    // Posture camera timer
    LaunchedEffect(isPostureCameraActive, hasCameraPermission) {
        if (hasCameraPermission && isPostureCameraActive) {
            debugFusionEngine.reset()
            debugImuSensor.startListening { tiltDegrees ->
                debugFusionEngine.onImuReading(tiltDegrees)
            }
            while (true) {
                delay(1000L)
                postureElapsedSeconds++
            }
        } else {
            debugImuSensor.stopListening()
            debugFusionEngine.reset()
        }
    }

    // Update debug UI from fusion engine readings
    LaunchedEffect(debugFusedReading) {
        postureFusedAngle = debugFusedReading.fusedAngleX
        postureConfidence = debugFusedReading.confidence
        postureSource = debugFusedReading.source
        postureIsFHP = debugFusedReading.isForwardHeadPosture
        postureImuTilt = debugImuSensor.lastTilt ?: 0f
    }

    // Observe InterventionManager for real-time posture status
    val interventionState by InterventionManager.state.collectAsState()

    val bpm = if (elapsedSeconds > 0) {
        (blinkCount * 60) / elapsedSeconds
    } else {
        0
    }

    val showWarning = elapsedSeconds > 15 && bpm < 12

    // 3. Main layout
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState())
    ) {
        // --- HEADER ---
        Text(
            text = "Your Insights",
            fontSize = 28.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // --- ANALYTICS SECTION ---
        // Timeframe selector
        AnalyticsTimeSpanSelector(
            selectedSpan = selectedTimeSpan,
            onSpanSelected = { analyticsViewModel.setTimeSpan(it) }
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Charts or loading/empty state
        when {
            isLoading -> {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = WillowGreen)
                }
            }

            dailyAggregates.isEmpty() -> {
                AnalyticsEmptyState()
            }

            else -> {
                // Screen Time Bar Chart
                ScreenTimeBarChart(
                    entries = analyticsViewModel.screenTimeEntries
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Blink Rate Line Chart
                BlinkRateLineChart(
                    entries = analyticsViewModel.blinkRateEntries,
                    confidence = eyeHealthConfidence
                )

                // --- INSIGHTS SECTION ---
                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "Insights",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )

                // Screen Time comparison card
                InsightCard(
                    title = "Screen Time",
                    comparison = screenTimeComparison,
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Blink Rate comparison card with confidence badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    InsightCard(
                        title = "Blink Rate",
                        comparison = blinkRateComparison,
                        modifier = Modifier.weight(1f)
                    )
                    ConfidenceBadge(
                        confidence = eyeHealthConfidence,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // --- CAMERA SECTION (preserved, now below charts) ---
        if (hasCameraPermission) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {

                    // Header with confidence badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Eye Care & Strain",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            ConfidenceBadge(confidence = eyeHealthConfidence)
                        }

                        if (isCameraActive) {
                            val cameraModifier = if (showPreview) {
                                Modifier
                                    .fillMaxWidth()
                                    .height(300.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            } else {
                                Modifier
                                    .size(1.dp)
                                    .alpha(0f)
                            }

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
                        StatBox(title = "Time", value = "${elapsedSeconds}s")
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
                        Text("Your blink rate is healthy.", color = WillowGreen, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Control buttons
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
                            enabled = isCameraActive
                        ) {
                            Text(if (showPreview) "Hide Cam" else "Show Cam")
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // --- POSTURE MONITORING DEBUG CARD ---
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    // Header with posture status badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Posture Monitoring",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )
                            // Real-time posture status badge
                            val (statusLabel, statusColor) = when (interventionState.postureStatus) {
                                PostureStatus.GOOD -> "Good" to WillowGreen
                                PostureStatus.FAIR -> "Fair" to Color(0xFFFFA726)
                                PostureStatus.POOR -> "Poor" to DistractionRed
                                PostureStatus.UNKNOWN -> "Unknown" to Color.Gray
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = statusColor.copy(alpha = 0.15f)
                            ) {
                                Text(
                                    text = statusLabel,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = statusColor
                                )
                            }
                        }

                        if (isPostureCameraActive) {
                            val cameraModifier = if (showPosturePreview) {
                                Modifier
                                    .fillMaxWidth()
                                    .height(300.dp)
                                    .clip(RoundedCornerShape(16.dp))
                            } else {
                                Modifier
                                    .size(1.dp)
                                    .alpha(0f)
                            }

                            PostureCameraPreview(
                                modifier = cameraModifier,
                                onPostureReading = { eulerX, eulerY, eulerZ, ipd, _ ->
                                    debugFusionEngine.onCameraReading(eulerX, eulerY, eulerZ, ipd, System.currentTimeMillis())
                                    postureEulerX = eulerX ?: 0f
                                    postureEulerY = eulerY ?: 0f
                                    postureEulerZ = eulerZ ?: 0f
                                    postureIPD = ipd
                                    postureFaceDetected = eulerX != null
                                    postureReadingCount++
                                }
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Euler angle stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBox(title = "Euler X", value = String.format("%.1f°", postureEulerX))
                        StatBox(title = "Euler Y", value = String.format("%.1f°", postureEulerY))
                        StatBox(title = "Euler Z", value = String.format("%.1f°", postureEulerZ))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // IMU + Fused stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBox(title = "IMU Tilt", value = String.format("%.1f°", postureImuTilt))
                        StatBox(title = "Fused", value = String.format("%.1f°", postureFusedAngle))
                        StatBox(title = "Conf", value = String.format("%.0f%%", postureConfidence * 100f))
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // IPD and FHP stats
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBox(title = "IPD", value = String.format("%.1fpx", postureIPD))
                        StatBox(title = "Source", value = postureSource)
                        StatBox(title = "FHP", value = if (postureIsFHP) "Yes" else "No")
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Secondary stats row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        StatBox(title = "Readings", value = "$postureReadingCount")
                        StatBox(title = "Time", value = "${postureElapsedSeconds}s")
                        StatBox(title = "Face", value = if (postureFaceDetected) "Yes" else "No")
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Posture guidance
                    if (postureReadingCount > 0) {
                        val guidance = when {
                            postureEulerX < -30 -> "⚠ Significant forward head tilt detected"
                            postureEulerX < -20 -> "⚠ Moderate slouch — lift your chin"
                            postureEulerX < -15 -> "Fair posture — try sitting up straighter"
                            postureEulerX > -15 -> "✓ Good posture!"
                            else -> "Neutral head position"
                        }
                        Text(
                            text = guidance,
                            color = if (postureEulerX > -15) WillowGreen else MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Control buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { isPostureCameraActive = !isPostureCameraActive },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isPostureCameraActive) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
                            )
                        ) {
                            Text(if (isPostureCameraActive) "Stop" else "Start")
                        }

                        OutlinedButton(
                            onClick = { showPosturePreview = !showPosturePreview },
                            modifier = Modifier.weight(1f),
                            enabled = isPostureCameraActive
                        ) {
                            Text(if (showPosturePreview) "Hide Cam" else "Show Cam")
                        }
                    }
                }
            }
        } else {
            // No camera permission state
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

// --- ANALYTICS COMPONENTS ---

@Composable
fun AnalyticsTimeSpanSelector(
    selectedSpan: TimeSpan,
    onSpanSelected: (TimeSpan) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.surfaceVariant, RoundedCornerShape(50)),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        TimeSpan.entries.forEach { span ->
            val isSelected = span == selectedSpan
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(50))
                    .background(if (isSelected) WillowGreen else Color.Transparent)
                    .clickable { onSpanSelected(span) }
                    .padding(vertical = 12.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = span.name.lowercase().replaceFirstChar { it.uppercase() },
                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                )
            }
        }
    }
}

@Composable
fun ScreenTimeBarChart(entries: List<Pair<String, Long>>) {
    if (entries.isEmpty()) return

    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(entries) {
        modelProducer.runTransaction {
            columnSeries {
                series(entries.map { it.second.toFloat() / (1000f * 60f * 60f) }) // Convert ms to hours
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Screen Time",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            val totalMs = entries.sumOf { it.second }
            val totalHours = totalMs / (1000f * 60f * 60f)
            Text(
                text = String.format("%.1f hrs total", totalHours),
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                CartesianChartHost(
                    rememberCartesianChart(
                        rememberColumnCartesianLayer(),
                        startAxis = VerticalAxis.rememberStart(),
                        bottomAxis = HorizontalAxis.rememberBottom(),
                    ),
                    modelProducer,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Date labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                entries.forEach { (label, _) ->
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun BlinkRateLineChart(entries: List<Pair<String, Float>>, confidence: EyeConfidence = EyeConfidence.TRACKING) {
    if (entries.isEmpty()) return

    val modelProducer = remember { CartesianChartModelProducer() }

    LaunchedEffect(entries) {
        modelProducer.runTransaction {
            lineSeries {
                series(entries.map { it.second })
            }
        }
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = "Blink Rate",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )

            if (confidence == EyeConfidence.TRACKING) {
                Text(
                    text = "Collecting data...",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                val avgRate = if (entries.isNotEmpty()) {
                    entries.map { it.second }.average().toFloat()
                } else {
                    0f
                }
                Text(
                    text = String.format("%.1f blinks/min avg", avgRate),
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
            ) {
                CartesianChartHost(
                    rememberCartesianChart(
                        rememberLineCartesianLayer(),
                        startAxis = VerticalAxis.rememberStart(),
                        bottomAxis = HorizontalAxis.rememberBottom(),
                    ),
                    modelProducer,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Date labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                entries.forEach { (label, _) ->
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun AnalyticsEmptyState() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 32.dp, horizontal = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                Icons.Default.BarChart,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = Cerulean
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "No analytics data yet",
                fontSize = 18.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Tracking data will appear here after a day of use. Keep using your phone normally and check back tomorrow.",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                textAlign = TextAlign.Center
            )
        }
    }
}

// --- EXISTING CAMERA COMPONENTS (preserved) ---

@Composable
fun StatBox(title: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = title, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(text = value, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Composable
fun CameraPreviewFeed(modifier: Modifier = Modifier, onBlinkDetected: () -> Unit) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val cameraAnalysisExecutor = remember { Executors.newSingleThreadExecutor() }

    AndroidView(
        modifier = modifier,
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

// --- INSIGHT & CONFIDENCE COMPONENTS ---

@Composable
fun PostureCameraPreview(
    modifier: Modifier = Modifier,
    onPostureReading: (Float?, Float?, Float?, Float, Long) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }
    val cameraAnalysisExecutor = remember { Executors.newSingleThreadExecutor() }

    AndroidView(
        modifier = modifier,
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
                            PostureOnlyAnalyzer(onPostureReading)
                        )
                    }

                val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(lifecycleOwner, cameraSelector, preview, imageAnalysis)
                } catch (e: Exception) {
                    Log.e("PostureCameraPreview", "Camera binding failed", e)
                }
            }, mainExecutor)

            previewView
        }
    )
}

/**
 * Standalone posture analyzer for debug/testing — only extracts Euler angles,
 * no blink detection. Used in the Insights debug card.
 */
class PostureOnlyAnalyzer(
    private val onPostureReading: (Float?, Float?, Float?, Float, Long) -> Unit
) : ImageAnalysis.Analyzer {

    private val faceDetectorOptions = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
        .setContourMode(FaceDetectorOptions.CONTOUR_MODE_NONE)
        .build()
    private val faceDetector = FaceDetection.getClient(faceDetectorOptions)

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        faceDetector.process(inputImage)
            .addOnSuccessListener { faces ->
                if (faces.isNotEmpty()) {
                    val face = faces[0]
                    val ipd = extractIPD(face)
                    onPostureReading(
                        face.headEulerAngleX,
                        face.headEulerAngleY,
                        face.headEulerAngleZ,
                        ipd,
                        System.currentTimeMillis()
                    )
                } else {
                    onPostureReading(null, null, null, 0f, System.currentTimeMillis())
                }
            }
            .addOnCompleteListener {
                imageProxy.close()
            }
    }

    private fun extractIPD(face: com.google.mlkit.vision.face.Face): Float {
        val leftEye = face.getLandmark(4) // LEFT_EYE
        val rightEye = face.getLandmark(3) // RIGHT_EYE
        return if (leftEye != null && rightEye != null) {
            val dx = leftEye.position.x - rightEye.position.x
            val dy = leftEye.position.y - rightEye.position.y
            kotlin.math.sqrt((dx * dx + dy * dy).toDouble()).toFloat()
        } else {
            0f
        }
    }
}

@Composable
fun InsightCard(
    title: String,
    comparison: ComparisonResult?,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = title,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(8.dp))

            if (comparison == null) {
                Text(
                    text = "Calculating...",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            } else {
                // Direction arrow with color coding
                val arrowColor = if (comparison.isImprovement) WillowGreen else DistractionRed
                val arrowSign = if (comparison.isImprovement) comparison.direction else comparison.direction

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = arrowSign,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = arrowColor
                    )
                    Text(
                        text = String.format("%+.1f%%", comparison.differencePercent),
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = arrowColor
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "${comparison.todayValue} vs ${comparison.averageValue}",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "vs 7-day avg",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun ConfidenceBadge(
    confidence: EyeConfidence,
    modifier: Modifier = Modifier
) {
    val (backgroundColor, textColor, label) = when (confidence) {
        EyeConfidence.HIGH -> Triple(
            WillowGreen.copy(alpha = 0.15f),
            WillowGreen,
            "High confidence"
        )
        EyeConfidence.LOW -> Triple(
            DistractionRed.copy(alpha = 0.15f),
            DistractionRed,
            "Low confidence"
        )
        EyeConfidence.TRACKING -> Triple(
            Black.copy(alpha = 0.08f),
            Black.copy(alpha = 0.5f),
            "Collecting data..."
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = backgroundColor
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = textColor
        )
    }
}
