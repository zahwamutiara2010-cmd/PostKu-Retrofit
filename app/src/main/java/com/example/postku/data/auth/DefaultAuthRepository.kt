package com.example.postku.data.auth

import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Implementasi AuthRepository. Token hanya hidup di memori (properti [session]):
 * tidak ditulis ke disk, Logcat, atau UI. Konsekuensinya aplikasi selalu mulai dari
 * layar masuk setelah ditutup. Untuk produksi, token disimpan di penyimpanan terenkripsi
 * (Android Keystore / EncryptedSharedPreferences).
 */
class DefaultAuthRepository(private val provider: FakeAuthProvider) : AuthRepository {

    private var session: Session? = null

    private val _authState = MutableStateFlow<AuthState>(AuthState.SignedOut())
    override val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _simulateOffline = MutableStateFlow(false)
    override val simulateOffline: StateFlow<Boolean> = _simulateOffline.asStateFlow()

    override suspend fun signIn(email: String, password: String) {
        _authState.value = AuthState.Loading
        try {
            val newSession = provider.signIn(email.trim(), password)
            val user = provider.getProfile(newSession.accessToken)
            session = newSession
            _authState.value = AuthState.SignedIn(user)
        } catch (e: CancellationException) {
            // Pengguna menekan Batal: kembali SignedOut, lalu teruskan pembatalannya.
            _authState.value = AuthState.SignedOut()
            throw e
        } catch (e: AuthException) {
            _authState.value = AuthState.Error(e.message ?: "Gagal masuk.")
        } catch (e: IOException) {
            _authState.value = AuthState.Error("Tidak dapat terhubung ke internet. Coba lagi.")
        } catch (e: Exception) {
            _authState.value = AuthState.Error("Terjadi kesalahan saat masuk.")
        }
    }

    override suspend fun signOut() {
        provider.invalidateAll()   // token lama tidak berlaku lagi di "server"
        session = null             // dan dibuang dari memori aplikasi
        _authState.value = AuthState.SignedOut()
    }

    override suspend fun getProfile(): Result<UserProfile> {
        val current = session ?: return Result.failure(Exception("Belum masuk."))
        return try {
            Result.success(provider.getProfile(current.accessToken))
        } catch (e: UnauthorizedException) {
            refreshOnceAndRetry(current)
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            Result.failure(Exception("Tidak dapat terhubung ke internet. Coba lagi."))
        } catch (e: Exception) {
            Result.failure(Exception("Terjadi kesalahan."))
        }
    }

    /**
     * Recovery 401: coba refresh SATU kali, lalu ulangi permintaan SATU kali.
     * Tidak ada loop. Kalau refresh ditolak, sesi dibuang dan pengguna kembali SignedOut.
     */
    private suspend fun refreshOnceAndRetry(old: Session): Result<UserProfile> {
        return try {
            val fresh = provider.refresh(old.refreshToken)
            session = fresh
            Result.success(provider.getProfile(fresh.accessToken))
        } catch (e: CancellationException) {
            throw e
        } catch (e: IOException) {
            // Hanya masalah jaringan: sesi dipertahankan agar bisa dicoba lagi.
            Result.failure(Exception("Tidak dapat terhubung ke internet. Coba lagi."))
        } catch (e: Exception) {
            // Refresh ditolak: sesi tidak bisa dipulihkan.
            session = null
            _authState.value = AuthState.SignedOut("Sesi berakhir. Silakan masuk lagi.")
            Result.failure(Exception("Sesi berakhir. Silakan masuk lagi."))
        }
    }

    override fun setSimulateOffline(value: Boolean) {
        provider.offline = value
        _simulateOffline.value = value
    }

    override fun simulateAccessTokenExpired() = provider.invalidateAccessToken()

    override fun simulateSessionRevoked() = provider.invalidateAll()
}
