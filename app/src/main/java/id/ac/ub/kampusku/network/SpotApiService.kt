package id.ac.ub.kampusku.network

import retrofit2.http.Path
import okhttp3.RequestBody
import okhttp3.ResponseBody
import retrofit2.http.DELETE
import retrofit2.http.Header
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
    suspend fun addSpot(
        @Header("Authorization") auth: String,
        @Body spot: SpotItem
    ): List<SpotItem>

    // Unggah satu foto ke bucket "spot-foto"
    @POST("/storage/v1/object/spot-foto/{nama}")
    suspend fun uploadFoto(
        @Header("Authorization") auth: String,
        @Header("Content-Type") tipe: String,
        @Path("nama") nama: String,
        @Body isi: RequestBody
    ): ResponseBody

    // DELETE {SUPABASE_URL}/rest/v1/spots?id=eq.{id}
    @Headers("Prefer: return=representation")
    @DELETE("spots")
    suspend fun deleteSpot(
        @Header("Authorization") auth: String,
        @Query("id") id: String
    ): List<SpotItem>
}