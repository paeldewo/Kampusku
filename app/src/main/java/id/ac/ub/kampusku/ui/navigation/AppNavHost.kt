package id.ac.ub.kampusku.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import id.ac.ub.kampusku.local.AppDatabase
import id.ac.ub.kampusku.ui.theme.catatan.DetailScreen
import id.ac.ub.kampusku.ui.theme.catatan.NoteScreen
import id.ac.ub.kampusku.ui.theme.login.AuthViewModel
import id.ac.ub.kampusku.ui.theme.login.LoginScreen
import id.ac.ub.kampusku.ui.theme.login.RegisterScreen
import id.ac.ub.kampusku.ui.theme.sensor.SensorScreen
import id.ac.ub.kampusku.ui.theme.spot.SpotScreen
import id.ac.ub.kampusku.ui.theme.tugas.TaskScreen
import kotlinx.coroutines.launch

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val SPOT = "spot"
    const val CATATAN = "catatan"
    const val TUGAS = "tugas"
    const val SENSOR = "sensor"
    const val DETAIL = "catatan/{id}"

    fun detail(id: Long) = "catatan/$id"
}

// Empat tab di navigasi bawah: Spot, Catatan, Tugas, Sensor
private data class TabItem(val route: String, val label: String, val icon: ImageVector)

private val tabs = listOf(
    TabItem(Routes.SPOT, "Spot", Icons.Default.Place),
    TabItem(Routes.CATATAN, "Catatan", Icons.Default.Edit),
    TabItem(Routes.TUGAS, "Tugas", Icons.Default.CheckCircle),
    TabItem(Routes.SENSOR, "Sensor", Icons.Default.Settings)
)

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    navController: NavHostController = rememberNavController(),
    authViewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Sudah login sebelumnya -> langsung ke layar utama
    val startDestination = remember {
        if (authViewModel.isLoggedIn()) Routes.SPOT else Routes.LOGIN
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTabs = tabs.any { it.route == currentRoute }

    Scaffold(
        modifier = modifier,
        contentWindowInsets = WindowInsets(0),
        bottomBar = {
            if (showTabs) {
                // windowInsets 0: jarak ke tombol navigasi sistem sudah diatur MainActivity
                NavigationBar(windowInsets = WindowInsets(0)) {
                    tabs.forEach { tab ->
                        NavigationBarItem(
                            selected = currentRoute == tab.route,
                            onClick = {
                                navController.navigate(tab.route) {
                                    popUpTo(Routes.SPOT) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = tab.label) },
                            label = { Text(tab.label) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.padding(innerPadding).fillMaxSize()) {
            if (showTabs) {
                SessionBar(
                    nama = authViewModel.userName(),
                    onLogout = {
                        // Cache tugas milik akun ini dihapus supaya tidak terlihat akun lain
                        scope.launch {
                            AppDatabase.getInstance(context).taskDao().clear()
                        }
                        authViewModel.logout()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.SPOT) { inclusive = true }
                        }
                    }
                )
            }

            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.weight(1f)
            ) {
                composable(Routes.LOGIN) {
                    LoginScreen(
                        onLoginSuccess = {
                            navController.navigate(Routes.SPOT) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        },
                        onGoToRegister = { navController.navigate(Routes.REGISTER) }
                    )
                }

                composable(Routes.REGISTER) {
                    RegisterScreen(
                        onRegisterSuccess = { navController.popBackStack() },
                        onBackToLogin = { navController.popBackStack() }
                    )
                }

                composable(Routes.SPOT) {
                    SpotScreen()
                }

                composable(Routes.CATATAN) {
                    NoteScreen(
                        onOpenDetail = { id -> navController.navigate(Routes.detail(id)) }
                    )
                }

                composable(
                    route = Routes.DETAIL,
                    arguments = listOf(navArgument("id") { type = NavType.LongType })
                ) { entry ->
                    DetailScreen(
                        id = entry.arguments?.getLong("id") ?: 0L,
                        onBack = { navController.popBackStack() }
                    )
                }

                composable(Routes.TUGAS) {
                    TaskScreen()
                }

                composable(Routes.SENSOR) {
                    SensorScreen()
                }
            }
        }
    }
}

@Composable
private fun SessionBar(nama: String, onLogout: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = if (nama.isBlank()) "Halo!" else "Halo, $nama",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        TextButton(onClick = onLogout) {
            Text("Keluar")
        }
    }
}
