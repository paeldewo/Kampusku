package id.ac.ub.kampusku.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Satu baris di tabel lokal "spot_favorit" (SQLite lewat Room).
 * Isinya salinan spot dari Supabase yang di-favoritkan pengguna,
 * jadi tetap bisa dibuka walau internet mati.
 */
@Entity(tableName = "spot_favorit")
data class SpotEntity(
    // Pakai id yang sama dengan id di Supabase (bukan autoGenerate),
    // supaya spot yang sama tidak tersimpan dua kali.
    @PrimaryKey
    val id: Long,

    @ColumnInfo(name = "nama_spot")
    val namaSpot: String,

    val ulasan: String,

    val pengulas: String
)