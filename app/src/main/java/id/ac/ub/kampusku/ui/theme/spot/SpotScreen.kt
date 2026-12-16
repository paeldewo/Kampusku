package id.ac.ub.kampusku.ui.theme.spot

import androidx.compose.foundation.clickable
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material.icons.filled.Add
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Surface
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import id.ac.ub.kampusku.ui.components.ScreenHeader
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.kampusku.ui.theme.KampuskuTheme
import id.ac.ub.kampusku.util.hasLightSensor
import id.ac.ub.kampusku.util.lightCategory
import id.ac.ub.kampusku.util.openRouteInMaps
import id.ac.ub.kampusku.util.openSpotInMaps
import id.ac.ub.kampusku.util.rememberLightLux

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SpotScreen(
    modifier: Modifier = Modifier,
    viewModel: SpotViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val favorit by viewModel.favoritSpots.collectAsStateWithLifecycle()
    val isSubmitting by viewModel.isSubmitting.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showForm by rememberSaveable { mutableStateOf(false) }
    val favoritIds = remember(favorit) { favorit.map { it.id }.toSet() }

    // Tampilkan pesan dari ViewModel sebagai Snackbar
    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {

            ScreenHeader("Spot Belajar", "Cari tempat nyaman untuk belajar", Modifier.padding(horizontal = 16.dp))

            // ---------- Pilihan tab ----------
            Row(
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    label = { Text("Semua Spot") }
                )
                FilterChip(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    label = { Text("Favorit (${favorit.size})") }
                )
            }

            // ---------- Isi ----------
            if (selectedTab == 0) {
                when (val state = uiState) {
                    is SpotUiState.Loading -> {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator()
                        }
                    }

                    is SpotUiState.Error -> {
                        StateMessage(
                            text = state.message,
                            actionLabel = "Coba lagi",
                            onAction = viewModel::loadSpots
                        )
                    }

                    is SpotUiState.Success -> {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(
                                items = state.spots,
                                key = { it.id ?: it.hashCode() }
                            ) { spot ->
                                val lat = spot.latitude
                                val lng = spot.longitude
                                SpotCard(
                                    namaSpot = spot.namaSpot,
                                    ulasan = spot.ulasan,
                                    pengulas = spot.pengulas,
                                    cahayaLux = spot.cahayaLux,
                                    alamat = spot.alamat,
                                    onDelete = spot.id?.takeIf { spot.userId != null && spot.userId == viewModel.userId }
                                        ?.let { id -> { viewModel.deleteSpot(id) } },
                                    isFavorit = spot.id in favoritIds,
                                    foto = spot.foto.orEmpty(),
                                    onToggleFavorit = {
                                        viewModel.toggleFavorit(spot, spot.id in favoritIds)
                                    },
                                    onOpenMaps = { openSpotInMaps(context, spot.namaSpot, lat, lng) },
                                    onOpenRoute = if (lat != null && lng != null) {
                                        { openRouteInMaps(context, lat, lng) }
                                    } else null
                                )
                            }
                        }
                    }
                }
            } else {
                if (favorit.isEmpty()) {
                    StateMessage(
                        text = "Belum ada spot favorit.\nTekan ikon hati pada sebuah spot untuk menyimpannya."
                    )
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(items = favorit, key = { it.id }) { spot ->
                            val lat = spot.latitude
                            val lng = spot.longitude
                            SpotCard(
                                namaSpot = spot.namaSpot,
                                ulasan = spot.ulasan,
                                pengulas = spot.pengulas,
                                cahayaLux = spot.cahayaLux,
                                alamat = spot.alamat,
                                isFavorit = true,
                                foto = (uiState as? SpotUiState.Success)?.spots
                                    ?.find { it.id == spot.id }?.foto.orEmpty(),
                                onToggleFavorit = { viewModel.removeFavorit(spot.id) },
                                onOpenMaps = { openSpotInMaps(context, spot.namaSpot, lat, lng) },
                                onOpenRoute = if (lat != null && lng != null) {
                                    { openRouteInMaps(context, lat, lng) }
                                } else null
                            )
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = { showForm = true },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        ) { Icon(Icons.Default.Add, "Tambah spot") }

        if (showForm) {
            ModalBottomSheet(onDismissRequest = { showForm = false }) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp)
                    ) {
                        SpotForm(isSubmitting) { nama, ulasan, pengulas, lux, lat, lng, alamat, foto, selesai ->
                            viewModel.addSpot(nama, ulasan, pengulas, lux, lat, lng, alamat, foto) {
                                selesai()
                                showForm = false
                            }
                        }
                    }

                    SnackbarHost(
                        hostState = snackbarHostState,
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(16.dp)
                    )
                }
            }
        } else {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .padding(16.dp)
            )
        }
    }
}

// ================= Komponen-komponen kecil =================

