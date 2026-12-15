package id.ac.ub.kampusku.local

import androidx.room.*
import id.ac.ub.kampusku.model.CatatanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CatatanDao {
    @Query("SELECT * FROM catatan_offline WHERE userId = :userId ORDER BY id DESC")
    fun getAll(userId: String): Flow<List<CatatanEntity>>

    @Query("SELECT COUNT(*) FROM catatan_offline WHERE id = :id")
    fun countById(id: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(c: CatatanEntity)

    @Query("DELETE FROM catatan_offline WHERE id = :id")
    suspend fun deleteById(id: String)
}