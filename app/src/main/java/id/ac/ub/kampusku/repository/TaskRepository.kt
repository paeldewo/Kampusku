package id.ac.ub.kampusku.repository

import id.ac.ub.kampusku.local.TaskDao
import id.ac.ub.kampusku.model.SelesaiUpdate
import id.ac.ub.kampusku.model.TaskEntity
import id.ac.ub.kampusku.model.TaskItem
import id.ac.ub.kampusku.model.toEntity
import id.ac.ub.kampusku.network.TaskApiService
import kotlinx.coroutines.flow.Flow

class TaskRepository(
    private val api: TaskApiService,
    private val dao: TaskDao
) {

    // ---------- LOKAL (Room) ----------

    // Daftar tugas dari Room, otomatis update kalau tabel berubah
    val tugas: Flow<List<TaskEntity>> = dao.getAll()

    // ---------- ONLINE (Supabase) ----------

    // Ambil daftar terbaru dari server lalu simpan ke Room
    suspend fun refresh() {
        val list = api.getTugas().mapNotNull { it.toEntity() }
        dao.replaceAll(list)
    }

    // Kirim tugas baru. Supabase membalas array berisi 1 item (lengkap dengan id).
    suspend fun add(judul: String, mataKuliah: String, deskripsi: String, tenggat: String?) {
        val request = TaskItem(
            judul = judul.trim(),
            mataKuliah = mataKuliah.trim().ifBlank { null },
            deskripsi = deskripsi.trim().ifBlank { null },
            tenggat = tenggat
        )
        val created = api.addTugas(request).first()
        created.toEntity()?.let { dao.insert(it) }
    }

    // Tandai tugas selesai / belum selesai
    suspend fun setSelesai(task: TaskEntity, selesai: Boolean) {
        val updated = api.updateSelesai("eq.${task.id}", SelesaiUpdate(selesai)).first()
        updated.toEntity()?.let { dao.insert(it) }
    }

    // Kosongkan cache lokal (dipakai saat logout)
    suspend fun clearLocal() = dao.clear()
}
