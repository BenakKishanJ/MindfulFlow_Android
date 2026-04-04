package com.example.mindfulflow.engine

import android.util.Log
import com.example.mindfulflow.PostureStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * PostureFusionEngine — sensor fusion combining camera-based Euler angles
 * with IMU device tilt using the "True Horizon" summation formula.
 *
 * **Fusion logic (summation, not validation):**
 * P_abs = Phone Pitch (IMU) + Head Euler X (ML Kit)
 *
 * This solves the Reference Plane Problem: the camera doesn't know where
 * the ground is, but the IMU does. If the phone is tilted +45° (pointed up)
 * and the head is tilted -45° relative to the phone, the sum is 0° —
 * the user is sitting perfectly upright.
 *
 * **Confidence** reflects sensor stability, not agreement:
 * - IMU variance (jittery sensor → lower weight)
 * - Face detection quality (blurry face → lower weight)
 *
 * **Forward Head Posture (FHP):**
 * Tracked via Interpupillary Distance (IPD). If IPD increases >15% from
 * the calibrated baseline, the user has moved their head closer to the screen.
 *
 * **Temporal smoothing:**
 * Simple Moving Average over the sampling window. Poor posture must persist
 * for >5 consecutive seconds before triggering a warning.
 *
 * **Posture thresholds (relative to calibration baseline):**
 * - GOOD  = |P_abs - baseline| < 15°
 * - FAIR  = 15°–30°
 * - POOR  = > 30°
 *
 * **Smart retry (DET-05):**
 * - When no face detected, continue using IMU-only fallback
 * - Track consecutive no-face frames; report UNKNOWN after sustained absence (>3s)
 */
class PostureFusionEngine {

    // Output: StateFlow of fused posture readings for UI observation
    private val _fusedPosture = MutableStateFlow(
        FusedPostureReading(
            status = PostureStatus.UNKNOWN,
            fusedAngleX = 0f,
            confidence = 0f,
            source = "unknown",
            isForwardHeadPosture = false,
            ipdChangePercent = 0f
        )
    )
    val fusedPosture: StateFlow<FusedPostureReading> = _fusedPosture.asStateFlow()

    // Internal state
    private var lastImuTilt: Float? = null
    private var imuReadings = mutableListOf<Float>() // For variance calculation
    private var lastKnownFusedAngle: Float = 0f
    private var consecutiveNoFaceFrames = 0
    private var lastFaceDetectedTime = 0L
    private var retryCount = 0
    private val maxRetries = 3
    private val retryDelayMs = 500L
    private val sustainedAbsenceThresholdMs = 3000L

    // Calibration baseline (set during calibration flow)
    private var calibrationBaseline: Float = 0f
    private var isCalibrated: Boolean = false

    // IPD tracking for Forward Head Posture
    private var baselineIPD: Float = 0f
    private var isIPDBaselineSet: Boolean = false

    // Temporal smoothing: track consecutive poor posture duration
    private var consecutivePoorPostureStartMs: Long = 0L
    private var isCurrentlyInPoorPosture: Boolean = false
    val consecutivePoorPostureDurationMs: Long
        get() = if (isCurrentlyInPoorPosture) System.currentTimeMillis() - consecutivePoorPostureStartMs else 0L

    companion object {
        private const val TAG = "PostureFusionEngine"
        private const val GOOD_THRESHOLD = 15f
        private const val FAIR_THRESHOLD = 30f
        private const val FHP_IPD_INCREASE_THRESHOLD = 0.15f // 15% increase
        private const val POOR_POSTURE_WARNING_THRESHOLD_MS = 5000L // 5 seconds
        private const val IMU_VARIANCE_WINDOW = 10 // Last N IMU readings for variance
    }

    /**
     * Set the calibration baseline Euler X angle.
     * Called after the user completes the 5-second calibration flow.
     */
    fun setCalibrationBaseline(baselineEulerX: Float) {
        calibrationBaseline = baselineEulerX
        isCalibrated = true
        Log.d(TAG, "Calibration baseline set: $baselineEulerX°")
    }

    /**
     * Set the IPD baseline for Forward Head Posture detection.
     * Called during calibration or at the start of a sampling window.
     */
    fun setIPDBaseline(ipdPixels: Float) {
        baselineIPD = ipdPixels
        isIPDBaselineSet = true
        Log.d(TAG, "IPD baseline set: $ipdPixels pixels")
    }

    /**
     * Feed a camera-based posture reading into the fusion engine.
     *
     * @param eulerX Head Euler X angle (null = no face detected)
     * @param eulerY Head Euler Y angle (unused in current fusion, reserved)
     * @param eulerZ Head Euler Z angle (unused in current fusion, reserved)
     * @param ipdPixels Interpupillary distance in pixels (0 = not available)
     * @param timestamp Frame timestamp in milliseconds
     */
    fun onCameraReading(eulerX: Float?, eulerY: Float?, eulerZ: Float?, ipdPixels: Float, timestamp: Long) {
        if (eulerX != null) {
            // Face detected — reset retry/no-face counters
            consecutiveNoFaceFrames = 0
            retryCount = 0
            lastFaceDetectedTime = timestamp

            fuseWithImu(cameraAngleX = eulerX, ipdPixels = ipdPixels, timestamp = timestamp, source = "camera")
        } else {
            // No face detected — apply smart retry logic
            handleNoFaceDetection(timestamp)
        }
    }

