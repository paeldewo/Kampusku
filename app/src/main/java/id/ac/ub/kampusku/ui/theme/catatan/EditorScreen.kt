package id.ac.ub.kampusku.ui.theme.catatan

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditorScreen(
    id: String?,                       // null = catatan baru
    onBack: () -> Unit,
    vm: NoteViewModel = rememberNoteViewModel()
) {
    var judul by rememberSaveable { mutableStateOf("") }
    var isi by rememberSaveable { mutableStateOf("") }
    var siap by rememberSaveable { mutableStateOf(id == null) }
    val busy by vm.busy.collectAsStateWithLifecycle()
    val snackbar = remember { SnackbarHostState() }
    val context = LocalContext.current

    // Mode edit: isi form sekali dari Room
    LaunchedEffect(id) {
        if (!siap && id != null) {
            vm.ambil(id)?.let { judul = it.judul; isi = it.isi }
            siap = true
        }
    }
    LaunchedEffect(Unit) { vm.message.collect { snackbar.showSnackbar(it) } }

    val jumlahKata = remember(isi) { isi.trim().split(Regex("\\s+")).count { it.isNotEmpty() } }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        topBar = {
            TopAppBar(
                title = { Text(if (id == null) "Tulis Catatan" else "Edit Catatan") },
                navigationIcon = { TextButton(onClick = onBack) { Text("Batal") } },
                actions = {
                    TextButton(
                        enabled = siap && !busy && judul.isNotBlank() && isi.isNotBlank(),
                        onClick = {
                            vm.simpan(id, judul.trim(), isi.trimEnd()) { sinkron ->
                                Toast.makeText(
                                    context,
                                    if (sinkron) "Catatan tersimpan"
                                    else "Tersimpan di perangkat, belum tersinkron online. Cek internet lalu simpan lagi.",
                                    Toast.LENGTH_LONG
                                ).show()
                                onBack()
                            }
                        }
                    ) { Text("Simpan") }
                }
            )
        }
    ) { pad ->
        Column(Modifier.padding(pad).imePadding().padding(16.dp)) {
            OutlinedTextField(
                value = judul, onValueChange = { judul = it },
                label = { Text("Judul / Mata Kuliah") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = isi, onValueChange = { isi = it },
                label = { Text("Isi catatan") },
                supportingText = { Text("$jumlahKata kata") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                modifier = Modifier.fillMaxWidth().weight(1f)
            )
        }
    }
}