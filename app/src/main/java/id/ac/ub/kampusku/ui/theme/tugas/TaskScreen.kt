package id.ac.ub.kampusku.ui.theme.tugas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.kampusku.model.TaskEntity
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@Composable
fun TaskScreen(
    modifier: Modifier = Modifier,
    onOpenDetail: (Long) -> Unit = {},
    viewModel: TaskViewModel = viewModel()
) {
    val tasks by viewModel.tasks.collectAsStateWithLifecycle()
    val refreshState by viewModel.refreshState.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    val snackbar = remember { SnackbarHostState() }
    var showSelesai by rememberSaveable { mutableStateOf(false) }
    var showDialog by rememberSaveable { mutableStateOf(false) }
    // id tugas yang sedang diedit; null berarti dialog dipakai untuk tambah tugas
    var editingId by rememberSaveable { mutableStateOf<Long?>(null) }

    // Ambil data terbaru setiap layar ini dibuka
    LaunchedEffect(Unit) { viewModel.refresh() }
    // Tampilkan pesan dari ViewModel sebagai Snackbar
    LaunchedEffect(Unit) { viewModel.messages.collect { snackbar.showSnackbar(it) } }

    val belum = tasks.filter { !it.selesai }
    val selesai = tasks.filter { it.selesai }
    val tampil = if (showSelesai) selesai else belum

    Scaffold(
        modifier = modifier,
        snackbarHost = { SnackbarHost(snackbar) },
        contentWindowInsets = WindowInsets(0),
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingId = null
                showDialog = true
            }) {
                Icon(Icons.Default.Add, "Tambah tugas")
            }
        }
    ) { pad ->
        Column(Modifier.padding(pad).padding(horizontal = 16.dp)) {
            Text("Daftar Tugas", style = MaterialTheme.typography.headlineSmall)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = !showSelesai,
                    onClick = { showSelesai = false },
                    label = { Text("Belum selesai (${belum.size})") }
                )
                FilterChip(
                    selected = showSelesai,
                    onClick = { showSelesai = true },
                    label = { Text("Selesai (${selesai.size})") }
                )
            }
            Spacer(Modifier.height(8.dp))

            when {
                tasks.isEmpty() && refreshState is RefreshState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }

                tasks.isEmpty() && refreshState is RefreshState.Error -> {
                    Column(
                        modifier = Modifier.fillMaxSize().padding(32.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Text(
                            text = (refreshState as RefreshState.Error).message,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(12.dp))
                        Button(onClick = { viewModel.refresh() }) { Text("Coba lagi") }
                    }
                }

                tampil.isEmpty() -> {
                    Text(
                        text = if (showSelesai) "Belum ada tugas yang selesai."
                        else "Tidak ada tugas. Tekan + untuk menambah.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        textAlign = TextAlign.Center
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(tampil, key = { it.id }) { task ->
                            TaskCard(
                                task = task,
                                onClick = { onOpenDetail(task.id) },
                                onToggle = { viewModel.toggleSelesai(task) },
                                onEdit = {
                                    editingId = task.id
                                    showDialog = true
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDialog) {
        val editing = tasks.firstOrNull { it.id == editingId }
        TaskDialog(
            task = editing,
            isSubmitting = isSubmitting,
            onDismiss = { showDialog = false },
            onSubmit = { judul, mataKuliah, deskripsi, tenggat ->
                if (editing != null) {
                    viewModel.editTask(editing, judul, mataKuliah, deskripsi, tenggat) {
                        showDialog = false
                    }
                } else {
                    viewModel.addTask(judul, mataKuliah, deskripsi, tenggat) {
                        showDialog = false
                    }
                }
            }
        )
    }
}

@Composable
private fun TaskCard(
    task: TaskEntity,
    onClick: () -> Unit,
    onToggle: () -> Unit,
    onEdit: () -> Unit
) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Checkbox(checked = task.selesai, onCheckedChange = { onToggle() })
            Column(Modifier.weight(1f)) {
                Text(
                    text = task.judul,
                    style = MaterialTheme.typography.titleMedium,
                    textDecoration = if (task.selesai) TextDecoration.LineThrough else null
                )
                if (!task.mataKuliah.isNullOrBlank()) {
                    Text(
                        text = task.mataKuliah,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                if (!task.deskripsi.isNullOrBlank()) {
                    Text(
                        text = task.deskripsi,
                        maxLines = 2,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                if (!task.tenggat.isNullOrBlank()) {
                    Text(
                        text = "Tenggat: ${formatTenggat(task.tenggat)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit tugas")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TaskDialog(
    task: TaskEntity?,
    isSubmitting: Boolean,
    onDismiss: () -> Unit,
    onSubmit: (judul: String, mataKuliah: String, deskripsi: String, tenggat: String?) -> Unit
) {
    // Kalau task tidak null, form terisi data tugas itu (mode edit)
    var judul by remember { mutableStateOf(task?.judul ?: "") }
    var mataKuliah by remember { mutableStateOf(task?.mataKuliah ?: "") }
    var deskripsi by remember { mutableStateOf(task?.deskripsi ?: "") }
    var tenggat by remember { mutableStateOf(task?.tenggat) }
    var showPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (task == null) "Tambah Tugas" else "Edit Tugas") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = judul,
                    onValueChange = { judul = it },
                    label = { Text("Judul tugas") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = mataKuliah,
                    onValueChange = { mataKuliah = it },
                    label = { Text("Mata kuliah (opsional)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi (opsional)") },
                    minLines = 2,
                    maxLines = 4
                )
                OutlinedButton(onClick = { showPicker = true }) {
                    Icon(
                        imageVector = Icons.Default.DateRange,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(tenggat?.let { formatTenggat(it) } ?: "Pilih tenggat (opsional)")
                }
                if (tenggat != null) {
                    TextButton(onClick = { tenggat = null }) { Text("Hapus tenggat") }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(judul, mataKuliah, deskripsi, tenggat) },
                enabled = judul.isNotBlank() && !isSubmitting
            ) { Text(if (isSubmitting) "Menyimpan..." else "Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )

    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = tenggat?.let { parseIsoDate(it) }
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { tenggat = toIsoDate(it) }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Batal") } }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

// Milidetik dari DatePicker (UTC) -> "yyyy-MM-dd" sesuai kolom date di Supabase
private fun toIsoDate(millis: Long): String =
    SimpleDateFormat("yyyy-MM-dd", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .format(Date(millis))

// "yyyy-MM-dd" -> milidetik (UTC) untuk mengisi awal DatePicker
private fun parseIsoDate(iso: String): Long? = runCatching {
    SimpleDateFormat("yyyy-MM-dd", Locale.US)
        .apply { timeZone = TimeZone.getTimeZone("UTC") }
        .parse(iso)?.time
}.getOrNull()

// "2026-12-20" -> "20-12-2026" untuk ditampilkan
private fun formatTenggat(iso: String): String {
    val p = iso.split("-")
    return if (p.size == 3) "${p[2]}-${p[1]}-${p[0]}" else iso
}
