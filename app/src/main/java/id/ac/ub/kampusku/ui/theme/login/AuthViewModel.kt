package id.ac.ub.kampusku.ui.theme.login

import android.app.Application
import android.util.Patterns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.gson.Gson
import id.ac.ub.kampusku.model.AuthError
import id.ac.ub.kampusku.network.SupabaseClient
import id.ac.ub.kampusku.repository.AuthRepository
import id.ac.ub.kampusku.util.SessionManager
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import retrofit2.HttpException
import java.io.IOException

data class AuthUiState(
    val isLoading: Boolean = false,
    val error: String? = null
)

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = AuthRepository(
        api = SupabaseClient.authApi,
        session = SessionManager(application)
    )

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun isLoggedIn(): Boolean = repository.isLoggedIn()

    fun userName(): String = repository.userName()

    fun logout() = repository.logout()

    fun clearError() {
        _uiState.update { it.copy(error = null) }
    }

    fun login(email: String, password: String, onSuccess: () -> Unit) {
        if (email.isBlank() || password.isBlank()) {
            showError("Email dan kata sandi wajib diisi")
            return
        }
        launchAuth(onSuccess) { repository.login(email, password) }
    }

    fun register(nama: String, email: String, password: String, onSuccess: () -> Unit) {
        when {
            nama.isBlank() -> showError("Nama wajib diisi")
            !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() ->
                showError("Format email tidak valid")
            password.length < 6 -> showError("Kata sandi minimal 6 karakter")
            else -> launchAuth(onSuccess) { repository.register(nama, email, password) }
        }
    }

    private fun launchAuth(onSuccess: () -> Unit, block: suspend () -> Unit) {
        viewModelScope.launch {
            _uiState.value = AuthUiState(isLoading = true)
            try {
                block()
                _uiState.value = AuthUiState()
                onSuccess()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _uiState.value = AuthUiState(error = e.toFriendlyMessage())
            }
        }
    }

    private fun showError(message: String) {
        _uiState.value = AuthUiState(error = message)
    }

    private fun Exception.toFriendlyMessage(): String = when (this) {
        is IOException -> "Tidak ada koneksi internet"
        is HttpException -> {
            val raw = response()?.errorBody()?.string().orEmpty()
            val code = try {
                Gson().fromJson(raw, AuthError::class.java)?.errorCode
            } catch (e: Exception) {
                null
            }
            when (code) {
                "invalid_credentials" -> "Email atau kata sandi salah"
                "user_already_exists", "email_exists" -> "Email sudah terdaftar"
                "email_not_confirmed" -> "Email belum dikonfirmasi"
                "weak_password" -> "Kata sandi terlalu lemah"
                "over_request_rate_limit", "over_email_send_rate_limit" ->
                    "Terlalu banyak percobaan, coba lagi sebentar"
                else -> "Gagal (kode ${code()}), coba lagi"
            }
        }
        else -> "Terjadi kesalahan, coba lagi"
    }
}