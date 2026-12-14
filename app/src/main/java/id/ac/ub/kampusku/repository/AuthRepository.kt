package id.ac.ub.kampusku.repository

import id.ac.ub.kampusku.model.LoginRequest
import id.ac.ub.kampusku.model.SignUpRequest
import id.ac.ub.kampusku.network.AuthApiService
import id.ac.ub.kampusku.util.SessionManager

class AuthRepository(
    private val api: AuthApiService,
    private val session: SessionManager
) {

    suspend fun login(email: String, password: String) {
        val cleanEmail = email.trim()
        val response = api.login(request = LoginRequest(cleanEmail, password))
        val nama = response.user?.userMetadata?.get("nama") as? String ?: ""
        session.saveSession(
            accessToken = response.accessToken,
            refreshToken = response.refreshToken,
            email = response.user?.email ?: cleanEmail,
            nama = nama
        )
    }

    suspend fun register(nama: String, email: String, password: String) {
        api.signUp(
            SignUpRequest(
                email = email.trim(),
                password = password,
                data = mapOf("nama" to nama.trim())
            )
        )
    }

    fun logout() = session.clear()

    fun isLoggedIn(): Boolean = session.isLoggedIn()

    fun userName(): String = session.getName()
}