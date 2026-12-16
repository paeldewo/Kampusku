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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import id.ac.ub.kampusku.model.NoteItem

@Composable
fun NoteScreen(
    onOpenDetail: (String) -> Unit,
    vm: NoteViewModel = viewModel(factory = NoteViewModelFactory(LocalContext.current))
) {
    val state by vm.state.collectAsStateWithLifecycle()
    val saved by vm.saved.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    var showSaved by remember { mutableStateOf(false) }
    var showDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.message.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            FloatingActionButton(onClick = { showDialog = true }) {
                Icon(Icons.Default.Add, "Tambah")
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp)) {
            ScreenHeader("Catatan", "Ringkasan kuliahmu di satu tempat")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(!showSaved, { showSaved = false }, { Text("Online") })
                FilterChip(showSaved, { showSaved = true }, { Text("Tersimpan") })
            }
            Spacer(Modifier.height(8.dp))

            if (showSaved) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(saved, key = { it.id }) {
                        NoteCard(NoteItem(it.id, it.judul, it.isi)) { onOpenDetail(it.id) }
                    }
                }
            } else when (val s = state) {
                is NoteUiState.Loading -> CircularProgressIndicator()
                is NoteUiState.Error -> Column {
                    Text(s.msg, color = MaterialTheme.colorScheme.error)
                    Button(onClick = { vm.load() }) { Text("Coba lagi") }
                }
                is NoteUiState.Success -> LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(s.list, key = { it.id ?: it.judul }) { n ->
                        NoteCard(n) { n.id?.let(onOpenDetail) }
                    }
                }
            }
        }
    }

    if (showDialog) TambahDialog(
        onDismiss = { showDialog = false },
        onSubmit = { j, i -> vm.add(j, i); showDialog = false }
    )
}

@Composable
fun NoteCard(n: NoteItem, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column {
            AsyncImage(
                model = n.coverUrl, contentDescription = n.judul,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(140.dp)
            )
            Column(Modifier.padding(12.dp)) {
                Text(n.judul, style = MaterialTheme.typography.titleMedium)
                Text(n.isi, maxLines = 2, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@Composable
fun TambahDialog(onDismiss: () -> Unit, onSubmit: (String, String) -> Unit) {
    var judul by remember { mutableStateOf("") }
    var isi by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Tambah Catatan") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(judul, { judul = it }, label = { Text("Judul Mata Kuliah") })
                OutlinedTextField(isi, { isi = it }, label = { Text("Isi Ringkasan") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(judul.trim(), isi.trim()) },
                enabled = judul.isNotBlank() && isi.isNotBlank()
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
}