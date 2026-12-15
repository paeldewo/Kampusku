package id.ac.ub.kampusku.util

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

// Cek apakah HP punya sensor cahaya
fun hasLightSensor(context: Context): Boolean {
    val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    return manager.getDefaultSensor(Sensor.TYPE_LIGHT) != null
}

/**
 * Membaca sensor cahaya secara real-time (satuan lux).
 * Bernilai null sampai bacaan pertama masuk, atau selamanya jika sensor tidak ada.
 * Listener otomatis dilepas saat layar ditutup (onDispose) agar baterai hemat.
 */
@Composable
fun rememberLightLux(): State<Float?> {
    val context = LocalContext.current
    val lux = remember { mutableStateOf<Float?>(null) }

    DisposableEffect(context) {
        val manager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        val sensor = manager.getDefaultSensor(Sensor.TYPE_LIGHT)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                lux.value = event.values[0]
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }

        if (sensor != null) {
            manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }

        onDispose { manager.unregisterListener(listener) }
    }

    return lux
}

// Ubah angka lux jadi kategori yang mudah dibaca
fun lightCategory(lux: Int): String = when {
    lux < 50 -> "Redup"
    lux < 300 -> "Cukup terang"
    lux < 1000 -> "Terang & nyaman"
    else -> "Sangat terang"
}