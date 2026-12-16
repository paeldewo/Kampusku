package id.ac.ub.kampusku.model

data class NoteItem(
    val id: String? = null,
    val judul: String = "",
    val isi: String = "",
    val userId: String? = null,
    val penulis: String? = null,
    val updatedAt: Long? = null
) {
    val coverUrl get() = "https://picsum.photos/seed/${id ?: judul}/400/220"
}