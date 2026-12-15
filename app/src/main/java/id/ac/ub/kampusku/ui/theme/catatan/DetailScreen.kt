package id.ac.ub.kampusku.ui.theme.catatan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(
    id: String,
    onBack: () -> Unit,
    vm: NoteViewModel = viewModel(factory = NoteViewModelFactory(LocalContext.current))
) {
    val detail by vm.detail.collectAsStateWithLifecycle()
    val isSavedFlow = remember(id) { vm.isSaved(id) }
    val isSaved by isSavedFlow.collectAsStateWithLifecycle(false)
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(id) { vm.loadDetail(id) }
    LaunchedEffect(Unit) { vm.message.collect { snackbar.showSnackbar(it) } }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text("Detail Catatan") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Kembali") } }
            )
        }
    ) { pad ->
        val c = detail
        if (c == null) {
            Box(Modifier.padding(pad).fillMaxSize()) { CircularProgressIndicator() }
        } else Column(Modifier.padding(pad).padding(16.dp).verticalScroll(rememberScrollState())) {
            AsyncImage(
                model = c.coverUrl, contentDescription = c.judul,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(200.dp)
            )
            Spacer(Modifier.height(12.dp))
            Text(c.judul, style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(8.dp))
            Text(c.isi)
            Spacer(Modifier.height(16.dp))
            Button(onClick = { vm.toggleSave(c, isSaved) }) {
                Text(if (isSaved) "Hapus dari Offline" else "Simpan ke Offline")
            }
        }
    }
}