package com.example.compassdigitallevel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel

// ViewModel to manage compass and digital level data
class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val sensorManager = SensorManager(application.applicationContext)
    // Callback to update UI state
    var onUiStateUpdate: ((CompassUiState) -> Unit)? = null
    private var currentState = CompassUiState()
    init {
        // Set up sensor data callback
        sensorManager.onSensorDataChanged = { compassData ->
            currentState = CompassUiState(
                heading = compassData.heading,
                roll = compassData.roll,
                pitch = compassData.pitch,
                isLevel = compassData.isLevel
            )
            // Notify UI about state update
            onUiStateUpdate?.invoke(currentState)
        }
    }

    fun startSensors() {
        sensorManager.start()
        Log.d("MainViewModel", "Sensors started")
    }

    fun stopSensors() {
        sensorManager.stop()
        Log.d("MainViewModel", "Sensors stopped")
    }

    override fun onCleared() {
        super.onCleared()
        stopSensors()
    }
}

// UI state for compass and digital level data
data class CompassUiState(
    val heading: Float = 0f,
    val roll: Float = 0f,
    val pitch: Float = 0f,
    val isLevel: Boolean = false
)