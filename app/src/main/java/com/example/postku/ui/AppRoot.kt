package com.example.postku.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.postku.PostApp
import com.example.postku.data.auth.AuthState

/** Hasil pemeriksaan akses ke rute terlindungi. */
sealed interface GuardResult {
    data object Allowed : GuardResult
    data class Redirect(val message: String) : GuardResult
}

/** Satu-satunya tempat aturan akses rute terlindungi ditulis. */
object AuthGuard {
    private val protectedRoutes = setOf(Routes.PROFILE)

    fun check(state: AuthState, route: String): GuardResult =
        if (route in protectedRoutes && state !is AuthState.SignedIn)
            GuardResult.Redirect("Halaman ini hanya untuk pengguna yang sudah masuk.")
        else GuardResult.Allowed
}

/**
 * Auth gate di akar aplikasi.
 * SignedIn -> MainGraph. Selain itu -> AuthGraph.
 * Saat status berubah jadi SignedOut (logout atau sesi berakhir), MainGraph dibuang
 * beserta back stack-nya, sehingga tombol Back tidak bisa kembali ke Profil.
 */
@Composable
fun AppRoot() {
    val app = LocalContext.current.applicationContext as PostApp
    val authVm: AuthViewModel = viewModel(
        factory = viewModelFactory { initializer { AuthViewModel(app.authRepository) } }
    )
    val authState by authVm.authState.collectAsStateWithLifecycle()

    when (authState) {
        is AuthState.SignedIn -> MainGraph(onSignOut = authVm::signOut)
        else -> AuthGraph(authVm = authVm)
    }
}

private const val AUTH_ROUTE = "auth"

@Composable
fun AuthGraph(authVm: AuthViewModel) {
    val nav = rememberNavController()
    val offline by authVm.simulateOffline.collectAsStateWithLifecycle()

    NavHost(navController = nav, startDestination = AUTH_ROUTE) {
        composable(AUTH_ROUTE) {
            // State dibaca di dalam rute agar layar selalu menerima status terbaru.
            val state by authVm.authState.collectAsStateWithLifecycle()
            AuthScreen(
                state = state,
                offline = offline,
                onSignIn = authVm::signIn,
                onCancel = authVm::cancelSignIn,
                onOfflineChange = authVm::setSimulateOffline,
                // Simulasi deep link: pemeriksaan dilakukan AuthGuard, bukan UI.
                onTryProtected = {
                    when (val r = AuthGuard.check(state, Routes.PROFILE)) {
                        is GuardResult.Redirect -> r.message
                        GuardResult.Allowed -> ""
                    }
                }
            )
        }
    }
}
