package com.example.mindfulflow.detection

import android.annotation.SuppressLint
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetectorOptions

/**
 * PostureDetector — ML Kit Face Detection analyzer for head Euler angles.
 *
 * Analyzes each camera frame to extract head orientation via Euler angles:
 * - Euler X: Nodding up/down (positive = looking down, negative = looking up)
 * - Euler Y: Turning left/right (positive = looking right, negative = looking left)
 * - Euler Z: Head tilt/roll (positive = tilting right, negative = tilting left)
 *
 * NOTE: Portrait mode Euler angle quirks — on some devices, Euler X and Y
 * may appear inverted when the camera sensor orientation differs from the
 * display orientation. This is a known ML Kit behavior on certain OEM devices.
 * Calibration in Phase 6 will account for device-specific offsets.
 */
class PostureDetector(
    private val onPostureReading: (eulerX: Float?, eulerY: Float?, eulerZ: Float?, timestamp: Long) -> Unit
) : ImageAnalysis.Analyzer {

    // 1. Configure ML Kit Face Detection for posture analysis
    //    PERFORMANCE_MODE_FAST: optimized for real-time processing
    //    LANDMARK_MODE_ALL: required for Euler angle extraction
    //    CLASSIFICATION_MODE_NONE: we don't need smiling/eye-open classification
    //    CONTOUR_MODE_NONE: we don't need face contour points
    private val detectorOptions = FaceDetectorOptions.Builder()
        .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
        .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
        .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_NONE)
        .setContourMode(FaceDetectorOptions.CONTOUR_MODE_NONE)
        .build()

    private val detector = FaceDetection.getClient(detectorOptions)

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            // 2. Convert CameraX image to ML Kit InputImage with correct rotation
            val inputImage = InputImage.fromMediaImage(
                mediaImage,
                imageProxy.imageInfo.rotationDegrees
            )

            detector.process(inputImage)
                .addOnSuccessListener { faces ->
                    if (faces.isNotEmpty()) {
                        // 3. Extract Euler angles from the first detected face
                        val face = faces[0]
                        val eulerX = face.headEulerAngleX
                        val eulerY = face.headEulerAngleY
                        val eulerZ = face.headEulerAngleZ
                        val timestamp = System.currentTimeMillis()

                        Log.d(
                            "PostureDetector",
                            "Posture reading — X: $eulerX, Y: $eulerY, Z: $eulerZ"
                        )
                        onPostureReading(eulerX, eulerY, eulerZ, timestamp)
                    } else {
                        // 4. No face detected — report null values
                        Log.d("PostureDetector", "No face detected in frame")
                        onPostureReading(null, null, null, System.currentTimeMillis())
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("PostureDetector", "Face detection failed", e)
                    onPostureReading(null, null, null, System.currentTimeMillis())
                }
                .addOnCompleteListener {
                    // 5. Always close imageProxy to prevent camera freeze
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }
}
