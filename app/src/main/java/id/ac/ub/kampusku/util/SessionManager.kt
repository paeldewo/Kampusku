package id.ac.ub.kampusku.util

import android.content.Context
import androidx.core.content.edit
import android.util.Base64
import org.json.JSONObject

/**
 * Menyimpan sesi login di SharedPreferences, jadi pengguna
 * tidak perlu login ulang setiap membuka aplikasi.
 */
class SessionManager(context: Context) {

    private val prefs = context.applicationContext
        .getSharedPreferences("kampusku_session", Context.MODE_PRIVATE)

    fun saveSession(accessToken: String, refreshToken: String?, email: String, nama: String) {
        prefs.edit {
            putString(KEY_TOKEN, accessToken)
            putString(KEY_REFRESH, refreshToken)
            putString(KEY_EMAIL, email)
            putString(KEY_NAMA, nama)
        }
    }

    fun isLoggedIn(): Boolean = !prefs.getString(KEY_TOKEN, null).isNullOrBlank()

    fun getAccessToken(): String = prefs.getString(KEY_TOKEN, "").orEmpty()

    fun getName(): String = prefs.getString(KEY_NAMA, "").orEmpty()

    fun getEmail(): String = prefs.getString(KEY_EMAIL, "").orEmpty()
    // Id pengguna diambil dari klaim "sub" di token login (sama seperti di SpotViewModel)
    fun getUserId(): String = runCatching {
        val isi = getAccessToken().split(".")[1]
        JSONObject(String(Base64.decode(isi, Base64.URL_SAFE))).getString("sub")
    }.getOrDefault("")

    fun clear() {
        prefs.edit { clear() }
    }

    private companion object {
        const val KEY_TOKEN = "access_token"
        const val KEY_REFRESH = "refresh_token"
        const val KEY_EMAIL = "email"
        const val KEY_NAMA = "nama"
    }
}