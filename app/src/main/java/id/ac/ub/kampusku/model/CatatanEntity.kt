package id.ac.ub.kampusku.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "catatan_offline")
data class CatatanEntity(
    @PrimaryKey val id: String,
    val judul: String,
    val isi: String,
    val userId: String
)