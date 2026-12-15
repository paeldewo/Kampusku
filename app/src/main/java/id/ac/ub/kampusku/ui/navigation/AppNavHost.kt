package id.ac.ub.kampusku.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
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

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = viewModel()
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    // Sudah login sebelumnya -> langsung ke layar utama
    val startDestination = remember {
        if (authViewModel.isLoggedIn()) Routes.SPOT else Routes.LOGIN
    }

    // Bar "Halo, nama / Keluar" hanya di empat layar utama
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showSessionBar = currentRoute in listOf(Routes.SPOT, Routes.CATATAN, Routes.TUGAS, Routes.SENSOR)

    Column(modifier = modifier.fillMaxSize()) {
        if (showSessionBar) {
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
