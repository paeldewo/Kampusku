package id.ac.ub.kampusku.repository

import id.ac.ub.kampusku.local.CatatanDao
import id.ac.ub.kampusku.model.CatatanEntity
import id.ac.ub.kampusku.model.NoteItem
import id.ac.ub.kampusku.network.ApiService
import retrofit2.HttpException
import java.util.UUID

class CatatanRepository(
    private val api: ApiService,
    private val dao: CatatanDao,
    private val userId: String,
    private val penulis: String
) {
    // ---------- LOKAL (Room): catatan milik user yang login ----------
    val myNotes = dao.getAll(userId)

    fun observe(id: String) = dao.observeById(id, userId)

    suspend fun get(id: String) = dao.getById(id)?.takeIf { it.userId == userId }

    suspend fun create(judul: String, isi: String) {
        dao.insert(CatatanEntity(UUID.randomUUID().toString(), judul, isi, userId, penulis))
    }

    /** Return false kalau catatan sedang dibagikan tapi gagal sinkron ke online. */
    suspend fun update(id: String, judul: String, isi: String): Boolean {
        val lama = get(id) ?: return true
        val baru = lama.copy(judul = judul, isi = isi, updatedAt = System.currentTimeMillis())
        dao.insert(baru)
        val rid = baru.remoteId
        if (baru.isPublic && rid != null) {
            return try { api.updateNote(rid, baru.toRemote()); true } catch (e: Exception) { false }
        }
        return true
    }

    suspend fun delete(id: String) {
        val c = get(id) ?: return
        c.remoteId?.let { hapusRemote(it) }   // gagal -> lempar error, catatan lokal tidak dihapus
        dao.deleteById(id)
    }

    suspend fun setPublic(id: String, share: Boolean) {
        val c = get(id) ?: return
        if (share) {
            val created = api.addNote(c.toRemote())
            dao.insert(c.copy(isPublic = true, remoteId = created.id))
        } else {
            c.remoteId?.let { hapusRemote(it) }
            dao.insert(c.copy(isPublic = false, remoteId = null))
        }
    }

    // ---------- ONLINE (MockAPI): catatan yang dibagikan ----------
    suspend fun fetchPublic() = api.getPublicNotes().reversed()
    suspend fun fetchPublicDetail(id: String) = api.getNote(id)

    private suspend fun hapusRemote(remoteId: String) {
        try { api.deleteNote(remoteId) }
        catch (e: HttpException) { if (e.code() != 404) throw e }   // 404 = sudah terhapus
    }

    private fun CatatanEntity.toRemote() =
        NoteItem(judul = judul, isi = isi, userId = userId, penulis = penulis, updatedAt = updatedAt)
}