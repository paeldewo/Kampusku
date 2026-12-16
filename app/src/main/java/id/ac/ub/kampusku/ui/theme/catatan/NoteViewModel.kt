package id.ac.ub.kampusku.ui.theme.catatan

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.*
import androidx.lifecycle.viewmodel.compose.viewModel
import id.ac.ub.kampusku.local.AppDatabase
import id.ac.ub.kampusku.model.NoteItem
import id.ac.ub.kampusku.network.RetrofitClient
import id.ac.ub.kampusku.repository.CatatanRepository
import id.ac.ub.kampusku.util.SessionManager
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

// State untuk daftar catatan PUBLIK (online)
sealed interface NoteUiState {
    object Loading : NoteUiState
    data class Success(val list: List<NoteItem>) : NoteUiState
    data class Error(val msg: String) : NoteUiState
}

class NoteViewModel(private val repo: CatatanRepository, val userId: String) : ViewModel() {

    // Catatan pribadi (Room) milik user yang login
    val myNotes = repo.myNotes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _publik = MutableStateFlow<NoteUiState>(NoteUiState.Loading)
    val publik = _publik.asStateFlow()

    private val _publikDetail = MutableStateFlow<NoteItem?>(null)
    val publikDetail = _publikDetail.asStateFlow()

    private val _busy = MutableStateFlow(false)
    val busy = _busy.asStateFlow()

    private val _message = Channel<String>(Channel.BUFFERED)
    val message = _message.receiveAsFlow()

    fun observe(id: String) = repo.observe(id)
    suspend fun ambil(id: String) = repo.get(id)

    fun loadPublik() = viewModelScope.launch {
        _publik.value = NoteUiState.Loading
        _publik.value = try {
            NoteUiState.Success(repo.fetchPublic())
        } catch (e: Exception) {
            NoteUiState.Error(e.message ?: "Gagal memuat (cek internet)")
        }
    }

    fun loadPublikDetail(id: String) = viewModelScope.launch {
        _publikDetail.value = null
        try { _publikDetail.value = repo.fetchPublicDetail(id) }
        catch (e: Exception) { _message.send("Gagal memuat catatan") }
    }

    /** id == null -> catatan baru. onSelesai(true) kalau sinkron aman. */
    fun simpan(id: String?, judul: String, isi: String, onSelesai: (Boolean) -> Unit) =
        viewModelScope.launch {
            _busy.value = true
            try {
                val sinkron = if (id == null) { repo.create(judul, isi); true }
                else repo.update(id, judul, isi)
                onSelesai(sinkron)
            } finally { _busy.value = false }
        }

    fun hapus(id: String, onSelesai: () -> Unit) = viewModelScope.launch {
        _busy.value = true
        try { repo.delete(id); onSelesai() }
        catch (e: Exception) { _message.send("Gagal menghapus (catatan online butuh internet)") }
        finally { _busy.value = false }
    }

    fun bagikan(id: String, share: Boolean) = viewModelScope.launch {
        _busy.value = true
        try {
            repo.setPublic(id, share)
            _message.send(if (share) "Catatan sekarang bisa dilihat semua orang"
            else "Catatan kembali pribadi (offline)")
        } catch (e: Exception) {
            _message.send("Gagal mengubah status (butuh internet)")
        } finally { _busy.value = false }
    }
}

class NoteViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val app = context.applicationContext
        val session = SessionManager(app)
        val userId = session.getUserId()
        val repo = CatatanRepository(
            api = RetrofitClient.api,
            dao = AppDatabase.getInstance(app).catatanDao(),
            userId = userId,
            penulis = session.getName().ifBlank { "Mahasiswa" }
        )
        return NoteViewModel(repo, userId) as T
    }
}

// key = userId, supaya setelah ganti akun tidak memakai ViewModel akun sebelumnya
@Composable
fun rememberNoteViewModel(): NoteViewModel {
    val context = LocalContext.current
    val uid = SessionManager(context).getUserId()
    return viewModel(key = "note_$uid", factory = NoteViewModelFactory(context))
}