package id.ac.ub.kampusku.repository

import id.ac.ub.kampusku.local.CatatanDao
import id.ac.ub.kampusku.model.*
import id.ac.ub.kampusku.network.*
import kotlinx.coroutines.flow.map


class CatatanRepository(
    private val api: ApiService,
    private val dao: CatatanDao,
    private val userId: String
) {
    val saved = dao.getAll(userId)

    suspend fun fetchCatatan() = api.getNotes(userId).reversed()
    suspend fun fetchDetail(id: String) = api.getNote(id)
    suspend fun add(judul: String, isi: String) =
        api.addNote(NoteItem(judul = judul, isi = isi, userId = userId))

    fun isSaved(id: String) = dao.countById(id).map { it > 0 }
    suspend fun save(c: NoteItem) = dao.insert(CatatanEntity(c.id!!, c.judul, c.isi, userId))
    suspend fun unsave(id: String) = dao.deleteById(id)
}