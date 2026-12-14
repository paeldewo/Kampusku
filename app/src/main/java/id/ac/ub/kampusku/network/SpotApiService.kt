package id.ac.ub.kampusku.network

import id.ac.ub.kampusku.model.SpotItem
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface SpotApiService {

    // GET {SUPABASE_URL}/rest/v1/spots?select=*&order=created_at.desc
    @GET("spots")
    suspend fun getSpots(
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): List<SpotItem>

    // POST {SUPABASE_URL}/rest/v1/spots
    // "return=representation" bikin Supabase mengembalikan baris yang baru dibuat
    // (lengkap dengan id), bentuknya list berisi 1 item.
    @Headers("Prefer: return=representation")
    @POST("spots")
    suspend fun addSpot(@Body spot: SpotItem): List<SpotItem>
}