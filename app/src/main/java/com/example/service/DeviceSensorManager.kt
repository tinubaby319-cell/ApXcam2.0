package com.example.service

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlin.math.atan2

class DeviceSensorManager(context: Context) : SensorEventListener {

  private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
  private val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

  private val _rollAngleDegrees = MutableStateFlow(0f)
  val rollAngleDegrees: StateFlow<Float> = _rollAngleDegrees.asStateFlow()

  private val _pitchAngleDegrees = MutableStateFlow(0f)
  val pitchAngleDegrees: StateFlow<Float> = _pitchAngleDegrees.asStateFlow()

  private var isListening = false

  fun start() {
    if (isListening || sensorManager == null || accelerometer == null) return
    sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
    isListening = true
  }

  fun stop() {
    if (!isListening || sensorManager == null) return
    sensorManager.unregisterListener(this)
    isListening = false
  }

  override fun onSensorChanged(event: SensorEvent?) {
    if (event == null || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return

    val ax = event.values[0]
    val ay = event.values[1]
    val az = event.values[2]

    // Calculate real roll angle (horizon tilt)
    val roll = atan2(-ax.toDouble(), ay.toDouble()) * (180.0 / Math.PI)
    // Calculate pitch (forward/backward tilt)
    val pitch = atan2(az.toDouble(), Math.sqrt((ax * ax + ay * ay).toDouble())) * (180.0 / Math.PI)

    _rollAngleDegrees.value = roll.toFloat().coerceIn(-45f, 45f)
    _pitchAngleDegrees.value = pitch.toFloat().coerceIn(-45f, 45f)
  }

  override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
}
