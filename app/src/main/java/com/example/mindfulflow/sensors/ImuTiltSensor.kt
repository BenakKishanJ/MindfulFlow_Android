package com.example.mindfulflow.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.util.Log

/**
 * ImuTiltSensor — Rotation Vector sensor listener for device tilt detection.
 *
 * Wraps the Android Rotation Vector sensor to produce device pitch angle
 * (forward/backward tilt) in degrees at ~5Hz.
 *
 * Used to distinguish phone tilt from actual head posture — the IMU reading
 * is subtracted from the camera-based Euler angle to isolate true head posture.
 */
class ImuTiltSensor(private val context: Context) {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val rotationVectorSensor = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)

    private var onTiltCallback: ((Float) -> Unit)? = null
    var lastTilt: Float? = null
        private set

    private val sensorEventListener = object : SensorEventListener {
        override fun onSensorChanged(event: SensorEvent) {
            // 1. Extract rotation vector from sensor event
            val rotationVector = event.values

            // 2. Convert rotation vector to rotation matrix
            val rotationMatrix = FloatArray(9)
            SensorManager.getRotationMatrixFromVector(rotationMatrix, rotationVector)

            // 3. Get orientation angles (radians): [azimuth, pitch, roll]
            val orientation = FloatArray(3)
            SensorManager.getOrientation(rotationMatrix, orientation)

            // 4. Convert pitch (index 1) from radians to degrees
            //    Pitch: positive = device tilted back (top away from user)
            //           negative = device tilted forward (top toward user)
            val pitchDegrees = Math.toDegrees(orientation[1].toDouble()).toFloat()

            lastTilt = pitchDegrees
            onTiltCallback?.invoke(pitchDegrees)
        }

        override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
            // Log accuracy changes for diagnostics
            val accuracyLabel = when (accuracy) {
                SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "LOW"
                SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "MEDIUM"
                SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "HIGH"
                else -> "UNRELIABLE"
            }
            Log.d("ImuTiltSensor", "Sensor accuracy changed: $accuracyLabel")
        }
    }

    /**
     * Start listening for rotation vector sensor events.
     * Uses SENSOR_DELAY_NORMAL which delivers events at ~5Hz.
     *
     * @param onTilt Callback invoked with pitch angle in degrees on each sensor event
     */
    fun startListening(onTilt: (Float) -> Unit) {
        if (rotationVectorSensor == null) {
            Log.e("ImuTiltSensor", "Rotation vector sensor not available on this device")
            return
        }

        onTiltCallback = onTilt
        sensorManager.registerListener(
            sensorEventListener,
            rotationVectorSensor,
            SensorManager.SENSOR_DELAY_NORMAL
        )
        Log.d("ImuTiltSensor", "Started listening for rotation vector sensor")
    }

    /**
     * Stop listening for sensor events. Must be called to prevent battery drain.
     */
    fun stopListening() {
        sensorManager.unregisterListener(sensorEventListener)
        onTiltCallback = null
        Log.d("ImuTiltSensor", "Stopped listening for rotation vector sensor")
    }
}
