package id.ac.ub.kampusku.model

data class NoteItem(
    val id: Long? = null,
    val judul: String = "",
    val isi: String = ""
) {
    val coverUrl get() = "https://picsum.photos/seed/${id ?: judul}/400/220"
}