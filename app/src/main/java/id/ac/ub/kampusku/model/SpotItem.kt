package id.ac.ub.kampusku.model

import com.google.gson.annotations.SerializedName

data class SpotItem(
    val id: Long? = null,

    @SerializedName("nama_spot")
    val namaSpot: String,

    val ulasan: String,

    val pengulas: String = "Anonim",

    @SerializedName("cahaya_lux")
    val cahayaLux: Int? = null,

    @SerializedName("created_at")
    val createdAt: String? = null
)

fun SpotItem.toEntity(): SpotEntity = SpotEntity(
    id = id ?: 0L,
    namaSpot = namaSpot,
    ulasan = ulasan,
    pengulas = pengulas,
    cahayaLux = cahayaLux
)