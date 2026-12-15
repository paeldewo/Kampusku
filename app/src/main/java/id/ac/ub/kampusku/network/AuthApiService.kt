package id.ac.ub.kampusku.network

import id.ac.ub.kampusku.model.AuthResponse
import id.ac.ub.kampusku.model.LoginRequest
import id.ac.ub.kampusku.model.SignUpRequest
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Query

interface AuthApiService {

    @POST("auth/v1/signup")
    suspend fun signUp(@Body request: SignUpRequest)

    @POST("auth/v1/token")
    suspend fun login(
        @Query("grant_type") grantType: String = "password",
        @Body request: LoginRequest
    ): AuthResponse
}