package com.example.postku.data

import com.example.postku.data.model.Post
import com.example.postku.data.model.toPost
import com.example.postku.data.remote.PostApiService
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import retrofit2.HttpException

/**
 * Satu-satunya pintu data. ViewModel hanya mengenal class ini, bukan Retrofit.
 *
 * Kontrak:
 *  - [posts]        : Flow = STREAM data yang bisa diamati (observe) terus-menerus.
 *  - [refresh]      : suspend = operasi SEKALI JALAN (one-shot) untuk mengambil data baru.
 *  - [getPost]      : suspend = ambil satu artikel berdasarkan ID.
 *
 * Cache disimpan di memori (sumber data lokal). Saat refresh gagal (mis. offline),
 * cache lama TIDAK dihapus, jadi layar tetap menampilkan data terakhir.
 */
class PostRepository(private val api: PostApiService) {

    private val cache = MutableStateFlow<List<Post>>(emptyList())

    /** Stream read-only. Setiap refresh berhasil, semua pengamat otomatis menerima data baru. */
    val posts: Flow<List<Post>> = cache.asStateFlow()

    /** One-shot: ambil dari jaringan lalu isi cache. Hasilnya Result agar error mudah dimodelkan. */
    suspend fun refresh(): Result<Unit> = safeCall {
        val fresh = api.getPosts().map { it.toPost() }
        cache.value = fresh
        Unit
    }

    suspend fun getPost(id: Int): Result<Post> = safeCall { api.getPost(id).toPost() }

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            // JANGAN ditelan: pembatalan coroutine harus diteruskan ke atas.
            throw e
        } catch (e: HttpException) {
            Result.failure(Exception("Server menolak permintaan (kode ${e.code()}). Periksa endpoint."))
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke internet. Periksa koneksi kamu."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.message ?: "tidak diketahui"}"))
        }
}
