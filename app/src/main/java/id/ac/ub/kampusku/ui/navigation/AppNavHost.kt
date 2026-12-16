package id.ac.ub.kampusku.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.text.font.FontWeight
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
import id.ac.ub.kampusku.ui.theme.tugas.TaskDetailScreen
import id.ac.ub.kampusku.ui.theme.tugas.TaskScreen
import kotlinx.coroutines.launch
import id.ac.ub.kampusku.ui.theme.catatan.EditorScreen
import id.ac.ub.kampusku.ui.theme.catatan.PublikDetailScreen

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val SPOT = "spot"
    const val CATATAN = "catatan"
    const val TUGAS = "tugas"
    const val SENSOR = "sensor"
    const val DETAIL = "catatan/{id}"
    const val TUGAS_DETAIL = "tugas/{id}"

    fun detail(id: Long) = "catatan/$id"
    fun tugasDetail(id: Long) = "tugas/$id"
    fun detail(id: String) = "catatan/$id"
    const val PUBLIK_DETAIL = "catatan_publik/{id}"
    const val EDITOR = "catatan_edit?id={id}"

    fun publikDetail(id: String) = "catatan_publik/$id"
    fun editor(id: String? = null) = if (id == null) "catatan_edit" else "catatan_edit?id=$id"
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
    val showSessionBar = currentRoute in listOf(
        Routes.SPOT,
        Routes.CATATAN,
        Routes.TUGAS,
        Routes.SENSOR
    )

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
                        popUpTo(Routes.SPOT) {
                            inclusive = true
                        }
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

            composable(Routes.SPOT) { SpotScreen() }

            composable(Routes.CATATAN) {
                NoteScreen(
                    onOpenDetail = { id -> navController.navigate(Routes.detail(id)) },
                    onOpenPublik = { id -> navController.navigate(Routes.publikDetail(id)) },
                    onAdd = { navController.navigate(Routes.editor()) }
                )
            }

            composable(
                route = Routes.DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                DetailScreen(
                    id = entry.arguments?.getString("id") ?: "",
                    onBack = { navController.popBackStack() },
                    onEdit = { id -> navController.navigate(Routes.editor(id)) }
                )
            }

            composable(
                route = Routes.PUBLIK_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.StringType })
            ) { entry ->
                PublikDetailScreen(
                    id = entry.arguments?.getString("id") ?: "",
                    onBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Routes.EDITOR,
                arguments = listOf(navArgument("id") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                })
            ) { entry ->
                EditorScreen(
                    id = entry.arguments?.getString("id"),
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.TUGAS) {
                TaskScreen(
                    onOpenDetail = { id -> navController.navigate(Routes.tugasDetail(id)) }
                )
            }

            composable(
                route = Routes.TUGAS_DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entry ->
                TaskDetailScreen(
                    id = entry.arguments?.getLong("id") ?: 0L,
                    onBack = { navController.popBackStack() }
                )
            }

            composable(Routes.SENSOR) { SensorScreen() }
        }
    }
}

@Composable
private fun SessionBar(
    nama: String,
    onLogout: () -> Unit
) {
    var tanya by remember {
        mutableStateOf(false)
    }

    val warna = MaterialTheme.colorScheme

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = 8.dp,
                top = 8.dp,
                bottom = 4.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(40.dp)
                .background(warna.primary, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Text(
                nama.take(1).uppercase().ifBlank { "K" },
                color = warna.onPrimary,
                style = MaterialTheme.typography.titleMedium
            )
        }

        Column(
            Modifier
                .weight(1f)
                .padding(horizontal = 12.dp)
        ) {
            Text(
                "Selamat datang",
                style = MaterialTheme.typography.labelMedium,
                color = warna.onSurfaceVariant
            )

            Text(
                nama.replaceFirstChar { it.uppercase() }
                    .ifBlank { "Mahasiswa" },
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
        }

        IconButton(onClick = { tanya = true }) {
            Icon(
                Icons.Filled.ExitToApp,
                contentDescription = "Keluar",
                tint = warna.onSurfaceVariant
            )
        }
    }

    if (tanya) {
        AlertDialog(
            onDismissRequest = {
                tanya = false
            },
            title = {
                Text("Keluar dari akun?")
            },
            text = {
                Text("Kamu perlu masuk lagi untuk membuka KampusKu.")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        tanya = false
                        onLogout()
                    }
                ) {
                    Text("Keluar")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    tanya = false
                }) {
                    Text("Batal")
                }
            }
        )
    }
}