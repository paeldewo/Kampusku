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
    entities = [SpotEntity::class, CatatanEntity::class, TaskEntity::class],
    version = 8
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun catatanDao(): CatatanDao
    abstract fun spotDao(): SpotDao
    abstract fun taskDao(): TaskDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE spot_favorit ADD COLUMN latitude REAL")
                db.execSQL("ALTER TABLE spot_favorit ADD COLUMN longitude REAL")
                db.execSQL("ALTER TABLE spot_favorit ADD COLUMN alamat TEXT")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE catatan_offline ADD COLUMN penulis TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE catatan_offline ADD COLUMN isPublic INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE catatan_offline ADD COLUMN remoteId TEXT")
                db.execSQL("ALTER TABLE catatan_offline ADD COLUMN updatedAt INTEGER NOT NULL DEFAULT 0")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "kampusku_db"
                )
                    .addMigrations(MIGRATION_4_5, MIGRATION_7_8)
                    .fallbackToDestructiveMigration(dropAllTables = true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}