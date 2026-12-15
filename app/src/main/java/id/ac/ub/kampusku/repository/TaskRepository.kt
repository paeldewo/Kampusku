package id.ac.ub.kampusku.repository

import id.ac.ub.kampusku.local.TaskDao
import id.ac.ub.kampusku.model.SelesaiUpdate
import id.ac.ub.kampusku.model.TaskEntity
import id.ac.ub.kampusku.model.TaskInput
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
        val created = api.addTugas(buildInput(judul, mataKuliah, deskripsi, tenggat)).first()
        created.toEntity()?.let { dao.insert(it) }
    }

    // Ubah judul, mata kuliah, deskripsi, dan tenggat sebuah tugas
    suspend fun edit(
        task: TaskEntity,
        judul: String,
        mataKuliah: String,
        deskripsi: String,
        tenggat: String?
    ) {
        val updated = api.updateTugas(
            "eq.${task.id}",
            buildInput(judul, mataKuliah, deskripsi, tenggat)
        ).first()
        updated.toEntity()?.let { dao.insert(it) }
    }

    private fun buildInput(judul: String, mataKuliah: String, deskripsi: String, tenggat: String?) =
        TaskInput(
            judul = judul.trim(),
            mataKuliah = mataKuliah.trim().ifBlank { null },
            deskripsi = deskripsi.trim().ifBlank { null },
            tenggat = tenggat
        )

    // Tandai tugas selesai / belum selesai
    suspend fun setSelesai(task: TaskEntity, selesai: Boolean) {
        val updated = api.updateSelesai("eq.${task.id}", SelesaiUpdate(selesai)).first()
        updated.toEntity()?.let { dao.insert(it) }
    }

    // Kosongkan cache lokal (dipakai saat logout)
    suspend fun clearLocal() = dao.clear()
}
