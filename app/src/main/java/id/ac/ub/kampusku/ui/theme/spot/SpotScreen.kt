package id.ac.ub.kampusku.ui.theme.spot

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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.kampusku.util.hasLightSensor
import id.ac.ub.kampusku.util.lightCategory
import id.ac.ub.kampusku.util.openRouteInMaps
import id.ac.ub.kampusku.util.openSpotInMaps
import id.ac.ub.kampusku.util.rememberLightLux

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
    val favoritIds = remember(favorit) { favorit.map { it.id }.toSet() }

    // Tampilkan pesan dari ViewModel sebagai Snackbar
    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {

            // ---------- Header ----------
            Column(modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp)) {
                Text(
                    text = "Spot Belajar",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "Temukan dan bagikan tempat belajar yang nyaman",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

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
                            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                SpotForm(
                                    isSubmitting = isSubmitting,
                                    onSubmit = viewModel::addSpot
                                )
                            }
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
                                    isFavorit = spot.id in favoritIds,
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
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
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

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(16.dp)
        )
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
                label = { Text("Nama kamu (opsional)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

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
                        latitude, longitude, alamat
                    ) {
                        // Kosongkan form hanya kalau berhasil terkirim
                        namaSpot = ""
                        ulasan = ""
                        pengulas = ""
                        latitude = null
                        longitude = null
                        alamat = null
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
    onOpenRoute: (() -> Unit)?
) {
    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = namaSpot,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = "Oleh $pengulas",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onToggleFavorit) {
                    Icon(
                        imageVector = if (isFavorit) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = if (isFavorit) "Hapus dari favorit" else "Simpan ke favorit",
                        tint = if (isFavorit) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(8.dp))
            Text(text = ulasan, style = MaterialTheme.typography.bodyMedium)

            if (!alamat.isNullOrBlank()) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = alamat,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }

            // Hanya tampil kalau spot ini punya data sensor
            if (cahayaLux != null) {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Pencahayaan: ${lightCategory(cahayaLux)} ($cahayaLux lux)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(12.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = onOpenMaps) {
                    Icon(
                        imageVector = Icons.Default.Place,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    // Spot lama tanpa koordinat hanya bisa dicari lewat nama
                    Text(if (onOpenRoute != null) "Lihat di Maps" else "Buka Maps")
                }
                if (onOpenRoute != null) {
                    OutlinedButton(onClick = onOpenRoute) { Text("Rute") }
                }
            }
        }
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