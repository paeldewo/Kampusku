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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import id.ac.ub.kampusku.ui.theme.login.AuthViewModel
import id.ac.ub.kampusku.ui.theme.login.LoginScreen
import id.ac.ub.kampusku.ui.theme.login.RegisterScreen
import id.ac.ub.kampusku.ui.theme.spot.SpotScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val SPOT = "spot"
}

@Composable
fun AppNavHost(
    modifier: Modifier = Modifier,
    authViewModel: AuthViewModel = viewModel()
) {
    val navController = rememberNavController()
    // Sudah login sebelumnya -> langsung ke layar utama
    val startDestination = remember {
        if (authViewModel.isLoggedIn()) Routes.SPOT else Routes.LOGIN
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
            Column(modifier = Modifier.fillMaxSize()) {
                SessionBar(
                    nama = authViewModel.userName(),
                    onLogout = {
                        authViewModel.logout()
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.SPOT) { inclusive = true }
                        }
                    }
                )
                SpotScreen(modifier = Modifier.weight(1f))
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