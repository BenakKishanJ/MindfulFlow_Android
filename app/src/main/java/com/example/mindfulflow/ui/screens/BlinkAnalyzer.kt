package com.example.mindfulflow.ui.screens

import android.annotation.SuppressLint
import android.util.Log
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.ImageProxy
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.facemesh.FaceMeshDetection
import com.google.mlkit.vision.facemesh.FaceMeshDetectorOptions
import com.google.mlkit.vision.facemesh.FaceMeshPoint
import kotlin.math.pow
import kotlin.math.sqrt

// The callback function lets us send data back to the UI when a blink happens
class BlinkAnalyzer(private val onBlinkDetected: () -> Unit) : ImageAnalysis.Analyzer {

    // 1. Configure ML Kit Face Mesh. We use the default bounding box + mesh options.
    private val options = FaceMeshDetectorOptions.Builder()
        .setUseCase(FaceMeshDetectorOptions.FACE_MESH)
        .build()

    private val detector = FaceMeshDetection.getClient(options)

    // 2. State machine variables
    private var isEyeClosed = false
    private val EAR_THRESHOLD = 0.22f // If EAR drops below this, eye is considered closed

    @SuppressLint("UnsafeOptInUsageError")
    override fun analyze(imageProxy: ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            // Convert the CameraX image into an ML Kit InputImage
            val image = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)

            detector.process(image)
                .addOnSuccessListener { faces ->
                    if (faces.isNotEmpty()) {
                        val face = faces.first() // We only analyze the first face detected

                        // Extract specific landmark points by their exact ML Kit index
                        val points = face.allPoints

                        // Ensure the mesh successfully mapped the points before continuing
                        if (points.size >= 468) {
                            val leftEar = calculateEAR(
                                top = points[159], bottom = points[145],
                                left = points[33], right = points[133]
                            )

                            val rightEar = calculateEAR(
                                top = points[386], bottom = points[374],
                                left = points[362], right = points[263]
                            )

                            // Average the two eyes
                            val averageEar = (leftEar + rightEar) / 2.0f

                            // 3. The State Machine Logic
                            if (averageEar < EAR_THRESHOLD) {
                                // The eyes are currently shut
                                isEyeClosed = true
                            } else {
                                // The eyes are open.
                                // IF they were just closed, it means a full blink just finished!
                                if (isEyeClosed) {
                                    onBlinkDetected() // Tell the UI!
                                    isEyeClosed = false
                                }
                            }
                        }
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("BlinkAnalyzer", "Face Mesh detection failed", e)
                }
                .addOnCompleteListener {
                    // CRITICAL: We MUST close the imageProxy, or the camera will freeze!
                    imageProxy.close()
                }
        } else {
            imageProxy.close()
        }
    }

    // Helper function to calculate the Euclidean distance between two 3D points
    private fun distance(p1: FaceMeshPoint, p2: FaceMeshPoint): Float {
        val dx = p1.position.x - p2.position.x
        val dy = p1.position.y - p2.position.y
        return sqrt(dx.pow(2) + dy.pow(2))
    }

    // Helper function to calculate the ratio
    private fun calculateEAR(top: FaceMeshPoint, bottom: FaceMeshPoint, left: FaceMeshPoint, right: FaceMeshPoint): Float {
        val height = distance(top, bottom)
        val width = distance(left, right)
        return height / width
    }
}