@Composable
private fun SpotForm(
    isSubmitting: Boolean,
    onSubmit: (
        namaSpot: String,
        ulasan: String,
        pengulas: String,
        cahayaLux: Int?,
        latitude: Double?,
        longitude: Double?,
        alamat: String?,
        foto: List<Uri>,
        onSuccess: () -> Unit
    ) -> Unit
) {
    var namaSpot by rememberSaveable { mutableStateOf("") }
    var ulasan by rememberSaveable { mutableStateOf("") }
    var pengulas by rememberSaveable { mutableStateOf("") }

    // Titik hasil pilih di peta
    var latitude by rememberSaveable { mutableStateOf<Double?>(null) }
    var longitude by rememberSaveable { mutableStateOf<Double?>(null) }
    var alamat by rememberSaveable { mutableStateOf<String?>(null) }
    var showPicker by rememberSaveable { mutableStateOf(false) }

    var foto by remember { mutableStateOf<List<Uri>>(emptyList()) }
    val pilihFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia()
    ) { dipilih -> if (dipilih.isNotEmpty()) foto = dipilih }

    // Sensor cahaya: nilai terus diperbarui selama form tampil
    val context = LocalContext.current
    val sensorTersedia = remember { hasLightSensor(context) }
    val lux by rememberLightLux()
    val luxSaatIni = lux

    if (showPicker) {
        LocationPickerDialog(
            initialLat = latitude,
            initialLng = longitude,
            onDismiss = { showPicker = false },
            onConfirm = { lat, lng, alamatDipilih ->
                latitude = lat
                longitude = lng
                alamat = alamatDipilih
                showPicker = false
            }
        )
    }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Bagikan spot favoritmu",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            OutlinedTextField(
                value = namaSpot,
                onValueChange = { namaSpot = it },
                label = { Text("Nama tempat / kafe") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = ulasan,
                onValueChange = { ulasan = it },
                label = { Text("Ulasan (Wi-Fi, colokan, suasana)") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = pengulas,
                onValueChange = { pengulas = it },
                label = { Text("Nama kamu (kosongkan jika anonim)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            // ---------- Foto ----------
            if (foto.isNotEmpty()) FotoGeser(foto)
            OutlinedButton(
                onClick = {
                    pilihFoto.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (foto.isEmpty()) "Tambah foto" else "Ganti foto (${foto.size} dipilih)")
            }

            // ---------- Titik lokasi ----------
            if (latitude != null && longitude != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Titik lokasi",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = alamat ?: "Titik sudah dipilih",
                            style = MaterialTheme.typography.bodyMedium,
                            maxLines = 3
                        )
                    }
                    TextButton(onClick = { showPicker = true }) { Text("Ubah titik") }
                }
            } else {
                OutlinedButton(
                    onClick = { showPicker = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Pilih titik di peta")
                }
            }

            Text(
                text = when {
                    !sensorTersedia -> "Sensor cahaya tidak tersedia di perangkat ini"
                    luxSaatIni == null -> "Membaca sensor cahaya..."
                    else -> "Pencahayaan: ${lightCategory(luxSaatIni.toInt())} (${luxSaatIni.toInt()} lux)"
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Button(
                onClick = {
                    onSubmit(
                        namaSpot, ulasan, pengulas, luxSaatIni?.toInt(),
                        latitude, longitude, alamat, foto
                    ) {
                        // Kosongkan form hanya kalau berhasil terkirim
                        namaSpot = ""
                        ulasan = ""
                        pengulas = ""
                        latitude = null
                        longitude = null
                        alamat = null
                        foto = emptyList()
                    }
                },
                enabled = !isSubmitting,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isSubmitting) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                    Spacer(Modifier.width(8.dp))
                    Text("Mengirim...")
                } else {
                    Text("Bagikan Spot")
                }
            }
        }
    }
}

@Composable
private fun SpotCard(
    namaSpot: String,
    ulasan: String,
    pengulas: String,
    cahayaLux: Int?,
    alamat: String?,
    isFavorit: Boolean,
    onToggleFavorit: () -> Unit,
    onOpenMaps: () -> Unit,
    onOpenRoute: (() -> Unit)?,
    onDelete: (() -> Unit)? = null,
    foto: List<String> = emptyList()
) {
    val warna = MaterialTheme.colorScheme
    var tanyaHapus by remember { mutableStateOf(false) }
    if (tanyaHapus && onDelete != null) {
        AlertDialog(
            onDismissRequest = { tanyaHapus = false },
            title = { Text("Hapus spot ini?") },
            text = { Text("$namaSpot akan hilang untuk semua pengguna.") },
            confirmButton = {
                TextButton(onClick = { tanyaHapus = false; onDelete() }) { Text("Hapus") }
            },
            dismissButton = { TextButton(onClick = { tanyaHapus = false }) { Text("Batal") } }
        )
    }
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier.size(48.dp).background(warna.primaryContainer, RoundedCornerShape(14.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Place, null, tint = warna.onPrimaryContainer)
                }
                Column(Modifier.weight(1f).padding(horizontal = 12.dp)) {
                    Text(namaSpot, style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold)
                    Text("Dibagikan oleh $pengulas", style = MaterialTheme.typography.labelMedium,
                        color = warna.onSurfaceVariant)
                }
                if (onDelete != null) {
                    IconButton(onClick = { tanyaHapus = true }) {
                        Icon(Icons.Default.Delete, "Hapus spot", tint = warna.error)
                    }
                }
                IconButton(onClick = onToggleFavorit) {
                    Icon(
                        if (isFavorit) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isFavorit) "Hapus dari favorit" else "Simpan ke favorit",
                        tint = if (isFavorit) warna.primary else warna.onSurfaceVariant
                    )
                }
            }

            if (foto.isNotEmpty()) FotoGeser(foto)

            Text(ulasan, style = MaterialTheme.typography.bodyLarge)

            if (!alamat.isNullOrBlank()) {
                Row {
                    Icon(Icons.Default.Place, null, Modifier.size(16.dp), tint = warna.onSurfaceVariant)
                    Spacer(Modifier.width(6.dp))
                    Text(alamat.trim().trimEnd(','), maxLines = 2,
                        style = MaterialTheme.typography.bodySmall, color = warna.onSurfaceVariant)
                }
            }

            if (cahayaLux != null) {
                Surface(color = warna.surfaceVariant, shape = RoundedCornerShape(50)) {
                    Text("${lightCategory(cahayaLux)}, $cahayaLux lux",
                        style = MaterialTheme.typography.labelMedium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onOpenMaps, modifier = Modifier.weight(1f)) {
                    Text(if (onOpenRoute != null) "Lihat di Maps" else "Buka Maps")
                }
                if (onOpenRoute != null) {
                    OutlinedButton(onClick = onOpenRoute, modifier = Modifier.weight(1f)) { Text("Rute") }
                }
            }
        }
    }
}

