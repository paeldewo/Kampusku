package id.ac.ub.kampusku.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import id.ac.ub.kampusku.model.CatatanEntity
import id.ac.ub.kampusku.model.SpotEntity
import id.ac.ub.kampusku.model.TaskEntity

@Database(
    // Daftar semua tabel. Sementara baru tabel milik Anggota 3.
    // Anggota 1 & 2 nanti menambah entity mereka di sini.

    entities = [SpotEntity::class, CatatanEntity::class, TaskEntity::class],
    version = 7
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

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE spot_favorit ADD COLUMN latitude REAL")
                db.execSQL("ALTER TABLE spot_favorit ADD COLUMN longitude REAL")
                db.execSQL("ALTER TABLE spot_favorit ADD COLUMN alamat TEXT")
            }
        }

        // Singleton: database hanya dibuat satu kali untuk seluruh aplikasi
        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kampusku_db"
                )
                    // 4 -> 5: kolom titik lokasi spot. Pakai migrasi sungguhan supaya
                    // catatan tersimpan dan cache tugas tidak ikut terhapus.
                    .addMigrations(MIGRATION_4_5)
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