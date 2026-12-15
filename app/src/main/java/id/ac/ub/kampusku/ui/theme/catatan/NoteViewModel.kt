package id.ac.ub.kampusku.ui.theme.catatan

import android.content.Context
import androidx.lifecycle.*
import id.ac.ub.kampusku.local.AppDatabase
import id.ac.ub.kampusku.model.NoteItem
import id.ac.ub.kampusku.network.RetrofitClient
import id.ac.ub.kampusku.network.SupabaseClient
import id.ac.ub.kampusku.repository.CatatanRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

sealed interface NoteUiState {
    object Loading : NoteUiState
    data class Success(val list: List<NoteItem>) : NoteUiState
    data class Error(val msg: String) : NoteUiState
}

class NoteViewModel(private val repo: CatatanRepository) : ViewModel() {
    private val _state = MutableStateFlow<NoteUiState>(NoteUiState.Loading)
    val state = _state.asStateFlow()

    private val _detail = MutableStateFlow<NoteItem?>(null)
    val detail = _detail.asStateFlow()

    private val _message = MutableSharedFlow<String>()
    val message = _message.asSharedFlow()

    val saved = repo.saved.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init { load() }

    fun load() = viewModelScope.launch {
        _state.value = NoteUiState.Loading
        _state.value = try {
            NoteUiState.Success(repo.fetchCatatan())
        } catch (e: Exception) {
            NoteUiState.Error(e.message ?: "Gagal memuat")
        }
    }

    fun add(judul: String, isi: String) = viewModelScope.launch {
        try {
            val baru = repo.add(judul, isi)
            val lama = (_state.value as? NoteUiState.Success)?.list.orEmpty()
            _state.value = NoteUiState.Success(listOf(baru) + lama)
            _message.emit("Catatan berhasil diupload")
        } catch (e: Exception) {
            _message.emit("Gagal upload: ${e.message}")
        }
    }

    fun loadDetail(id: String) = viewModelScope.launch {
        _detail.value = null
        try { _detail.value = repo.fetchDetail(id) }
        catch (e: Exception) { _message.emit("Gagal memuat detail") }
    }

    fun isSaved(id: String) = repo.isSaved(id)
    fun toggleSave(c: NoteItem, currentlySaved: Boolean) = viewModelScope.launch {
        val id = c.id ?: return@launch
        if (currentlySaved) repo.unsave(id) else repo.save(c)
        _message.emit(if (currentlySaved) "Dihapus dari offline" else "Tersimpan offline")
    }
}

class NoteViewModelFactory(private val context: Context) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        val dao = AppDatabase.getInstance(context.applicationContext).catatanDao()
        val userId = "emilys" // sementara
        return NoteViewModel(
            CatatanRepository(RetrofitClient.api, dao, userId)
        ) as T
    }
}
