package id.ac.ub.kampusku.ui.theme.spot

import android.Manifest
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import id.ac.ub.kampusku.util.PlaceResult
import id.ac.ub.kampusku.util.PlaceSearch
import id.ac.ub.kampusku.util.getCurrentLocation
import id.ac.ub.kampusku.util.hasLocationPermission
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapListener
import org.osmdroid.events.ScrollEvent
import org.osmdroid.events.ZoomEvent
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.CustomZoomButtonsController
import org.osmdroid.views.MapView
import java.io.File
import java.util.Locale

// Dipakai kalau izin lokasi ditolak dan belum ada titik sebelumnya (Monas, Jakarta)
private const val DEFAULT_LAT = -6.1754
private const val DEFAULT_LNG = 106.8272

/**
 * Pemilih titik layar penuh ala Gojek/Shopee: pin tetap di tengah, peta yang digeser.
 * Alamat terisi otomatis setelah peta berhenti bergerak. Kotak cari hanya mempercepat
 * perpindahan peta; titik akhirnya tetap titik di bawah pin.
 */
@Composable
fun LocationPickerDialog(
    initialLat: Double?,
    initialLng: Double?,
    onDismiss: () -> Unit,
    onConfirm: (latitude: Double, longitude: Double, alamat: String) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            PickerContent(initialLat, initialLng, onDismiss, onConfirm)
        }
    }
}

