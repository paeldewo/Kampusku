package id.ac.ub.kampusku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import id.ac.ub.kampusku.ui.navigation.AppNavHost
import id.ac.ub.kampusku.ui.theme.KampuskuTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            KampuskuTheme {
                KampuskuApp()
            }
        }
    }
}

/**
 * Kerangka utama aplikasi.
 *
 * Scaffold di sini hanya mengatur jarak ke status bar dan tombol navigasi sistem (edge-to-edge).
 * Navigasi bawah (Spot, Catatan, Tugas, Sensor), bar sesi, dan semua route diatur di
 * AppNavHost supaya hanya ada satu sumber kebenaran untuk daftar route.
 */
@Composable
private fun KampuskuApp() {
    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        AppNavHost(modifier = Modifier.padding(innerPadding))
    }
}