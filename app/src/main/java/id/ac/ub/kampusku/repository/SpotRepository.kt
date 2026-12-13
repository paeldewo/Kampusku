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

    // Ambil daftar spot terbaru dari server
    suspend fun fetchSpots(): List<SpotItem> = api.getSpots()

    // Kirim spot baru. Supabase membalas array berisi 1 item,
    // kita ambil item pertama (sudah lengkap dengan id dari server).
    suspend fun addSpot(namaSpot: String, ulasan: String, pengulas: String): SpotItem {
        val request = SpotItem(
            namaSpot = namaSpot.trim(),
            ulasan = ulasan.trim(),
            pengulas = pengulas.trim().ifBlank { "Anonim" }
        )
        return api.addSpot(request).first()
    }

    // ---------- LOKAL (Room) ----------

    // Daftar favorit, otomatis update kalau tabel berubah
    val favoritSpots: Flow<List<SpotEntity>> = dao.getAllFavorit()

    suspend fun saveFavorit(spot: SpotEntity) = dao.insertSpot(spot)

    suspend fun removeFavorit(id: Long) = dao.deleteById(id)
}