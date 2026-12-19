package com.example.domain

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlin.math.sqrt

enum class DetectionSensitivity(val label: String, val thresholdMs2: Float) {
    LOW("Low (Heavy Impact)", 32.0f),
    MEDIUM("Medium (Balanced)", 24.0f),
    HIGH("High (Sensitive)", 18.0f);

    companion object {
        fun fromName(name: String): DetectionSensitivity =
            entries.firstOrNull { it.name.equals(name, ignoreCase = true) } ?: MEDIUM
    }
}

/**
 * Supported device accelerometer monitor for optional impact-based accident alert prototypes.
 * Phone sensors CANNOT reliably detect every accident and should never replace human awareness or official emergency systems.
 */
class AccidentSensorMonitor(
    context: Context,
    private val sensitivity: DetectionSensitivity,
    private val onImpactDetected: (peakAccelerationMs2: Float) -> Unit,
    private val onLiveMagnitude: (magnitudeMs2: Float) -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private var lastTriggerMs = 0L

    val isAccelerometerAvailable: Boolean get() = accelerometer != null

    fun start(): Boolean {
        val acc = accelerometer ?: return false
        return sensorManager?.registerListener(this, acc, SensorManager.SENSOR_DELAY_UI) == true
    }

    fun stop() {
        runCatching { sensorManager?.unregisterListener(this) }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        val values = event?.values ?: return
        val x = values[0]
        val y = values[1]
        val z = values[2]
        val magnitude = sqrt(x * x + y * y + z * z)
        onLiveMagnitude(magnitude)

        val now = System.currentTimeMillis()
        if (magnitude >= sensitivity.thresholdMs2 && (now - lastTriggerMs) > 10_000L) {
            lastTriggerMs = now
            onImpactDetected(magnitude)
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
