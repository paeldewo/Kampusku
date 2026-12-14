package id.ac.ub.kampusku.repository

import id.ac.ub.kampusku.local.CatatanDao
import id.ac.ub.kampusku.model.*
import id.ac.ub.kampusku.network.*
import kotlinx.coroutines.flow.map

class CatatanRepository(
    private val api: CatatanApiService,
    private val dao: CatatanDao
) {
    val saved = dao.getAll()

    suspend fun fetchCatatan() = api.getCatatan()
    suspend fun fetchDetail(id: Long) = api.getDetail("eq.$id").first()
    suspend fun add(judul: String, isi: String) = api.add(NoteItem(judul = judul, isi = isi)).first()

    fun isSaved(id: Long) = dao.countById(id).map { it > 0 }
    suspend fun save(c: NoteItem) = dao.insert(CatatanEntity(c.id!!, c.judul, c.isi))
    suspend fun unsave(id: Long) = dao.deleteById(id)
}