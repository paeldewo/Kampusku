package id.ac.ub.kampusku.model

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    val email: String,
    val password: String
)

data class SignUpRequest(
    val email: String,
    val password: String,
    // Dikirim sebagai metadata, lalu disalin ke tabel profiles oleh trigger SQL
    val data: Map<String, String>
)

data class AuthUser(
    val id: String? = null,
    val email: String? = null,
    @SerializedName("user_metadata")
    val userMetadata: Map<String, Any>? = null
)

data class AuthResponse(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("refresh_token")
    val refreshToken: String? = null,
    val user: AuthUser? = null
)

// Bentuk pesan error dari Supabase Auth
data class AuthError(
    @SerializedName("error_code")
    val errorCode: String? = null,
    val msg: String? = null
)