package com.example.postku.data.auth

import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.delay

class AuthException(message: String) : Exception(message)
class UnauthorizedException : Exception("401 Unauthorized")

/**
 * Simulasi server autentikasi (Opsi A). Tidak ada password atau akun yang ditulis di kode:
 * email berformat valid dan password minimal 6 karakter diterima, token dibuat acak (UUID)
 * dan hanya disimpan di memori.
 */
class FakeAuthProvider {

    @Volatile
    var offline: Boolean = false

    private var validAccess: String? = null
    private var validRefresh: String? = null
    private var email: String = ""

    private fun checkNetwork() {
        if (offline) throw IOException("Jaringan mati (simulasi)")
    }

    suspend fun signIn(email: String, password: String): Session {
        delay(800)
        checkNetwork()
        if (email.isBlank()) throw AuthException("Email tidak boleh kosong.")
        if (!email.contains("@")) throw AuthException("Format email tidak valid.")
        if (password.length < 6) throw AuthException("Password minimal 6 karakter.")
        this.email = email
        return issueSession()
    }

    /** Endpoint "terlindungi": hanya menerima access token yang sah, selain itu 401. */
    suspend fun getProfile(accessToken: String): UserProfile {
        delay(400)
        checkNetwork()
        if (validAccess == null || accessToken != validAccess) throw UnauthorizedException()
        return UserProfile(id = "u-001", name = email.substringBefore("@"), email = email)
    }

    suspend fun refresh(refreshToken: String): Session {
        delay(400)
        checkNetwork()
        if (validRefresh == null || refreshToken != validRefresh) throw UnauthorizedException()
        return issueSession()
    }

    fun invalidateAccessToken() { validAccess = null }

    fun invalidateAll() {
        validAccess = null
        validRefresh = null
    }

    private fun issueSession(): Session {
        val access = UUID.randomUUID().toString()
        val refresh = UUID.randomUUID().toString()
        validAccess = access
        validRefresh = refresh
        return Session(access, refresh)
    }
}
