package com.example.postku.data.auth

import kotlinx.coroutines.flow.StateFlow

/**
 * Batas (boundary) antara aplikasi dan urusan sesi/autentikasi.
 * UI dan ViewModel hanya mengenal interface ini, bukan token atau provider-nya.
 */
interface AuthRepository {
    /** Status autentikasi (read-only). */
    val authState: StateFlow<AuthState>

    /** Saklar simulasi "jaringan mati" untuk pengujian. */
    val simulateOffline: StateFlow<Boolean>

    /** Masuk. Hasilnya tercermin di [authState]. Pembatalan coroutine mengembalikan ke SignedOut. */
    suspend fun signIn(email: String, password: String)

    /** Keluar: sesi dihapus dan token lama tidak dapat dipakai lagi. */
    suspend fun signOut()

    /** Panggilan terlindungi. Menangani 401 dengan SATU kali refresh, tanpa loop. */
    suspend fun getProfile(): Result<UserProfile>

    fun setSimulateOffline(value: Boolean)

    /** Simulasi 401: access token kadaluarsa, tetapi refresh token masih sah (bisa pulih). */
    fun simulateAccessTokenExpired()

    /** Simulasi sesi berakhir total: access dan refresh token sama-sama tidak sah. */
    fun simulateSessionRevoked()
}
