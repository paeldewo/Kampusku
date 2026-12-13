package id.ac.ub.kampusku.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import id.ac.ub.kampusku.model.SpotEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SpotDao {

    // Ambil semua spot favorit. Pakai Flow, jadi setiap ada perubahan
    // di tabel, daftar di layar ikut update otomatis tanpa refresh manual.
    @Query("SELECT * FROM spot_favorit ORDER BY nama_spot ASC")
    fun getAllFavorit(): Flow<List<SpotEntity>>

    // Simpan favorit. Kalau id sudah ada, baris lama ditimpa (tidak dobel).
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSpot(spot: SpotEntity)

    // Hapus dari favorit berdasarkan id.
    @Query("DELETE FROM spot_favorit WHERE id = :id")
    suspend fun deleteById(id: Long)
}