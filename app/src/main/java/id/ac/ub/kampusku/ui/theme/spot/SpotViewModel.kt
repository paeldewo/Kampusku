package id.ac.ub.kampusku.ui.theme.spot

import android.net.Uri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import android.util.Base64
import id.ac.ub.kampusku.util.SessionManager
import org.json.JSONObject
import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ub.kampusku.local.AppDatabase
import id.ac.ub.kampusku.model.SpotEntity
import id.ac.ub.kampusku.model.SpotItem
import id.ac.ub.kampusku.model.toEntity
import id.ac.ub.kampusku.network.SupabaseClient
import id.ac.ub.kampusku.repository.SpotRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

// Tiga kemungkinan kondisi layar (sesuai rancangan: Loading, Success, Error)
sealed interface SpotUiState {
    data object Loading : SpotUiState
    data class Success(val spots: List<SpotItem>) : SpotUiState
    data class Error(val message: String) : SpotUiState
}

class SpotViewModel(application: Application) : AndroidViewModel(application) {

    // Merakit Repository: Supabase (online) + Room (lokal)
    private val repository = SpotRepository(
        api = SupabaseClient.spotApi,
        dao = AppDatabase.getInstance(application).spotDao()
    )

    private val session = SessionManager(application)

    // Id pengguna diambil dari klaim "sub" di token login
    val userId: String? = runCatching {
        val isi = session.getAccessToken().split(".")[1]
        JSONObject(String(Base64.decode(isi, Base64.URL_SAFE))).getString("sub")
    }.getOrNull()

    // State daftar spot online
    private val _uiState = MutableStateFlow<SpotUiState>(SpotUiState.Loading)
    val uiState: StateFlow<SpotUiState> = _uiState.asStateFlow()

    // State daftar favorit dari Room (otomatis update)
    val favoritSpots: StateFlow<List<SpotEntity>> = repository.favoritSpots
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // True saat form sedang mengirim, untuk menonaktifkan tombol
    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    // Pesan sekali tampil untuk Snackbar (tidak muncul ulang saat layar diputar)
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    init {
        loadSpots()
    }

    // ---------- ONLINE ----------

    fun loadSpots() {
        viewModelScope.launch {
            _uiState.value = SpotUiState.Loading
            try {
                _uiState.value = SpotUiState.Success(repository.fetchSpots())
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = SpotUiState.Error(e.toFriendlyMessage())
            }
        }
    }

    // onSuccess dipanggil kalau berhasil, dipakai layar untuk mengosongkan form
    fun addSpot(
        namaSpot: String,
        ulasan: String,
        pengulas: String,
        cahayaLux: Int?,
        latitude: Double?,
        longitude: Double?,
        alamat: String?,
        fotoUri: List<Uri>,
        onSuccess: () -> Unit
    ) {
        if (namaSpot.isBlank() || ulasan.isBlank()) {
            _messages.trySend("Nama spot dan ulasan wajib diisi")
            return
        }
        if (latitude == null || longitude == null) {
            _messages.trySend("Pilih titik lokasi di peta dulu")
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            try {
                val token = session.getAccessToken()
                val resolver = getApplication<Application>().contentResolver
                val foto = fotoUri.map { uri ->
                    val isi = withContext(Dispatchers.IO) {
                        resolver.openInputStream(uri)?.use { it.readBytes() }
                    } ?: throw IOException("Foto tidak terbaca")
                    repository.uploadFoto(isi, resolver.getType(uri) ?: "image/jpeg", token)
                }
                val created = repository.addSpot(namaSpot, ulasan, pengulas, cahayaLux, latitude, longitude, alamat, session.getAccessToken(), foto)
                val current = (_uiState.value as? SpotUiState.Success)?.spots.orEmpty()
                _uiState.value = SpotUiState.Success(listOf(created) + current)
                _messages.trySend("Spot berhasil dibagikan")
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _messages.trySend(e.toFriendlyMessage())
            } finally {
                _isSubmitting.value = false
            }
        }
    }

    fun deleteSpot(id: Long) {
        viewModelScope.launch {
            try {
                if (repository.deleteSpot(id, session.getAccessToken())) {
                    val current = (_uiState.value as? SpotUiState.Success)?.spots.orEmpty()
                    _uiState.value = SpotUiState.Success(current.filterNot { it.id == id })
                    _messages.trySend("Spot dihapus")
                } else {
                    _messages.trySend("Spot ini tidak bisa kamu hapus")
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _messages.trySend(e.toFriendlyMessage())
            }
        }
    }

    // ---------- LOKAL (Room) ----------

    // Satu tombol untuk simpan / hapus favorit
    fun toggleFavorit(spot: SpotItem, sudahFavorit: Boolean) {
        val id = spot.id ?: return
        viewModelScope.launch {
            if (sudahFavorit) {
                repository.removeFavorit(id)
                _messages.trySend("Dihapus dari favorit")
            } else {
                repository.saveFavorit(spot.toEntity())
                _messages.trySend("Disimpan ke favorit")
            }
        }
    }

    // Hapus langsung dari tab Favorit
    fun removeFavorit(id: Long) {
        viewModelScope.launch { repository.removeFavorit(id) }
    }

    // Ubah error teknis jadi kalimat yang mudah dipahami
    private fun Exception.toFriendlyMessage(): String = when (this) {
        is IOException -> "Tidak ada koneksi internet"
        is HttpException -> if (code() == 401) "Sesi habis, keluar lalu masuk lagi" else "Server bermasalah (kode ${code()})"
        else -> "Terjadi kesalahan, coba lagi"
    }
}