package com.example.postku.data.auth

/** Status autentikasi yang dilihat seluruh aplikasi. */
sealed interface AuthState {
    /** Sedang proses masuk. */
    data object Loading : AuthState

    /** Belum / tidak lagi punya sesi. [notice] berisi alasan (mis. sesi berakhir), boleh kosong. */
    data class SignedOut(val notice: String? = null) : AuthState

    /** Sesi aktif. Hanya berisi profil, bukan token. */
    data class SignedIn(val user: UserProfile) : AuthState

    /** Gagal masuk. Pengguna tetap dianggap belum masuk. */
    data class Error(val message: String) : AuthState
}
