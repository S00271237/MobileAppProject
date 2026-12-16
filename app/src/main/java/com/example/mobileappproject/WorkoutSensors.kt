package com.example.mobileappproject

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalContext
import kotlin.math.sqrt

@Composable
fun WorkoutSensors(
    onShake: () -> Unit,
    onLightChanged: (Float) -> Unit
) {
    val context = LocalContext.current

    DisposableEffect(Unit) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        var lastShakeTime = 0L

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_ACCELEROMETER -> {
                        val x = event.values[0]
                        val y = event.values[1]
                        val z = event.values[2]
                        val gForce = sqrt(x * x + y * y + z * z) / SensorManager.GRAVITY_EARTH
                        val now = System.currentTimeMillis()
                        if (gForce > 2.5f && now - lastShakeTime > 1000) {
                            lastShakeTime = now
                            onShake()
                        }
                    }
                    Sensor.TYPE_LIGHT -> {
                        onLightChanged(event.values[0])
                    }
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        manager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)?.let { sensor ->
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }

        manager.getDefaultSensor(Sensor.TYPE_LIGHT)?.let { sensor ->
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }

        onDispose {
            manager.unregisterListener(listener)
        }
    }
}