package id.ac.ub.kampusku.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import id.ac.ub.kampusku.model.TaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
abstract class TaskDao {

    // Semua tugas; yang tenggatnya paling dekat di atas, tanpa tenggat di bawah.
    // Pakai Flow, jadi daftar di layar ikut update otomatis saat tabel berubah.
    @Query(
        "SELECT * FROM tugas_offline " +
            "ORDER BY CASE WHEN tenggat IS NULL THEN 1 ELSE 0 END, tenggat ASC, id DESC"
    )
    abstract fun getAll(): Flow<List<TaskEntity>>

    // Simpan satu tugas. Kalau id sudah ada, baris lama ditimpa (tidak dobel).
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insert(task: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(tasks: List<TaskEntity>)

    @Query("DELETE FROM tugas_offline")
    abstract suspend fun clear()

    // Ganti seluruh isi cache dengan data terbaru dari server
    @Transaction
    open suspend fun replaceAll(tasks: List<TaskEntity>) {
        clear()
        insertAll(tasks)
    }
}
