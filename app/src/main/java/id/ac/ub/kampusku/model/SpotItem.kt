package id.ac.ub.kampusku.model

import com.google.gson.annotations.SerializedName

/**
 * Satu baris dari tabel "spots" di Supabase.
 * Nama di @SerializedName harus sama persis dengan nama kolom di tabel.
 */
data class SpotItem(
    // null saat POST: id dibuat otomatis oleh Supabase.
    // Gson tidak mengirim field yang null, jadi aman.
    val id: Long? = null,

    @SerializedName("nama_spot")
    val namaSpot: String,

    val ulasan: String,

    val pengulas: String = "Anonim",

    @SerializedName("created_at")
    val createdAt: String? = null
)

// Ubah data online jadi data lokal (untuk disimpan sebagai favorit di Room)
fun SpotItem.toEntity(): SpotEntity = SpotEntity(
    id = id ?: 0L,
    namaSpot = namaSpot,
    ulasan = ulasan,
    pengulas = pengulas
)