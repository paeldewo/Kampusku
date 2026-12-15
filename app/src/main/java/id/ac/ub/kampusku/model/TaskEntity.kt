package id.ac.ub.kampusku.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Satu baris di tabel lokal "tugas_offline" (SQLite lewat Room).
 * Isinya salinan daftar tugas dari Supabase, jadi tetap bisa dibuka
 * walau internet mati.
 */
@Entity(tableName = "tugas_offline")
data class TaskEntity(
    // Pakai id yang sama dengan id di Supabase (bukan autoGenerate)
    @PrimaryKey
    val id: Long,

    val judul: String,

    @ColumnInfo(name = "mata_kuliah")
    val mataKuliah: String?,

    val deskripsi: String?,

    val tenggat: String?,

    val selesai: Boolean
)
