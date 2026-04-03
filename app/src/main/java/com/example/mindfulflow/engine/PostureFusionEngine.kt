package com.example.mindfulflow.engine

import android.util.Log
import com.example.mindfulflow.PostureStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * PostureFusionEngine — sensor fusion combining camera-based Euler angles
 * with IMU device tilt for validated posture readings with confidence scores.
 *
 * **Fusion logic:**
 * - Camera is the primary signal (Euler X from head pose).
 * - IMU provides device tilt as cross-validation.
 * - If camera detects face AND IMU tilt corroborates (within ±10°), accept
 *   with high confidence.
 * - If camera has no face but IMU is active, use IMU-only with reduced confidence.
 * - If neither available, report UNKNOWN.
 *
 * **Posture thresholds:**
 * - GOOD  = |fusedAngleX| < 15°
 * - FAIR  = 15°–30°
 * - POOR  = > 30°
 *
 * **Smart retry (DET-05):**
 * - When no face detected, wait 500ms and retry (up to 3 attempts within the 15s window).
 * - Track consecutive no-face frames; only report "no face" after sustained absence (>3s).
 * - During retry window, continue using last known IMU tilt as fallback.
 */
class PostureFusionEngine {

    // Output: StateFlow of fused posture readings for UI observation
    private val _fusedPosture = MutableStateFlow(
        FusedPostureReading(
            status = PostureStatus.UNKNOWN,
            fusedAngleX = 0f,
            confidence = 0f,
            source = "unknown"
        )
    )
    val fusedPosture: StateFlow<FusedPostureReading> = _fusedPosture.asStateFlow()

    // Internal state
    private var lastImuTilt: Float? = null
    private var lastKnownFusedAngle: Float = 0f
    private var consecutiveNoFaceFrames = 0
    private var lastFaceDetectedTime = 0L
    private var retryCount = 0
    private val maxRetries = 3
    private val retryDelayMs = 500L
    private val sustainedAbsenceThresholdMs = 3000L

    companion object {
        private const val TAG = "PostureFusionEngine"
        private const val IMU_CORROBORATION_THRESHOLD = 10f // ±10°
        private const val GOOD_THRESHOLD = 15f
        private const val FAIR_THRESHOLD = 30f
    }

    /**
     * Feed a camera-based posture reading into the fusion engine.
     *
     * @param eulerX Head Euler X angle (null = no face detected)
     * @param eulerY Head Euler Y angle (unused in current fusion, reserved)
     * @param eulerZ Head Euler Z angle (unused in current fusion, reserved)
     * @param timestamp Frame timestamp in milliseconds
     */
    fun onCameraReading(eulerX: Float?, eulerY: Float?, eulerZ: Float?, timestamp: Long) {
        if (eulerX != null) {
            // Face detected — reset retry/no-face counters
            consecutiveNoFaceFrames = 0
            retryCount = 0
            lastFaceDetectedTime = timestamp

            fuseWithImu(cameraAngleX = eulerX, timestamp = timestamp, source = "camera")
        } else {
            // No face detected — apply smart retry logic
            handleNoFaceDetection(timestamp)
        }
    }

    /**
     * Feed an IMU tilt reading into the fusion engine.
     * Called independently from camera readings.
     *
     * @param tiltDegrees Device pitch angle in degrees
     */
    fun onImuReading(tiltDegrees: Float) {
        lastImuTilt = tiltDegrees

        // If we're in a no-face sustained absence state, use IMU as fallback
        val now = System.currentTimeMillis()
        val timeSinceLastFace = now - lastFaceDetectedTime

        if (lastFaceDetectedTime == 0L || timeSinceLastFace > sustainedAbsenceThresholdMs) {
            // No recent face detection — use IMU-only fallback
            fuseWithImu(cameraAngleX = null, timestamp = now, source = "imu_fallback")
        }
        // Otherwise, IMU reading is buffered for next camera fusion
    }

    /**
     * Fuse camera Euler X with IMU tilt, or fall back to IMU-only.
     */
    private fun fuseWithImu(cameraAngleX: Float?, timestamp: Long, source: String) {
        val imuTilt = lastImuTilt

        val (fusedAngle, confidence, finalSource) = when {
            cameraAngleX != null && imuTilt != null -> {
                // Both available — cross-validate
                val angleDiff = kotlin.math.abs(cameraAngleX - imuTilt)
                if (angleDiff <= IMU_CORROBORATION_THRESHOLD) {
                    // Corroborated — high confidence, use camera angle
                    Log.d(TAG, "Fused: camera=$cameraAngleX, imu=$imuTilt, diff=$angleDiff — corroborated")
                    Triple(cameraAngleX, 0.9f, "camera")
                } else {
                    // Disagreement — moderate confidence, use camera but flag
                    Log.d(TAG, "Fused: camera=$cameraAngleX, imu=$imuTilt, diff=$angleDiff — disagreement")
                    Triple(cameraAngleX, 0.6f, "camera")
                }
            }
            cameraAngleX != null -> {
                // Camera only (no IMU reading yet)
                Log.d(TAG, "Fused: camera=$cameraAngleX, no IMU — camera-only")
                Triple(cameraAngleX, 0.7f, "camera")
            }
            imuTilt != null -> {
                // IMU fallback (no face detected)
                Log.d(TAG, "Fused: imu=$imuTilt — IMU fallback")
                Triple(imuTilt, 0.4f, "imu_fallback")
            }
            else -> {
                // Neither available
                Log.d(TAG, "Fused: neither camera nor IMU available")
                Triple(lastKnownFusedAngle, 0f, "unknown")
            }
        }

        val status = classifyPosture(fusedAngle)
        lastKnownFusedAngle = fusedAngle

        val reading = FusedPostureReading(
            status = status,
            fusedAngleX = fusedAngle,
            confidence = confidence,
            source = finalSource
        )

        _fusedPosture.value = reading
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
                fuseWithImu(cameraAngleX = null, timestamp = timestamp, source = "imu_fallback")
            }
            // else: keep current state unchanged
        } else if (timeSinceLastFace > sustainedAbsenceThresholdMs) {
            // Sustained absence — report UNKNOWN
            Log.d(TAG, "Sustained no-face detection (>3s), reporting UNKNOWN")
            _fusedPosture.value = FusedPostureReading(
                status = PostureStatus.UNKNOWN,
                fusedAngleX = lastKnownFusedAngle,
                confidence = 0f,
                source = "unknown"
            )
        }
    }

    /**
     * Classify fused angle into posture status.
     */
    private fun classifyPosture(angle: Float): PostureStatus {
        val absAngle = kotlin.math.abs(angle)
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
        _fusedPosture.value = FusedPostureReading(
            status = PostureStatus.UNKNOWN,
            fusedAngleX = 0f,
            confidence = 0f,
            source = "unknown"
        )
    }
}

/**
 * Fused posture reading output from PostureFusionEngine.
 *
 * @param status Classified posture status (GOOD, FAIR, POOR, UNKNOWN)
 * @param fusedAngleX The fused angle X value in degrees
 * @param confidence Confidence score 0.0–1.0
 * @param source Origin of the reading: "camera", "imu_fallback", or "unknown"
 */
data class FusedPostureReading(
    val status: PostureStatus,
    val fusedAngleX: Float,
    val confidence: Float,
    val source: String
)
