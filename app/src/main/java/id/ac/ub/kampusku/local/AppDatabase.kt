package id.ac.ub.kampusku.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import id.ac.ub.kampusku.model.CatatanEntity
import id.ac.ub.kampusku.model.SpotEntity
import id.ac.ub.kampusku.model.TaskEntity

@Database(
    // Daftar semua tabel. Sementara baru tabel milik Anggota 3.
    // Anggota 1 & 2 nanti menambah entity mereka di sini.

    entities = [SpotEntity::class, TaskEntity::class, CatatanEntity::class],
    version = 5,
)
abstract class AppDatabase : RoomDatabase() {

    // Pintu ke perintah-perintah tabel spot_favorit
    abstract fun catatanDao(): CatatanDao
    abstract fun spotDao(): SpotDao
    abstract fun taskDao(): TaskDao

    companion object {
        // @Volatile: perubahan langsung terlihat oleh semua thread
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Singleton: database hanya dibuat satu kali untuk seluruh aplikasi
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kampusku_db"
                )
                    // Selama masa pengembangan: kalau struktur tabel berubah,
                    // database lama dihapus dan dibuat ulang (tidak crash).
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}