    /**
     * Feed an IMU tilt reading into the fusion engine.
     * Called independently from camera readings (~5Hz).
     *
     * @param tiltDegrees Device pitch angle in degrees (relative to gravity)
     */
    fun onImuReading(tiltDegrees: Float) {
        lastImuTilt = tiltDegrees

        // Track IMU variance for confidence calculation
        imuReadings.add(tiltDegrees)
        if (imuReadings.size > IMU_VARIANCE_WINDOW) {
            imuReadings.removeAt(0)
        }

        // If we're in a no-face sustained absence state, use IMU as fallback
        val now = System.currentTimeMillis()
        val timeSinceLastFace = now - lastFaceDetectedTime

        if (lastFaceDetectedTime == 0L || timeSinceLastFace > sustainedAbsenceThresholdMs) {
            // No recent face detection — use IMU-only fallback
            fuseWithImu(cameraAngleX = null, ipdPixels = 0f, timestamp = now, source = "imu_fallback")
        }
        // Otherwise, IMU reading is buffered for next camera fusion
    }

    /**
     * Fuse camera Euler X with IMU tilt using summation formula.
     * P_abs = IMU tilt + Camera Euler X
     */
    private fun fuseWithImu(cameraAngleX: Float?, ipdPixels: Float, timestamp: Long, source: String) {
        val imuTilt = lastImuTilt

        val (fusedAngle, confidence, finalSource) = when {
            cameraAngleX != null && imuTilt != null -> {
                // Both available — use summation formula
                val absolutePitch = imuTilt + cameraAngleX
                val confidence = computeConfidence(hasCamera = true, hasImu = true)
                Log.d(TAG, "Fused: imu=$imuTilt + camera=$cameraAngleX = $absolutePitch° (confidence=$confidence)")
                Triple(absolutePitch, confidence, "camera")
            }
            cameraAngleX != null -> {
                // Camera only (no IMU reading yet)
                val confidence = computeConfidence(hasCamera = true, hasImu = false)
                Log.d(TAG, "Fused: camera=$cameraAngleX, no IMU — camera-only (confidence=$confidence)")
                Triple(cameraAngleX, confidence, "camera")
            }
            imuTilt != null -> {
                // IMU fallback (no face detected)
                val confidence = computeConfidence(hasCamera = false, hasImu = true)
                Log.d(TAG, "Fused: imu=$imuTilt — IMU fallback (confidence=$confidence)")
                Triple(imuTilt, confidence, "imu_fallback")
            }
            else -> {
                // Neither available
                Log.d(TAG, "Fused: neither camera nor IMU available")
                Triple(lastKnownFusedAngle, 0f, "unknown")
            }
        }

        // Check for Forward Head Posture via IPD
        val isFHP = checkForwardHeadPosture(ipdPixels)

        // Classify posture (relative to calibration baseline if set)
        val status = classifyPosture(fusedAngle)

        // Track consecutive poor posture for temporal smoothing
        updateConsecutivePoorPosture(status, timestamp)

        lastKnownFusedAngle = fusedAngle

        val reading = FusedPostureReading(
            status = status,
            fusedAngleX = fusedAngle,
            confidence = confidence,
            source = finalSource,
            isForwardHeadPosture = isFHP,
            ipdChangePercent = if (ipdPixels > 0 && isIPDBaselineSet) {
                (ipdPixels - baselineIPD) / baselineIPD
            } else 0f
        )

        _fusedPosture.value = reading
    }

    /**
     * Compute confidence based on sensor quality, not agreement.
     */
    private fun computeConfidence(hasCamera: Boolean, hasImu: Boolean): Float {
        return when {
            hasCamera && hasImu -> {
                // Both sensors active — check IMU stability
                val imuVariance = computeImuVariance()
                val imuStability = when {
                    imuVariance < 1.0f -> 1.0f // Very stable
                    imuVariance < 5.0f -> 0.8f // Moderately stable
                    else -> 0.5f // Jittery
                }
                0.5f + (0.5f * imuStability) // Base 0.5 from camera + up to 0.5 from IMU stability
            }
            hasCamera -> 0.7f // Camera only — decent confidence
            hasImu -> 0.4f // IMU only — reduced confidence
            else -> 0f
        }
    }

    /**
     * Compute variance of recent IMU readings to assess sensor stability.
     */
    private fun computeImuVariance(): Float {
        if (imuReadings.size < 2) return 0f
        val mean = imuReadings.average().toFloat()
        val variance = imuReadings.map { (it - mean) * (it - mean) }.average().toFloat()
        return variance
    }

