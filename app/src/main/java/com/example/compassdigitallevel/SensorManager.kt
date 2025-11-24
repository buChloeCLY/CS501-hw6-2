package com.example.compassdigitallevel

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.*

// Manages sensor data for compass and digital level functionality
class SensorManager(context: Context) : SensorEventListener {
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    // Sensors
    private val accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val magnetometer = sensorManager.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)
    private val gyroscope = sensorManager.getDefaultSensor(Sensor.TYPE_GYROSCOPE)

    // Sensor data arrays
    private val accelerometerReading = FloatArray(3)
    private val magnetometerReading = FloatArray(3)
    private val gyroscopeReading = FloatArray(3)

    // Rotation matrix and orientation
    private val rotationMatrix = FloatArray(9)
    private val orientationAngles = FloatArray(3)

    // Callback to update UI with sensor data
    var onSensorDataChanged: ((CompassData) -> Unit)? = null

    data class CompassData(
        val heading: Float,      // Compass heading in degrees (0-360)
        val roll: Float,         // Roll angle in degrees (-180 to 180)
        val pitch: Float,        // Pitch angle in degrees (-90 to 90)
        val isLevel: Boolean     // Whether the device is level
    )

    // Start listening to sensor data
    fun start() {
        // Register listeners with appropriate delay
        accelerometer?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_UI
            )
        }

        magnetometer?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_UI
            )
        }

        gyroscope?.let {
            sensorManager.registerListener(
                this,
                it,
                SensorManager.SENSOR_DELAY_UI
            )
        }
    }

    // Stop listening to sensor data
    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        when (event.sensor.type) {
            Sensor.TYPE_ACCELEROMETER -> {
                System.arraycopy(event.values, 0, accelerometerReading, 0, accelerometerReading.size)
            }
            Sensor.TYPE_MAGNETIC_FIELD -> {
                System.arraycopy(event.values, 0, magnetometerReading, 0, magnetometerReading.size)
            }
            Sensor.TYPE_GYROSCOPE -> {
                System.arraycopy(event.values, 0, gyroscopeReading, 0, gyroscopeReading.size)
            }
        }

        // Update compass and level data when having both accelerometer and magnetometer data
        updateCompassAndLevel()
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Accuracy changes
    }

    // Calculate compass heading and level angles
    private fun updateCompassAndLevel() {
        // Get rotation matrix
        val success = SensorManager.getRotationMatrix(
            rotationMatrix,
            null,
            accelerometerReading,
            magnetometerReading
        )

        if (success) {
            // Get orientation angles (azimuth, pitch, roll)
            SensorManager.getOrientation(rotationMatrix, orientationAngles)

            // Convert radians to degrees
            val azimuth = Math.toDegrees(orientationAngles[0].toDouble()).toFloat()
            val pitch = Math.toDegrees(orientationAngles[1].toDouble()).toFloat()
            val roll = Math.toDegrees(orientationAngles[2].toDouble()).toFloat()

            // Normalize heading to 0-360 degrees
            val heading = (azimuth + 360) % 360

            // Check if device is level
            val isLevel = abs(pitch) < 2 && abs(roll) < 2

            // Notify UI with updated data
            onSensorDataChanged?.invoke(
                CompassData(
                    heading = heading,
                    roll = roll,
                    pitch = pitch,
                    isLevel = isLevel
                )
            )
        }
    }
}