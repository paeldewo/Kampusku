package id.ac.ub.kampusku.model

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "spot_favorit")
data class SpotEntity(
    @PrimaryKey
    val id: Long,

    @ColumnInfo(name = "nama_spot")
    val namaSpot: String,

    val ulasan: String,

    val pengulas: String,

    @ColumnInfo(name = "cahaya_lux")
    val cahayaLux: Int? = null,

    val latitude: Double? = null,

    val longitude: Double? = null,

    val alamat: String? = null
)