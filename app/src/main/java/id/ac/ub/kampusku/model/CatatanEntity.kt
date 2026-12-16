package id.ac.ub.kampusku.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catatan_offline")
data class CatatanEntity(
    @PrimaryKey val id: String,          // UUID lokal
    val judul: String,
    val isi: String,
    val userId: String,
    val penulis: String = "",
    val isPublic: Boolean = false,       // false = pribadi/offline, true = dibagikan
    val remoteId: String? = null,        // id di MockAPI kalau sedang dibagikan
    val updatedAt: Long = System.currentTimeMillis()
)