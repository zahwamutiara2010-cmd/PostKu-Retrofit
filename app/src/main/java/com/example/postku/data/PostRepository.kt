package com.example.postku.data

import com.example.postku.data.model.Post
import com.example.postku.data.model.toPost
import com.example.postku.data.remote.PostApiService
import java.io.IOException
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException

/**
 * Satu-satunya pintu ke jaringan. ViewModel hanya memanggil Repository.
 * Semua error jaringan diubah di sini menjadi pesan yang mudah dipahami.
 */
class PostRepository(private val api: PostApiService) {

    suspend fun getPosts(): Result<List<Post>> =
        safeCall { api.getPosts().map { it.toPost() } }

    suspend fun getPost(id: Int): Result<Post> =
        safeCall { api.getPost(id).toPost() }

    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            throw e
        } catch (e: HttpException) {
            // Server membalas, tapi dengan kode error (mis. 404 endpoint salah)
            Result.failure(Exception("Server menolak permintaan (kode ${e.code()}). Periksa endpoint."))
        } catch (e: IOException) {
            // Tidak ada internet / timeout / server tidak terjangkau
            Result.failure(Exception("Tidak dapat terhubung ke internet. Periksa koneksi kamu."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan: ${e.message ?: "tidak diketahui"}"))
        }
}
