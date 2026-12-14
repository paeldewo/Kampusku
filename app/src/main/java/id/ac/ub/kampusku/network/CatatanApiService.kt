package id.ac.ub.kampusku.network

import id.ac.ub.kampusku.model.NoteItem
import retrofit2.http.*

interface CatatanApiService {
    @GET("catatan")
    suspend fun getCatatan(
        @Query("select") select: String = "*",
        @Query("order") order: String = "id.desc",
        @Query("limit") limit: Int = 15
    ): List<NoteItem>

    @GET("catatan")
    suspend fun getDetail(@Query("id") id: String, @Query("select") select: String = "*"): List<NoteItem>

    @Headers("Prefer: return=representation")
    @POST("catatan")
    suspend fun add(@Body note: NoteItem): List<NoteItem>
}