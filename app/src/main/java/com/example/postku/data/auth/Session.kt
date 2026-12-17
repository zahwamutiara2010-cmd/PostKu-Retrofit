package com.example.postku.data.auth

/**
 * Pasangan token sesi. TIDAK BOLEH ditampilkan di UI, Logcat, atau disimpan di Git.
 * toString() sengaja disamarkan supaya token tidak bocor kalau objek ini tidak sengaja dicetak.
 */
class Session(val accessToken: String, val refreshToken: String) {
    override fun toString(): String = "Session(tokens=<redacted>)"
}

/** Data profil yang BOLEH tampil di UI. Tidak berisi token apa pun. */
data class UserProfile(val id: String, val name: String, val email: String)
