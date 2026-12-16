package id.ac.ub.kampusku.ui.theme.tugas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

/**
 * Detail satu tugas. Datanya dibaca dari Room (daftar yang sama dengan TaskScreen),
 * jadi tidak butuh request baru dan tetap terbuka saat offline.
 * Id tugas dikirim lewat argumen route "tugas/{id}".
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    id: Long,
    onBack: () -> Unit,
    viewModel: TaskViewModel = viewModel()
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    LaunchedEffect(Unit) { viewModel.messages.collect { snackbar.showSnackbar(it) } }

    val task = tasks.firstOrNull { it.id == id }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("Detail Tugas") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        }
    ) { pad ->
        when {
            task != null -> Column(
                Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = task.judul,
                    style = MaterialTheme.typography.headlineSmall,
                    textDecoration = if (task.selesai) TextDecoration.LineThrough else null
                )
                if (!task.mataKuliah.isNullOrBlank()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = task.mataKuliah,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(Modifier.height(12.dp))
                Card(Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        DetailRow(
                            label = "Status",
                            value = if (task.selesai) "Selesai" else "Belum selesai"
                        )
                        DetailRow(
                            label = "Tenggat",
                            value = task.tenggat?.takeIf { it.isNotBlank() }
                                ?.let { formatTenggat(it) } ?: "Tidak ada tenggat"
                        )
                        DetailRow(
                            label = "Deskripsi",
                            value = task.deskripsi?.takeIf { it.isNotBlank() }
                                ?: "Tidak ada deskripsi"
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Button(onClick = { viewModel.toggleSelesai(task) }) {
                    Text(if (task.selesai) "Tandai Belum Selesai" else "Tandai Selesai")
                }
            }

            // Daftar Room belum terisi: tunggu sebentar
            tasks.isEmpty() -> Box(
                Modifier.padding(pad).fillMaxSize(),
                contentAlignment = Alignment.Center
            ) { CircularProgressIndicator() }

            else -> Box(
                Modifier.padding(pad).fillMaxSize().padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "Tugas tidak ditemukan.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(text = value, style = MaterialTheme.typography.bodyLarge)
    }
}

// "2026-12-20" -> "20-12-2026" (sama dengan format di TaskScreen)
private fun formatTenggat(iso: String): String {
    val p = iso.split("-")
    return if (p.size == 3) "${p[2]}-${p[1]}-${p[0]}" else iso
}
