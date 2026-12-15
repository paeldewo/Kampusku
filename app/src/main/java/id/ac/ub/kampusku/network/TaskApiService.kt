package id.ac.ub.kampusku.network

import id.ac.ub.kampusku.model.SelesaiUpdate
import id.ac.ub.kampusku.model.TaskInput
import id.ac.ub.kampusku.model.TaskItem
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface TaskApiService {

    // GET {SUPABASE_URL}/rest/v1/tugas?select=*&order=created_at.desc
    // Hanya mengembalikan tugas milik akun yang login (diatur RLS di Supabase).
    @GET("tugas")
    suspend fun getTugas(
        @Query("select") select: String = "*",
        @Query("order") order: String = "created_at.desc"
    ): List<TaskItem>

    // POST {SUPABASE_URL}/rest/v1/tugas
    // "return=representation" bikin Supabase mengembalikan baris yang baru dibuat
    // (lengkap dengan id), bentuknya list berisi 1 item.
    @Headers("Prefer: return=representation")
    @POST("tugas")
    suspend fun addTugas(@Body tugas: TaskInput): List<TaskItem>

    // PATCH {SUPABASE_URL}/rest/v1/tugas?id=eq.5  (edit judul, mata kuliah, deskripsi, tenggat)
    @Headers("Prefer: return=representation")
    @PATCH("tugas")
    suspend fun updateTugas(
        @Query("id") id: String,
        @Body body: TaskInput
    ): List<TaskItem>

    // PATCH {SUPABASE_URL}/rest/v1/tugas?id=eq.5
    @Headers("Prefer: return=representation")
    @PATCH("tugas")
    suspend fun updateSelesai(
        @Query("id") id: String,
        @Body body: SelesaiUpdate
    ): List<TaskItem>
}
