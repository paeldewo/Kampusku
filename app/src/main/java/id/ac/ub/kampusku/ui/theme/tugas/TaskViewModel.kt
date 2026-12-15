package id.ac.ub.kampusku.ui.theme.tugas

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import id.ac.ub.kampusku.local.AppDatabase
import id.ac.ub.kampusku.model.TaskEntity
import id.ac.ub.kampusku.network.SupabaseClient
import id.ac.ub.kampusku.repository.TaskRepository
import id.ac.ub.kampusku.util.SessionManager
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

// Kondisi pengambilan data dari server
sealed interface RefreshState {
    data object Idle : RefreshState
    data object Loading : RefreshState
    data class Error(val message: String) : RefreshState
}

class TaskViewModel(application: Application) : AndroidViewModel(application) {

    private val session = SessionManager(application)

    // Merakit Repository: Supabase (online) + Room (lokal).
    // Token login dibaca setiap kali request, karena tabel "tugas" hanya
    // bisa diakses pengguna yang sudah login.
    private val repository = TaskRepository(
        api = SupabaseClient.createTaskApi { session.getAccessToken() },
        dao = AppDatabase.getInstance(application).taskDao()
    )

    // Daftar tugas dari Room (otomatis update)
    val tasks: StateFlow<List<TaskEntity>> = repository.tugas
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _refreshState = MutableStateFlow<RefreshState>(RefreshState.Idle)
    val refreshState: StateFlow<RefreshState> = _refreshState.asStateFlow()

    // True saat form sedang mengirim, untuk menonaktifkan tombol
    private val _isSubmitting = MutableStateFlow(false)
    val isSubmitting: StateFlow<Boolean> = _isSubmitting.asStateFlow()

    // Pesan sekali tampil untuk Snackbar
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    fun refresh() {
        viewModelScope.launch {
            _refreshState.value = RefreshState.Loading
            try {
                repository.refresh()
                _refreshState.value = RefreshState.Idle
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                val msg = e.toFriendlyMessage()
                _refreshState.value = RefreshState.Error(msg)
                // Kalau sudah ada data lokal, cukup beri tahu lewat Snackbar
                if (tasks.value.isNotEmpty()) _messages.trySend("$msg (menampilkan data tersimpan)")
            }
        }
    }

    // onSuccess dipanggil kalau berhasil, dipakai layar untuk menutup dialog
    fun addTask(
        judul: String,
        mataKuliah: String,
        deskripsi: String,
        tenggat: String?,
        onSuccess: () -> Unit
    ) {
        if (judul.isBlank()) {
            _messages.trySend("Judul tugas wajib diisi")
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            try {
                repository.add(judul, mataKuliah, deskripsi, tenggat)
                _messages.trySend("Tugas berhasil ditambahkan")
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

    // Simpan hasil edit. onSuccess dipakai layar untuk menutup dialog.
    fun editTask(
        task: TaskEntity,
        judul: String,
        mataKuliah: String,
        deskripsi: String,
        tenggat: String?,
        onSuccess: () -> Unit
    ) {
        if (judul.isBlank()) {
            _messages.trySend("Judul tugas wajib diisi")
            return
        }
        viewModelScope.launch {
            _isSubmitting.value = true
            try {
                repository.edit(task, judul, mataKuliah, deskripsi, tenggat)
                _messages.trySend("Tugas berhasil diperbarui")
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

    // Centang / hapus centang tugas
    fun toggleSelesai(task: TaskEntity) {
        viewModelScope.launch {
            try {
                repository.setSelesai(task, !task.selesai)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _messages.trySend(e.toFriendlyMessage())
            }
        }
    }

    // Ubah error teknis jadi kalimat yang mudah dipahami
    private fun Exception.toFriendlyMessage(): String = when (this) {
        is IOException -> "Tidak ada koneksi internet"
        is HttpException ->
            if (code() == 401) "Sesi habis, silakan keluar lalu masuk lagi"
            else "Server bermasalah (kode ${code()})"
        else -> "Terjadi kesalahan, coba lagi"
    }
}
