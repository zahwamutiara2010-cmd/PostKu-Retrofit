package com.example.postku.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postku.data.auth.AuthRepository
import com.example.postku.data.auth.AuthState
import com.example.postku.data.auth.UserProfile
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** ViewModel level aplikasi. Hanya mengekspos StateFlow read-only; UI mengirim event lewat fungsi. */
class AuthViewModel(private val repo: AuthRepository) : ViewModel() {

    val authState: StateFlow<AuthState> = repo.authState
    val simulateOffline: StateFlow<Boolean> = repo.simulateOffline

    private var signInJob: Job? = null

    fun signIn(email: String, password: String) {
        if (signInJob?.isActive == true) return
        signInJob = viewModelScope.launch { repo.signIn(email, password) }
    }

    /** Batal saat proses masuk: coroutine dibatalkan, repository mengembalikan SignedOut. */
    fun cancelSignIn() { signInJob?.cancel() }

    fun signOut() { viewModelScope.launch { repo.signOut() } }

    fun setSimulateOffline(value: Boolean) = repo.setSimulateOffline(value)
}

// ================= PROFIL (area terlindungi) =================
sealed interface ProfileUiState {
    data object Loading : ProfileUiState
    data class Success(val user: UserProfile) : ProfileUiState
    data class Error(val message: String) : ProfileUiState
}

class ProfileViewModel(private val repo: AuthRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<ProfileUiState>(ProfileUiState.Loading)
    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    val simulateOffline: StateFlow<Boolean> = repo.simulateOffline

    init { load() }

    fun load() {
        _uiState.value = ProfileUiState.Loading
        viewModelScope.launch {
            repo.getProfile().fold(
                onSuccess = { _uiState.value = ProfileUiState.Success(it) },
                onFailure = { _uiState.value = ProfileUiState.Error(it.message ?: "Terjadi kesalahan") }
            )
        }
    }

    fun simulate401() = repo.simulateAccessTokenExpired()
    fun simulateRevoked() = repo.simulateSessionRevoked()
    fun setSimulateOffline(value: Boolean) = repo.setSimulateOffline(value)
}