// Foto yang bisa digeser. Diketuk untuk melihat utuh di layar penuh.
@Composable
private fun FotoGeser(foto: List<Any>) {
    val pager = rememberPagerState { foto.size }
    var buka by remember { mutableStateOf(false) }

    Box {
        HorizontalPager(state = pager) { i ->
            AsyncImage(
                model = foto[i],
                contentDescription = "Buka foto ${i + 1}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxWidth().height(200.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { buka = true }
            )
        }
        if (foto.size > 1) {
            NomorFoto(pager.currentPage, foto.size, Modifier.align(Alignment.BottomEnd).padding(8.dp))
        }
    }

    if (buka) {
        Dialog(
            onDismissRequest = { buka = false },
            properties = DialogProperties(usePlatformDefaultWidth = false)
        ) {
            val penuh = rememberPagerState(initialPage = pager.currentPage) { foto.size }
            Box(Modifier.fillMaxSize().background(Color.Black)) {
                HorizontalPager(state = penuh, modifier = Modifier.fillMaxSize()) { i ->
                    AsyncImage(
                        model = foto[i],
                        contentDescription = "Foto ${i + 1}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                TextButton(
                    onClick = { buka = false },
                    modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                ) { Text("Tutup", color = Color.White) }
                if (foto.size > 1) {
                    NomorFoto(penuh.currentPage, foto.size,
                        Modifier.align(Alignment.BottomCenter).padding(24.dp))
                }
            }
        }
    }
}

@Composable
private fun NomorFoto(halaman: Int, jumlah: Int, modifier: Modifier = Modifier) {
    Surface(color = Color.Black.copy(alpha = 0.6f), shape = RoundedCornerShape(50), modifier = modifier) {
        Text(
            "${halaman + 1}/$jumlah",
            color = Color.White,
            style = MaterialTheme.typography.labelMedium,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun StateMessage(
    text: String,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        if (actionLabel != null && onAction != null) {
            Spacer(Modifier.height(16.dp))
            Button(onClick = onAction) { Text(actionLabel) }
        }
    }
}

// ---------------------------------------------------------------------------
// Composable Preview (hanya tampil di Android Studio, tidak mengubah aplikasi)
// ---------------------------------------------------------------------------

// Preview 1: kartu lengkap milik pengguna sendiri (lux, alamat, rute, hapus).
@Preview(showBackground = true, name = "Spot lengkap")
@Composable
private fun SpotCardLengkapPreview() {
    KampuskuTheme {
        Box(Modifier.padding(16.dp)) {
            SpotCard(
                namaSpot = "Kafe Contoh",
                ulasan = "Wi-Fi kencang, banyak colokan, suasana tenang.",
                pengulas = "Ayla",
                cahayaLux = 180,
                alamat = "Jl. Veteran, Kec. Lowokwaru, Kota Malang",
                isFavorit = true,
                onToggleFavorit = {},
                onOpenMaps = {},
                onOpenRoute = {},
                onDelete = {}
            )
        }
    }
}

// Preview 2: spot lama tanpa lux, alamat, dan koordinat.
@Preview(showBackground = true, name = "Spot lama tanpa lux dan koordinat")
@Composable
private fun SpotCardSederhanaPreview() {
    KampuskuTheme {
        Box(Modifier.padding(16.dp)) {
            SpotCard(
                namaSpot = "Perpustakaan Pusat",
                ulasan = "Tenang dan sejuk, cocok untuk belajar lama.",
                pengulas = "Anonim",
                cahayaLux = null,
                alamat = null,
                isFavorit = false,
                onToggleFavorit = {},
                onOpenMaps = {},
                onOpenRoute = null
            )
        }
    }
}