@Composable
private fun PickerContent(
    initialLat: Double?,
    initialLng: Double?,
    onDismiss: () -> Unit,
    onConfirm: (latitude: Double, longitude: Double, alamat: String) -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    // osmdroid wajib tahu User-Agent dan folder cache. cacheDir: tanpa izin penyimpanan.
    remember {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidBasePath = File(context.cacheDir, "osmdroid")
            osmdroidTileCache = File(context.cacheDir, "osmdroid/tiles")
        }
        true
    }

    val startLat = initialLat ?: DEFAULT_LAT
    val startLng = initialLng ?: DEFAULT_LNG

    var mapView by remember { mutableStateOf<MapView?>(null) }
    var center by remember { mutableStateOf(GeoPoint(startLat, startLng)) }
    var alamat by remember { mutableStateOf<String?>(null) }
    var loadingAlamat by remember { mutableStateOf(true) }

    var query by remember { mutableStateOf("") }
    var results by remember { mutableStateOf<List<PlaceResult>>(emptyList()) }
    var searching by remember { mutableStateOf(false) }
    var searchMessage by remember { mutableStateOf<String?>(null) }

    suspend fun moveToMyLocation() {
        val location = getCurrentLocation(context)
        if (location == null) {
            Toast.makeText(
                context,
                "Lokasimu belum terbaca. Nyalakan GPS lalu coba lagi, atau geser peta manual.",
                Toast.LENGTH_LONG
            ).show()
        } else {
            mapView?.controller?.animateTo(GeoPoint(location.latitude, location.longitude))
        }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { granted ->
        if (granted.values.any { it }) {
            scope.launch { moveToMyLocation() }
        } else {
            Toast.makeText(context, "Izin lokasi ditolak. Geser peta secara manual.", Toast.LENGTH_SHORT).show()
        }
    }

    fun requestMyLocation() {
        if (hasLocationPermission(context)) {
            scope.launch { moveToMyLocation() }
        } else {
            permissionLauncher.launch(
                arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
            )
        }
    }

    // Spot baru: buka peta langsung di posisi pengguna (kalau izin sudah ada).
    // Mengubah titik lama: peta mulai dari titik itu.
    LaunchedEffect(Unit) {
        if (initialLat == null && hasLocationPermission(context)) moveToMyLocation()
    }

    // Debounce: alamat dicari 0,7 detik setelah peta berhenti bergerak
    LaunchedEffect(center) {
        loadingAlamat = true
        delay(700)
        alamat = PlaceSearch.reverse(center.latitude, center.longitude)
        loadingAlamat = false
    }

    DisposableEffect(Unit) {
        onDispose {
            mapView?.let {
                it.onPause()
                it.onDetach()
            }
            mapView = null
        }
    }

    fun doSearch(focus: FocusManager) {
        if (query.isBlank() || searching) return
        focus.clearFocus()
        scope.launch {
            searching = true
            searchMessage = null
            val found = PlaceSearch.search(query, center.latitude, center.longitude)
            results = found
            searchMessage = if (found.isEmpty()) {
                "Tempat tidak ditemukan atau tidak ada koneksi. Geser peta secara manual."
            } else null
            searching = false
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {

        // ---------- Peta ----------
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                MapView(ctx).apply {
                    setTileSource(TileSourceFactory.MAPNIK)
                    setMultiTouchControls(true)
                    isTilesScaledToDpi = true
                    zoomController.setVisibility(CustomZoomButtonsController.Visibility.NEVER)
                    minZoomLevel = 4.0
                    controller.setZoom(17.0)
                    controller.setCenter(GeoPoint(startLat, startLng))
                    addMapListener(object : MapListener {
                        override fun onScroll(event: ScrollEvent?): Boolean {
                            val c = mapCenter
                            center = GeoPoint(c.latitude, c.longitude)
                            return false
                        }

                        override fun onZoom(event: ZoomEvent?): Boolean {
                            val c = mapCenter
                            center = GeoPoint(c.latitude, c.longitude)
                            return false
                        }
                    })
                    onResume()
                    mapView = this
                }
            }
        )

        // ---------- Pin tetap di tengah (ujung bawah pin tepat di titik tengah peta) ----------
        Icon(
            imageVector = Icons.Default.Place,
            contentDescription = "Titik yang dipilih",
            tint = MaterialTheme.colorScheme.error,
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-24).dp)
                .size(48.dp)
        )

        // ---------- Atas: tutup + kotak cari ----------
        Column(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                    OutlinedTextField(
                        value = query,
                        onValueChange = { query = it },
                        placeholder = { Text("Cari nama tempat (opsional)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                        keyboardActions = KeyboardActions(onSearch = { doSearch(focusManager) }),
                        trailingIcon = {
                            if (searching) {
                                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                            } else {
                                IconButton(onClick = { doSearch(focusManager) }) {
                                    Icon(Icons.Default.Search, contentDescription = "Cari")
                                }
                            }
                        },
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp, top = 4.dp, bottom = 4.dp)
                    )
                }
            }

            if (results.isNotEmpty() || searchMessage != null) {
                Card(colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)) {
                    Column {
                        searchMessage?.let {
                            Text(
                                text = it,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                        results.forEachIndexed { index, place ->
                            if (index > 0) HorizontalDivider()
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        mapView?.controller?.animateTo(
                                            GeoPoint(place.latitude, place.longitude)
                                        )
                                        mapView?.controller?.setZoom(18.0)
                                        query = place.name
                                        results = emptyList()
                                        searchMessage = null
                                    }
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = place.name,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = place.address,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }
        }

        // ---------- Bawah: tombol lokasiku + alamat + konfirmasi ----------
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            FilledTonalButton(onClick = { requestMyLocation() }) {
                Icon(Icons.Default.Place, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.size(6.dp))
                Text("Lokasiku")
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Titik lokasi",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = when {
                            loadingAlamat -> "Mencari alamat..."
                            alamat != null -> alamat.orEmpty()
                            else -> "Alamat tidak ditemukan, titik tetap bisa dipakai"
                        },
                        style = MaterialTheme.typography.bodyMedium,
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.height(12.dp))
                    Button(
                        onClick = {
                            val fallback = String.format(
                                Locale.US, "%.5f, %.5f", center.latitude, center.longitude
                            )
                            onConfirm(center.latitude, center.longitude, alamat ?: fallback)
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Gunakan lokasi ini")
                    }
                }
            }
        }
    }
}