package com.example.mindfulflow.detection

import android.annotation.SuppressLint
import android.graphics.PointF
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import com.google.mlkit.vision.facemesh.FaceMeshDetection
import com.google.mlkit.vision.facemesh.FaceMeshDetectorOptions
import com.google.mlkit.vision.facemesh.FaceMeshPoint
import kotlin.math.sqrt

/**
 * MergedCameraAnalyzer — combined Face Detection + Face Mesh on a single CameraX stream.
 *
 * Processes each camera frame through BOTH blink analysis (Face Mesh) AND
 * posture detection (Face Detection) using a single ImageAnalysis use case.
 *
 * Critical: Only ONE ImageAnalysis use case should be bound to CameraX —
 * both analyses run on the same frame stream to avoid camera contention
 * and redundant frame processing.
 *
 * @param onBlinkDetected Callback with blink count increment (called per blink)
 * @param onPostureReading Callback with Euler angles (X, Y, Z), IPD, and timestamp
 * @param earThreshold EAR threshold for blink detection (default 0.25)
 */
class MergedCameraAnalyzer(
    private val onBlinkDetected: (Int) -> Unit,
    private val onPostureReading: (Float?, Float?, Float?, Float, Long) -> Unit,
    private val earThreshold: Double = 0.25
) : ImageAnalysis.Analyzer {

    // 1. Face Detection client for posture (Euler angles)
    private val faceDetectorOptions = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
        .setContourMode(FaceDetectorOptions.CONTOUR_MODE_NONE)
        .build()
    private val faceDetector = FaceDetection.getClient(faceDetectorOptions)

    // 2. Face Mesh client for blink detection (EAR calculation)
    private val faceMeshOptions = FaceMeshDetectorOptions.Builder()
        .setUseCase(FaceMeshDetectorOptions.FACE_MESH)
        .build()
    private val faceMeshDetector = FaceMeshDetection.getClient(faceMeshOptions)

    // 3. Blink state machine
    private var isEyeClosed = false

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage == null) {
            imageProxy.close()
            return
        }

        // 4. Convert to InputImage once — shared by both detectors
        val inputImage = InputImage.fromMediaImage(
            mediaImage,
            imageProxy.imageInfo.rotationDegrees
        )

        // 5. Run both detectors on the same frame
        // Face Detection for posture
        val faceDetectionTask = faceDetector.process(inputImage)
            .addOnSuccessListener { faces ->
                if (faces.isNotEmpty()) {
                    val face = faces[0]
                    val eulerX = face.headEulerAngleX
                    val eulerY = face.headEulerAngleY
                    val eulerZ = face.headEulerAngleZ
                    val timestamp = System.currentTimeMillis()

                    // Extract IPD from face landmarks (left eye inner corner = 133, right eye inner corner = 362)
                    val ipd = extractIPD(face)

                    Log.d(
                        "MergedCameraAnalyzer",
                        "Posture — X: $eulerX, Y: $eulerY, Z: $eulerZ, IPD: $ipd"
                    )
                    onPostureReading(eulerX, eulerY, eulerZ, ipd, timestamp)
                } else {
                    Log.d("MergedCameraAnalyzer", "No face detected for posture")
                    onPostureReading(null, null, null, 0f, System.currentTimeMillis())
                }
            }
            .addOnFailureListener { e ->
                Log.e("MergedCameraAnalyzer", "Face detection failed", e)
            }

        // Face Mesh for blink detection
        val faceMeshTask = faceMeshDetector.process(inputImage)
            .addOnSuccessListener { faces ->
                if (faces.isNotEmpty()) {
                    val face = faces[0]
                    val points = face.allPoints

                    if (points.size >= 468) {
                        val leftEar = calculateEAR(
                            top = points[159], bottom = points[145],
                            left = points[33], right = points[133]
                        )

                        val rightEar = calculateEAR(
                            top = points[386], bottom = points[374],
                            left = points[362], right = points[263]
                        )

                        val averageEar = (leftEar + rightEar) / 2.0f

                        // Blink state machine
                        if (averageEar < earThreshold) {
                            isEyeClosed = true
                        } else {
                            if (isEyeClosed) {
                                onBlinkDetected(1)
                                isEyeClosed = false
                            }
                        }
                    }
                }
            }
            .addOnFailureListener { e ->
                Log.e("MergedCameraAnalyzer", "Face Mesh detection failed", e)
            }

        // 6. Close imageProxy only after both detectors have completed
        faceDetectionTask.addOnCompleteListener {
            faceMeshTask.addOnCompleteListener {
                imageProxy.close()
            }
        }
    }

    /**
     * Calculate Euclidean distance between two 3D face mesh points.
     */
    private fun distance(p1: FaceMeshPoint, p2: FaceMeshPoint): Float {
        val dx = p1.position.x - p2.position.x
        val dy = p1.position.y - p2.position.y
        return sqrt(dx * dx + dy * dy)
    }

    /**
     * Calculate Euclidean distance between two 2D face landmark points.
     */
    private fun distance2D(p1: PointF, p2: PointF): Float {
        val dx = p1.x - p2.x
        val dy = p1.y - p2.y
        return sqrt((dx * dx + dy * dy).toDouble()).toFloat()
    }

    /**
     * Extract Interpupillary Distance (IPD) from face landmarks.
     * Uses left eye and right eye landmarks from Face Detection API.
     * Returns 0f if landmarks are not available.
     * 
     * LandmarkType constants: LEFT_EYE=4, RIGHT_EYE=3
     */
    private fun extractIPD(face: com.google.mlkit.vision.face.Face): Float {
        val leftEye = face.getLandmark(4) // LandmarkType.LEFT_EYE
        val rightEye = face.getLandmark(3) // LandmarkType.RIGHT_EYE

        return if (leftEye != null && rightEye != null) {
            distance2D(leftEye.position, rightEye.position)
        } else {
            0f
        }
    }

    /**
     * Calculate Eye Aspect Ratio (EAR) from four landmark points.
     * EAR = vertical eye height / horizontal eye width
     * Lower values indicate closed/nearly-closed eyes.
     */
    private fun calculateEAR(
        top: FaceMeshPoint,
        bottom: FaceMeshPoint,
        left: FaceMeshPoint,
        right: FaceMeshPoint
    ): Float {
        val height = distance(top, bottom)
        val width = distance(left, right)
        return if (width > 0f) height / width else 0f
    }
}
