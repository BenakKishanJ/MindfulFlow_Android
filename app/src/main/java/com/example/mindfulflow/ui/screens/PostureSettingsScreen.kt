package com.example.mindfulflow.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mindfulflow.InterventionManager
import com.example.mindfulflow.ui.components.PostureStatusBadge
import com.example.mindfulflow.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostureSettingsScreen(
    viewModel: PostureViewModel = viewModel(),
    onNavigateBack: () -> Unit = {},
    onStartCalibration: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val settingsState by viewModel.settingsState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Posture Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Posture toggle card
            PostureToggleCard(
                isEnabled = settingsState.isEnabled,
                isCalibrated = settingsState.isCalibrated,
                onToggle = { viewModel.togglePosture(it) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Current status card (only if calibrated)
            if (settingsState.isCalibrated) {
                CurrentStatusCard(
                    baselineEulerX = settingsState.baselineEulerX,
                    goodThreshold = settingsState.goodThreshold,
                    fairThreshold = settingsState.fairThreshold
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            // 3. Calibration card
            CalibrationCard(
                isCalibrated = settingsState.isCalibrated,
                baselineEulerX = settingsState.baselineEulerX,
                onStartCalibration = {
                    viewModel.resetCalibration()
                    onStartCalibration()
                },
                onReCalibrate = {
                    viewModel.resetCalibration()
                    onStartCalibration()
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 4. Threshold settings card
            ThresholdsCard(
                initialGood = settingsState.goodThreshold,
                initialFair = settingsState.fairThreshold,
                onSave = { good, fair -> viewModel.saveThresholds(good, fair) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 5. Quiet hours card
            QuietHoursCard(
                initialStart = settingsState.quietHoursStart,
                initialEnd = settingsState.quietHoursEnd,
                onSave = { start, end -> viewModel.saveQuietHours(start, end) }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 6. Weekly report card
            WeeklyReportCard(
                isEnabled = settingsState.isWeeklyReportEnabled,
                onToggle = { viewModel.toggleWeeklyReport(it) }
            )

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// --- Posture Toggle Card ---

@Composable
private fun PostureToggleCard(
    isEnabled: Boolean,
    isCalibrated: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        "Posture Monitoring",
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        "Detect slouching and alert you to improve posture",
                        fontSize = 13.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(
                    checked = isEnabled,
                    enabled = isCalibrated,
                    onCheckedChange = onToggle
                )
            }

            if (!isCalibrated) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    "Calibration required — complete calibration below to enable monitoring",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.Medium
                )
            }
        }
    }
}

// --- Current Status Card ---

@Composable
private fun CurrentStatusCard(
    baselineEulerX: Float?,
    goodThreshold: Float,
    fairThreshold: Float
) {
    val postureState by InterventionManager.state.collectAsState()

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Current Status",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            PostureStatusBadge(
                status = postureState.postureStatus,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Spacer(modifier = Modifier.height(12.dp))

            baselineEulerX?.let { baseline ->
                Text(
                    "Baseline: ${String.format("%.1f", baseline)}\u00B0",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                "Good: <${goodThreshold.toInt()}\u00B0, Fair: <${fairThreshold.toInt()}\u00B0",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// --- Calibration Card ---

@Composable
private fun CalibrationCard(
    isCalibrated: Boolean,
    baselineEulerX: Float?,
    onStartCalibration: () -> Unit,
    onReCalibrate: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Calibration",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(12.dp))

            if (isCalibrated) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Default.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Calibrated",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Medium,
                            color = MaterialTheme.colorScheme.secondary
                        )
                        baselineEulerX?.let { baseline ->
                            Text(
                                "Baseline: ${String.format("%.1f", baseline)}\u00B0",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = onReCalibrate,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Re-calibrate")
                }
            } else {
                Text(
                    "Calibration required",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(12.dp))

                Button(
                    onClick = onStartCalibration,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Start Calibration")
                }
            }
        }
    }
}

// --- Thresholds Card ---

@Composable
private fun ThresholdsCard(
    initialGood: Float,
    initialFair: Float,
    onSave: (Float, Float) -> Unit
) {
    var goodSlider by remember { mutableFloatStateOf(initialGood) }
    var fairSlider by remember { mutableFloatStateOf(initialFair) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Sensitivity",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Good threshold slider
            Text(
                "Good posture: < ${goodSlider.toInt()}° from baseline",
                fontSize = 14.sp,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium
            )
            Slider(
                value = goodSlider,
                onValueChange = { goodSlider = it },
                valueRange = 5f..25f,
                steps = 19
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Fair threshold slider
            Text(
                "Fair posture: < ${fairSlider.toInt()}° from baseline",
                fontSize = 14.sp,
                color = PostureFairWarning,
                fontWeight = FontWeight.Medium
            )
            Slider(
                value = fairSlider,
                onValueChange = { fairSlider = it },
                valueRange = 15f..45f,
                steps = 29
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Visual relationship indicator
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center
            ) {
                Text(
                    "Good → Fair → Poor",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontStyle = FontStyle.Italic
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { onSave(goodSlider, fairSlider) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    Icons.Default.Save,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Thresholds")
            }
        }
    }
}

// --- Quiet Hours Card ---

@Composable
private fun QuietHoursCard(
    initialStart: Int,
    initialEnd: Int,
    onSave: (Int, Int) -> Unit
) {
    var quietStart by remember { mutableIntStateOf(initialStart) }
    var quietEnd by remember { mutableIntStateOf(initialEnd) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Alert Quiet Hours",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                "Posture alerts will be silenced during these hours",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = quietStart.toString(),
                    onValueChange = { quietStart = it.toIntOrNull()?.coerceIn(0, 23) ?: 0 },
                    label = { Text("Start (hour)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
                Text(
                    "to",
                    fontSize = 16.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = quietEnd.toString(),
                    onValueChange = { quietEnd = it.toIntOrNull()?.coerceIn(0, 23) ?: 0 },
                    label = { Text("End (hour)") },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Button(
                onClick = { onSave(quietStart, quietEnd) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    Icons.Default.Save,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Quiet Hours")
            }
        }
    }
}

// --- Weekly Report Card ---

@Composable
private fun WeeklyReportCard(
    isEnabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                "Weekly Posture Report",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                "Receive an AI-generated posture summary every week",
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(modifier = Modifier.height(12.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "Weekly AI digest",
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Switch(checked = isEnabled, onCheckedChange = onToggle)
            }
        }
    }
}
