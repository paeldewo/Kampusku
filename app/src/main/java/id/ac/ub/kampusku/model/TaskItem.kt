package id.ac.ub.kampusku.model

import com.google.gson.annotations.SerializedName

/**
 * Satu baris dari tabel "tugas" di Supabase (Use Case: Daftar Tugas).
 * Nama di @SerializedName harus sama persis dengan nama kolom di tabel.
 * Kolom user_id tidak dikirim: Supabase mengisinya otomatis dari akun yang login.
 */
data class TaskItem(
    // null saat POST: id dibuat otomatis oleh Supabase.
    // Gson tidak mengirim field yang null, jadi aman.
    val id: Long? = null,

    val judul: String = "",

    @SerializedName("mata_kuliah")
    val mataKuliah: String? = null,

    val deskripsi: String? = null,

    // Format tanggal "yyyy-MM-dd" (tipe date di Supabase)
    val tenggat: String? = null,

    val selesai: Boolean = false,

    @SerializedName("created_at")
    val createdAt: String? = null
)

// Body untuk PATCH: hanya mengubah kolom "selesai"
data class SelesaiUpdate(val selesai: Boolean)

// Ubah data online jadi data lokal (disimpan di Room sebagai cache)
fun TaskItem.toEntity(): TaskEntity? = id?.let {
    TaskEntity(
        id = it,
        judul = judul,
        mataKuliah = mataKuliah,
        deskripsi = deskripsi,
        tenggat = tenggat,
        selesai = selesai
    )
}
