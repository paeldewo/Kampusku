package id.ac.ub.kampusku.network

import id.ac.ub.kampusku.model.NoteItem
import id.ac.ub.kampusku.model.SpotItem
import id.ac.ub.kampusku.model.TaskItem
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface ApiService {
    // Otomatis pakai BASE_URL dari Project 1
    // --- USE CASE 1: TUGAS ---
    @GET("tasks")
    suspend fun getTasks(): List<TaskItem>

    @POST("tasks")
    suspend fun addTask(@Body task: TaskItem): TaskItem

    @PUT("tasks/{id}")
    suspend fun updateTask(@Path("id") id: String, @Body task: TaskItem): TaskItem

    @GET("notes")
    suspend fun getNotes(@Query("userId") userId: String): List<NoteItem>

    @GET("notes/{id}")
    suspend fun getNote(@Path("id") id: String): NoteItem

    @POST("notes")
    suspend fun addNote(@Body note: NoteItem): NoteItem

    // --- USE CASE 3: SPOT BELAJAR ---
    // Pakai URL lengkap dari Project 2
    @GET("https://6b16d1264dc1db2e1e17dc79.mockapi.io/:endpoint")
    suspend fun getSpots(): List<SpotItem>

    @POST("https://6b16d1264dc1db2e1e17dc79.mockapi.io/:endpoint")
    suspend fun addSpot(@Body spot: SpotItem): SpotItem
}