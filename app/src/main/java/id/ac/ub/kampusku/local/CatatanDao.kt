package id.ac.ub.kampusku.local

import androidx.room.*
import id.ac.ub.kampusku.model.CatatanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CatatanDao {
    @Query("SELECT * FROM catatan_offline WHERE userId = :userId ORDER BY updatedAt DESC")
    fun getAll(userId: String): Flow<List<CatatanEntity>>

    @Query("SELECT * FROM catatan_offline WHERE id = :id AND userId = :userId LIMIT 1")
    fun observeById(id: String, userId: String): Flow<CatatanEntity?>

    @Query("SELECT * FROM catatan_offline WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): CatatanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(c: CatatanEntity)

    @Query("DELETE FROM catatan_offline WHERE id = :id")
    suspend fun deleteById(id: String)
}