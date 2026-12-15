package id.ac.ub.kampusku.ui.navigation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import id.ac.ub.kampusku.ui.theme.catatan.DetailScreen
import id.ac.ub.kampusku.ui.theme.catatan.NoteScreen
import id.ac.ub.kampusku.ui.theme.login.AuthViewModel
import id.ac.ub.kampusku.ui.theme.login.LoginScreen
import id.ac.ub.kampusku.ui.theme.login.RegisterScreen
import id.ac.ub.kampusku.ui.theme.sensor.SensorScreen
import id.ac.ub.kampusku.ui.theme.spot.SpotScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"

    // Tiga layar utama (muncul di bottom bar)
    const val SPOT = "spot"
    const val CATATAN = "catatan"
    const val SENSOR = "sensor"

    // Layar detail catatan, argumen: id catatan
    const val DETAIL = "detail/{id}"
    fun detail(id: Long) = "detail/$id"
}

@Composable
fun AppNavHost(
    navController: NavHostController,
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = viewModel()
) {
    // Sudah login sebelumnya -> langsung ke layar utama
    val startDestination = remember {
        if (authViewModel.isLoggedIn()) Routes.SPOT else Routes.LOGIN
    }

    val logout = {
        authViewModel.logout()
        navController.navigate(Routes.LOGIN) {
            // Buang semua layar utama dari tumpukan, apa pun tab yang sedang dibuka
            popUpTo(Routes.SPOT) { inclusive = true }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier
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
            MainTab(nama = authViewModel.userName(), onLogout = logout) {
                SpotScreen(modifier = Modifier.weight(1f))
            }
        }

        composable(Routes.CATATAN) {
            MainTab(nama = authViewModel.userName(), onLogout = logout) {
                Box(Modifier.weight(1f).fillMaxWidth()) {
                    NoteScreen(onOpenDetail = { id -> navController.navigate(Routes.detail(id)) })
                }
            }
        }

        composable(Routes.SENSOR) {
            MainTab(nama = authViewModel.userName(), onLogout = logout) {
                SensorScreen(modifier = Modifier.weight(1f))
            }
        }

        composable(
            route = Routes.DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val id = entry.arguments?.getLong("id") ?: return@composable
            DetailScreen(id = id, onBack = { navController.popBackStack() })
        }
    }
}

/** Pembungkus layar utama: bar sapaan + tombol Keluar di atas, isi layar di bawahnya. */
@Composable
private fun MainTab(
    nama: String,
    onLogout: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(modifier = Modifier.fillMaxSize()) {
        SessionBar(nama = nama, onLogout = onLogout)
        content()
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