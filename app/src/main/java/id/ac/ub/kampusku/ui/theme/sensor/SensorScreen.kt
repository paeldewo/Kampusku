package id.ac.ub.kampusku.ui.theme.sensor

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.BatteryManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.roundToInt
import kotlin.math.sqrt

/** Layar uji sensor: cahaya, gerak/posisi, jarak (proximity), dan baterai. */
@Composable
fun SensorScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val sensorManager = remember {
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    }
    val lightSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT) }
    val accelSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    val proxSensor = remember { sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY) }

    // --- Cahaya ---
    var lux by remember { mutableStateOf<Float?>(null) }
    var luxMin by remember { mutableStateOf<Float?>(null) }
    var luxMax by remember { mutableStateOf<Float?>(null) }

    // --- Akselerometer ---
    var ax by remember { mutableFloatStateOf(0f) }
    var ay by remember { mutableFloatStateOf(0f) }
    var az by remember { mutableFloatStateOf(0f) }
    var hasAccelData by remember { mutableStateOf(false) }
    var shakeCount by remember { mutableIntStateOf(0) }
    val lastShakeTime = remember { longArrayOf(0L) }

    // --- Jarak (proximity) ---
    var proximity by remember { mutableStateOf<Float?>(null) }

    // --- Baterai ---
    var batteryPct by remember { mutableIntStateOf(-1) }
    var charging by remember { mutableStateOf(false) }

    // Sensor hanya aktif saat layar terlihat (resume), dilepas saat pause -> hemat baterai
    LifecycleResumeEffect(sensorManager) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                when (event.sensor.type) {
                    Sensor.TYPE_LIGHT -> {
                        val value = event.values[0]
                        lux = value
                        luxMin = luxMin?.let { minOf(it, value) } ?: value
                        luxMax = luxMax?.let { maxOf(it, value) } ?: value
                    }

                    Sensor.TYPE_ACCELEROMETER -> {
                        ax = event.values[0]
                        ay = event.values[1]
                        az = event.values[2]
                        hasAccelData = true

                        // Gravitasi ~9,8 m/s². Di atas ~18 berarti HP diguncang.
                        val magnitude = sqrt(ax * ax + ay * ay + az * az)
                        val now = System.currentTimeMillis()
                        if (magnitude > 18f && now - lastShakeTime[0] > 500L) {
                            lastShakeTime[0] = now
                            shakeCount++
                        }
                    }

                    Sensor.TYPE_PROXIMITY -> proximity = event.values[0]
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        lightSensor?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL)
        }
        accelSensor?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI)
        }
        proxSensor?.let {
            sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_NORMAL)
        }

        onPauseOrDispose { sensorManager.unregisterListener(listener) }
    }

    // Baterai: siaran sistem (sticky), tidak butuh izin tambahan
    DisposableEffect(context) {
        fun read(intent: Intent) {
            val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, -1)
            val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, -1)
            if (level >= 0 && scale > 0) batteryPct = level * 100 / scale
            val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1)
            charging = status == BatteryManager.BATTERY_STATUS_CHARGING ||
                    status == BatteryManager.BATTERY_STATUS_FULL
        }

        val receiver = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                if (intent != null) read(intent)
            }
        }
        val sticky = ContextCompat.registerReceiver(
            context,
            receiver,
            IntentFilter(Intent.ACTION_BATTERY_CHANGED),
            ContextCompat.RECEIVER_NOT_EXPORTED
        )
        sticky?.let { read(it) }

        onDispose { context.unregisterReceiver(receiver) }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Tes Sensor",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = "Uji sensor HP untuk membantu menilai spot belajar: terang atau tidaknya, " +
                    "posisi HP, dan kondisi baterai.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        // ---------------- Cahaya ----------------
        SensorCard(title = "Cahaya sekitar") {
            val currentLux = lux
            when {
                lightSensor == null -> Text(
                    text = "Sensor cahaya tidak tersedia di perangkat ini.",
                    color = MaterialTheme.colorScheme.error
                )

                currentLux == null -> Text(
                    text = "Menunggu data... Sensor biasanya ada di dekat kamera depan. " +
                            "Coba arahkan ke lampu atau tutup dengan jari.",
                    style = MaterialTheme.typography.bodyMedium
                )

                else -> {
                    val (label, saran) = luxLabel(currentLux)
                    Text(
                        text = "${currentLux.roundToInt()} lx",
                        style = MaterialTheme.typography.displaySmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = label,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    LinearProgressIndicator(
                        progress = { luxProgress(currentLux) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(text = saran, style = MaterialTheme.typography.bodyMedium)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Min ${luxMin?.roundToInt() ?: 0} lx  •  " +
                                    "Maks ${luxMax?.roundToInt() ?: 0} lx",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = {
                            luxMin = lux
                            luxMax = lux
                        }) { Text("Reset") }
                    }
                    Text(
                        text = "Angka bisa berbeda dari luxmeter profesional. " +
                                "Pakai sebagai perkiraan saja.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---------------- Gerak / posisi ----------------
        SensorCard(title = "Gerak dan posisi HP") {
            when {
                accelSensor == null -> Text(
                    text = "Akselerometer tidak tersedia di perangkat ini.",
                    color = MaterialTheme.colorScheme.error
                )

                !hasAccelData -> Text("Menunggu data...")

                else -> {
                    Text(
                        text = "X %.2f   Y %.2f   Z %.2f  (m/s²)".format(ax, ay, az),
                        style = MaterialTheme.typography.bodyLarge
                    )
                    Text(
                        text = "Posisi: ${orientationLabel(ax, ay, az)}",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Guncangan terdeteksi: $shakeCount",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        TextButton(onClick = { shakeCount = 0 }) { Text("Reset") }
                    }
                    Text(
                        text = "Coba guncang HP untuk menambah hitungan.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---------------- Jarak ----------------
        SensorCard(title = "Sensor jarak (proximity)") {
            val currentProx = proximity
            when {
                proxSensor == null -> Text(
                    text = "Sensor jarak tidak tersedia di perangkat ini.",
                    color = MaterialTheme.colorScheme.error
                )

                currentProx == null -> Text("Menunggu data...")

                else -> {
                    val near = currentProx < proxSensor.maximumRange
                    Text(
                        text = if (near) "Dekat (ada benda menutupi)" else "Jauh (tidak terhalang)",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "Nilai: %.1f cm (maks %.1f cm)".format(
                            currentProx,
                            proxSensor.maximumRange
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = "Banyak HP hanya melaporkan dua nilai: dekat dan jauh.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }

        // ---------------- Baterai ----------------
        SensorCard(title = "Baterai") {
            if (batteryPct < 0) {
                Text("Menunggu data...")
            } else {
                Text(
                    text = "$batteryPct%",
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold
                )
                LinearProgressIndicator(
                    progress = { batteryPct / 100f },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = if (charging) "Sedang mengisi daya" else "Tidak sedang mengisi daya",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}

@Composable
private fun SensorCard(
    title: String,
    content: @Composable ColumnScope.() -> Unit
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            content()
        }
    }
}

// =====================================================================
//  FUNGSI BANTU
// =====================================================================

/** Penilaian tingkat terang untuk belajar. Acuan umum: 300-750 lux cocok untuk membaca. */
private fun luxLabel(lux: Float): Pair<String, String> = when {
    lux < 50f -> "Terlalu gelap" to
            "Mata cepat lelah. Cari tempat yang lebih terang atau nyalakan lampu."

    lux < 300f -> "Kurang terang" to
            "Cukup untuk santai, tapi kurang ideal untuk membaca lama."

    lux <= 750f -> "Ideal untuk belajar" to
            "Pas untuk membaca dan menulis. Spot ini layak dicatat."

    lux <= 2000f -> "Sangat terang" to
            "Masih nyaman, tapi layar HP atau laptop bisa terlihat pudar."

    else -> "Silau / di luar ruangan" to
            "Terlalu terang untuk layar. Cari tempat teduh."
}

/** Skala logaritmik 0..10.000 lx supaya perubahan di cahaya redup tetap terlihat. */
private fun luxProgress(lux: Float): Float =
    (ln(1f + lux) / ln(1f + 10_000f)).coerceIn(0f, 1f)

private fun orientationLabel(x: Float, y: Float, z: Float): String = when {
    abs(z) > 8f -> if (z > 0) "Telentang di permukaan datar" else "Telungkup (layar menghadap bawah)"
    abs(y) > 8f -> "Tegak (portrait)"
    abs(x) > 8f -> "Menyamping (landscape)"
    else -> "Miring"
}