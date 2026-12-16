package id.ac.ub.kampusku.ui.theme.catatan

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun formatWaktu(ms: Long): String =
    SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(ms))

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    id: String,
    onBack: () -> Unit,
    onEdit: (String) -> Unit,
    vm: NoteViewModel = rememberNoteViewModel()
) {
    val noteFlow = remember(id) { vm.observe(id) }
    val note by noteFlow.collectAsStateWithLifecycle(null)
    val busy by vm.busy.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current
    var konfirmasiHapus by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.message.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("Catatan") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } },
                actions = {
                    IconButton(onClick = { onEdit(id) }) { Icon(Icons.Default.Edit, "Edit") }
                    IconButton(onClick = { konfirmasiHapus = true }) { Icon(Icons.Default.Delete, "Hapus") }
                }
            )
        }
    ) { pad ->
        val c = note
        if (c == null) {
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else Column(Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState())) {
            Text(c.judul, style = MaterialTheme.typography.headlineSmall)
            Text(
                "Diperbarui ${formatWaktu(c.updatedAt)}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(12.dp))

            // Pengaturan privasi: default pribadi, saklar untuk membagikan
            Card(Modifier.fillMaxWidth()) {
                Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            if (c.isPublic) "Dibagikan (online)" else "Pribadi (hanya di perangkat ini)",
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            if (c.isPublic) "Semua pengguna bisa membaca catatan ini."
                            else "Tidak ada orang lain yang bisa melihatnya.",
                            style = MaterialTheme.typography.bodySmall
                        )
                    }
                    Switch(
                        checked = c.isPublic,
                        onCheckedChange = { vm.bagikan(c.id, it) },
                        enabled = !busy
                    )
                }
            }

            if (c.isPublic) {
                Spacer(Modifier.height(12.dp))
                AsyncImage(
                    model = "https://picsum.photos/seed/${c.remoteId ?: c.id}/400/220",
                    contentDescription = c.judul,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(180.dp)
                )
            }
            Spacer(Modifier.height(16.dp))
            Text(c.isi, style = MaterialTheme.typography.bodyLarge)
        }
    }

    if (konfirmasiHapus) AlertDialog(
        onDismissRequest = { konfirmasiHapus = false },
        title = { Text("Hapus catatan?") },
        text = { Text("Catatan ini akan dihapus permanen.") },
        confirmButton = {
            TextButton(onClick = {
                konfirmasiHapus = false
                vm.hapus(id) {
                    Toast.makeText(context, "Catatan dihapus", Toast.LENGTH_SHORT).show()
                    onBack()
                }
            }) { Text("Hapus") }
        },
        dismissButton = { TextButton(onClick = { konfirmasiHapus = false }) { Text("Batal") } }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PublikDetailScreen(
    id: String,
    onBack: () -> Unit,
    vm: NoteViewModel = rememberNoteViewModel()
) {
    val n by vm.publikDetail.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(id) { vm.loadPublikDetail(id) }
    LaunchedEffect(Unit) { vm.message.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("Catatan Publik") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        }
    ) { pad ->
        val c = n
        if (c == null) {
            Box(Modifier.padding(pad).fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        } else Column(Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState())) {
            AsyncImage(
                model = c.coverUrl, contentDescription = c.judul,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(200.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(c.judul, style = MaterialTheme.typography.headlineSmall)
            Text(
                "oleh ${c.penulis ?: "Anonim"}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (c.userId == vm.userId) {
                Text(
                    "Ini catatanmu. Untuk mengedit, buka lewat tab Catatanku.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }
            Spacer(Modifier.height(12.dp))
            Text(c.isi, style = MaterialTheme.typography.bodyLarge)
        }
    }
}