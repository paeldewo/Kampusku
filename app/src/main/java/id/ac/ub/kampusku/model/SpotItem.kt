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

    // Titik hasil pilih di peta. Null untuk spot lama yang dibuat sebelum fitur ini ada.
    val latitude: Double? = null,

    val longitude: Double? = null,

    val alamat: String? = null,

    @SerializedName("created_at")
    val createdAt: String? = null,

    // Pemilik spot, diisi otomatis oleh Supabase
    @SerializedName("user_id")
    val userId: String? = null,

    // Daftar URL foto di Supabase Storage
    val foto: List<String>? = null
)

fun SpotItem.toEntity(): SpotEntity = SpotEntity(
    id = id ?: 0L,
    namaSpot = namaSpot,
    ulasan = ulasan,
    pengulas = pengulas,
    cahayaLux = cahayaLux,
    latitude = latitude,
    longitude = longitude,
    alamat = alamat
)