    /**
     * Check for Forward Head Posture via IPD increase.
     * Returns true if IPD has increased >15% from baseline.
     */
    private fun checkForwardHeadPosture(currentIPD: Float): Boolean {
        if (!isIPDBaselineSet || currentIPD <= 0f) return false

        val increasePercent = (currentIPD - baselineIPD) / baselineIPD
        val isFHP = increasePercent > FHP_IPD_INCREASE_THRESHOLD

        if (isFHP) {
            Log.d(TAG, "FHP detected: IPD increased by ${(increasePercent * 100).toInt()}% ($baselineIPD → $currentIPD)")
        }

        return isFHP
    }

    /**
     * Track consecutive poor posture duration for temporal smoothing.
     * Only triggers a warning after >5 seconds of sustained poor posture.
     */
    private fun updateConsecutivePoorPosture(status: PostureStatus, timestamp: Long) {
        if (status == PostureStatus.POOR) {
            if (!isCurrentlyInPoorPosture) {
                isCurrentlyInPoorPosture = true
                consecutivePoorPostureStartMs = timestamp
            }
        } else {
            isCurrentlyInPoorPosture = false
            consecutivePoorPostureStartMs = 0L
        }
    }

    /**
     * Check if poor posture has persisted long enough to warrant a warning.
     * Returns true if sustained poor posture >5 seconds.
     */
    fun isSustainedPoorPosture(): Boolean {
        return consecutivePoorPostureDurationMs >= POOR_POSTURE_WARNING_THRESHOLD_MS
    }

    /**
     * Handle no-face detection with smart retry logic.
     * Tracks consecutive no-face frames and only reports UNKNOWN after sustained absence.
     */
    private fun handleNoFaceDetection(timestamp: Long) {
        consecutiveNoFaceFrames++

        val timeSinceLastFace = timestamp - lastFaceDetectedTime

        if (timeSinceLastFace <= sustainedAbsenceThresholdMs && retryCount < maxRetries) {
            // Within retry window — increment retry counter, continue using last known state
            retryCount++
            Log.d(TAG, "No face — retry $retryCount/$maxRetries (within ${sustainedAbsenceThresholdMs}ms window)")

            // Continue reporting last known fused reading during retry
            if (lastImuTilt != null) {
                fuseWithImu(cameraAngleX = null, ipdPixels = 0f, timestamp = timestamp, source = "imu_fallback")
            }
            // else: keep current state unchanged
        } else if (timeSinceLastFace > sustainedAbsenceThresholdMs) {
            // Sustained absence — report UNKNOWN
            Log.d(TAG, "Sustained no-face detection (>3s), reporting UNKNOWN")
            _fusedPosture.value = FusedPostureReading(
                status = PostureStatus.UNKNOWN,
                fusedAngleX = lastKnownFusedAngle,
                confidence = 0f,
                source = "unknown",
                isForwardHeadPosture = false,
                ipdChangePercent = 0f
            )
        }
    }

    /**
     * Classify fused angle into posture status.
     * If calibrated, uses baseline-relative thresholds.
     * If not calibrated, uses absolute thresholds.
     */
    private fun classifyPosture(angle: Float): PostureStatus {
        val effectiveAngle = if (isCalibrated) {
            angle - calibrationBaseline
        } else {
            angle
        }
        val absAngle = kotlin.math.abs(effectiveAngle)
        return when {
            absAngle < GOOD_THRESHOLD -> PostureStatus.GOOD
            absAngle < FAIR_THRESHOLD -> PostureStatus.FAIR
            else -> PostureStatus.POOR
        }
    }

    /**
     * Reset the engine state. Call when starting a new sampling window.
     */
    fun reset() {
        consecutiveNoFaceFrames = 0
        retryCount = 0
        lastFaceDetectedTime = 0L
        lastImuTilt = null
        lastKnownFusedAngle = 0f
        imuReadings.clear()
        isCurrentlyInPoorPosture = false
        consecutivePoorPostureStartMs = 0L
        _fusedPosture.value = FusedPostureReading(
            status = PostureStatus.UNKNOWN,
            fusedAngleX = 0f,
            confidence = 0f,
            source = "unknown",
            isForwardHeadPosture = false,
            ipdChangePercent = 0f
        )
    }
}

/**
 * Fused posture reading output from PostureFusionEngine.
 *
 * @param status Classified posture status (GOOD, FAIR, POOR, UNKNOWN)
 * @param fusedAngleX The fused angle X value in degrees (P_abs = IMU + Euler X)
 * @param confidence Confidence score 0.0–1.0 based on sensor stability
 * @param source Origin of the reading: "camera", "imu_fallback", or "unknown"
 * @param isForwardHeadPosture True if IPD increased >15% from baseline (FHP detected)
 * @param ipdChangePercent Percentage change in IPD from baseline (positive = closer to screen)
 */
data class FusedPostureReading(
    val status: PostureStatus,
    val fusedAngleX: Float,
    val confidence: Float,
    val source: String,
    val isForwardHeadPosture: Boolean = false,
    val ipdChangePercent: Float = 0f
)
