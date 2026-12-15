package id.ac.ub.kampusku.repository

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
        alamat: String?
    ): SpotItem {
        val request = SpotItem(
            namaSpot = namaSpot.trim(),
            ulasan = ulasan.trim(),
            pengulas = pengulas.trim().ifBlank { "Anonim" },
            cahayaLux = cahayaLux,
            latitude = latitude,
            longitude = longitude,
            alamat = alamat?.trim()?.ifBlank { null }
        )
        return api.addSpot(request).first()
    }

    // ---------- LOKAL (Room) ----------

    val favoritSpots: Flow<List<SpotEntity>> = dao.getAllFavorit()

    suspend fun saveFavorit(spot: SpotEntity) = dao.insertSpot(spot)

    suspend fun removeFavorit(id: Long) = dao.deleteById(id)
}