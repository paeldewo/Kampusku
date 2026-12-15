package id.ac.ub.kampusku.repository

import java.util.UUID
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.RequestBody.Companion.toRequestBody
import id.ac.ub.kampusku.local.SpotDao
import id.ac.ub.kampusku.model.SpotEntity
import id.ac.ub.kampusku.model.SpotItem
import id.ac.ub.kampusku.network.SpotApiService
import kotlinx.coroutines.flow.Flow

class SpotRepository(
    private val api: SpotApiService,
    private val dao: SpotDao
) {

    // ---------- ONLINE (Supabase) ----------

    suspend fun fetchSpots(): List<SpotItem> = api.getSpots()

    suspend fun addSpot(
        namaSpot: String,
        ulasan: String,
        pengulas: String,
        cahayaLux: Int?,
        latitude: Double?,
        longitude: Double?,
        alamat: String?,
        token: String,
        foto: List<String>
    ): SpotItem {
        val request = SpotItem(
            namaSpot = namaSpot.trim(),
            ulasan = ulasan.trim(),
            pengulas = pengulas.trim().ifBlank { "Anonim" },
            cahayaLux = cahayaLux,
            latitude = latitude,
            longitude = longitude,
            foto = foto,
            alamat = alamat?.trim()?.ifBlank { null }
        )
        return api.addSpot("Bearer $token", request).first()
    }

    // Mengembalikan URL publik foto yang baru diunggah
    suspend fun uploadFoto(isi: ByteArray, tipe: String, token: String): String {
        val nama = "${UUID.randomUUID()}.${tipe.substringAfter('/')}"
        api.uploadFoto("Bearer $token", tipe, nama, isi.toRequestBody(tipe.toMediaType()))
        return "https://fojoybzivnrmccecsvfm.supabase.co/storage/v1/object/public/spot-foto/$nama"
    }

    // False kalau Supabase menolak (bukan pemilik spot)
    suspend fun deleteSpot(id: Long, token: String): Boolean {
        val terhapus = api.deleteSpot("Bearer $token", "eq.$id").isNotEmpty()
        if (terhapus) dao.deleteById(id)
        return terhapus
    }

    // ---------- LOKAL (Room) ----------

    val favoritSpots: Flow<List<SpotEntity>> = dao.getAllFavorit()

    suspend fun saveFavorit(spot: SpotEntity) = dao.insertSpot(spot)

    suspend fun removeFavorit(id: Long) = dao.deleteById(id)
}