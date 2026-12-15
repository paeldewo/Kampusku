package id.ac.ub.kampusku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import id.ac.ub.kampusku.ui.navigation.AppNavHost
import id.ac.ub.kampusku.ui.navigation.Routes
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

private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem(Routes.SPOT, "Spot", Icons.Filled.Place),
    TabItem(Routes.CATATAN, "Catatan", Icons.Filled.Edit),
    TabItem(Routes.TUGAS, "Tugas", Icons.Filled.CheckCircle),
    TabItem(Routes.SENSOR, "Sensor", Icons.Filled.Settings)
)

/**
 * Kerangka utama aplikasi.
 *
 * NavController dibuat di sini supaya bottom bar bisa tahu layar mana yang sedang terbuka.
 * Bottom bar hanya muncul di empat layar utama (Spot, Catatan, Tugas, Sensor). Di Login, Register,
 * dan Detail Catatan ia disembunyikan.
 */
@Composable
private fun KampuskuApp() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = tabs.any { it.route == currentRoute }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    // Kembali ke Spot sebagai dasar, simpan posisi tiap tab
                                    popUpTo(Routes.SPOT) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        AppNavHost(
            navController = navController,
            modifier = Modifier.padding(innerPadding)
        )
    }
}