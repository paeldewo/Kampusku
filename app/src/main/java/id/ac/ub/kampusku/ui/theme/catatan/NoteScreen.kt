package id.ac.ub.kampusku.ui.theme.catatan

import id.ac.ub.kampusku.ui.components.ScreenHeader
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage

@Composable
fun NoteScreen(
    onOpenDetail: (String) -> Unit,
    onOpenPublik: (String) -> Unit,
    onAdd: () -> Unit,
    vm: NoteViewModel = rememberNoteViewModel()
) {
    val mine by vm.myNotes.collectAsStateWithLifecycle()
    val publik by vm.publik.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var showPublik by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.message.collect { snackbar.showSnackbar(it) } }
    LaunchedEffect(showPublik) { if (showPublik) vm.loadPublik() }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            FloatingActionButton(onClick = onAdd) { Icon(Icons.Default.Add, "Tulis catatan") }
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp)) {
            ScreenHeader("Catatan", "Ringkasan kuliahmu di satu tempat")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(!showPublik, { showPublik = false }, { Text("Catatanku") })
                FilterChip(showPublik, { showPublik = true }, { Text("Publik") })
            }
            Spacer(Modifier.height(8.dp))

            if (!showPublik) {
                if (mine.isEmpty()) {
                    Text(
                        "Belum ada catatan. Tekan + untuk mulai menulis.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(mine, key = { it.id }) { c ->
                        NoteCard(
                            judul = c.judul, isi = c.isi, coverUrl = null,
                            label = if (c.isPublic) "Dibagikan (online)" else "Pribadi (offline)"
                        ) { onOpenDetail(c.id) }
                    }
                }
            } else when (val s = publik) {
                is NoteUiState.Loading -> CircularProgressIndicator()
                is NoteUiState.Error -> Column {
                    Text(s.msg, color = MaterialTheme.colorScheme.error)
                    Button(onClick = { vm.loadPublik() }) { Text("Coba lagi") }
                }
                is NoteUiState.Success -> LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(s.list, key = { it.id ?: it.judul }) { n ->
                        NoteCard(
                            judul = n.judul, isi = n.isi, coverUrl = n.coverUrl,
                            label = "oleh ${n.penulis ?: "Anonim"}"
                        ) { n.id?.let(onOpenPublik) }
                    }
                }
            }
        }
    }
}

@Composable
fun NoteCard(
    judul: String,
    isi: String,
    coverUrl: String?,
    label: String,
    onClick: () -> Unit
) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column {
            if (coverUrl != null) AsyncImage(
                model = coverUrl, contentDescription = judul,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(140.dp)
            )
            Column(Modifier.padding(12.dp)) {
                Text(label, style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary)
                Text(judul, style = MaterialTheme.typography.titleMedium,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(isi, maxLines = 2, overflow = TextOverflow.Ellipsis,
                    style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}