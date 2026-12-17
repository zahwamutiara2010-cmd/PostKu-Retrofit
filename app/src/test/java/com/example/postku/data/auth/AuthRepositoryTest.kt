package com.example.postku.data.auth

import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runCurrent
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * Unit test JVM untuk logika sesi. Tidak butuh HP atau emulator.
 * Waktu delay pada FakeAuthProvider dijalankan dalam virtual time oleh runTest.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthRepositoryTest {

    private fun newRepo() = DefaultAuthRepository(FakeAuthProvider())

    private suspend fun DefaultAuthRepository.login() = signIn("zahwa@example.com", "rahasia123")

    @Test
    fun coldLaunch_startsSignedOut() {
        assertTrue(newRepo().authState.value is AuthState.SignedOut)
    }

    @Test
    fun signIn_success_becomesSignedIn() = runTest {
        val repo = newRepo()
        repo.login()
        assertTrue(repo.authState.value is AuthState.SignedIn)
    }

    @Test
    fun signIn_shortPassword_staysOutWithError() = runTest {
        val repo = newRepo()
        repo.signIn("zahwa@example.com", "123")
        assertTrue(repo.authState.value is AuthState.Error)
    }

    @Test
    fun signIn_offline_showsErrorNotCrash() = runTest {
        val repo = newRepo()
        repo.setSimulateOffline(true)
        repo.login()
        assertTrue(repo.authState.value is AuthState.Error)
        // Setelah jaringan kembali, masuk berhasil (retry).
        repo.setSimulateOffline(false)
        repo.login()
        assertTrue(repo.authState.value is AuthState.SignedIn)
    }

    @Test
    fun signIn_cancelled_returnsSignedOut() = runTest {
        val repo = newRepo()
        val job = launch { repo.login() }
        advanceTimeBy(100)
        assertTrue(repo.authState.value is AuthState.Loading)
        job.cancel()
        runCurrent()
        assertTrue(repo.authState.value is AuthState.SignedOut)
    }

    @Test
    fun expiredAccessToken_recoversWithOneRefresh_andStaysSignedIn() = runTest {
        val repo = newRepo()
        repo.login()
        repo.simulateAccessTokenExpired()
        val result = repo.getProfile()
        assertTrue(result.isSuccess)
        assertTrue(repo.authState.value is AuthState.SignedIn)
    }

    @Test
    fun revokedSession_goesSignedOut_withoutLooping() = runTest {
        val repo = newRepo()
        repo.login()
        repo.simulateSessionRevoked()
        val result = repo.getProfile()
        assertTrue(result.isFailure)
        val state = repo.authState.value
        assertTrue(state is AuthState.SignedOut)
        assertEquals("Sesi berakhir. Silakan masuk lagi.", (state as AuthState.SignedOut).notice)
    }

    @Test
    fun signOut_clearsSession_andProfileIsRejected() = runTest {
        val repo = newRepo()
        repo.login()
        repo.signOut()
        assertTrue(repo.authState.value is AuthState.SignedOut)
        assertTrue(repo.getProfile().isFailure)
    }

    @Test
    fun session_toString_neverContainsTokens() {
        val s = Session(accessToken = "ACCESS-XYZ", refreshToken = "REFRESH-XYZ")
        val text = s.toString()
        assertFalse(text.contains("ACCESS-XYZ"))
        assertFalse(text.contains("REFRESH-XYZ"))
    }

    @Test
    fun guard_rejectsProfileWhenSignedOut() {
        // Aturan akses rute terlindungi (dipakai juga untuk simulasi deep link).
        val out = com.example.postku.ui.AuthGuard.check(AuthState.SignedOut(), com.example.postku.ui.Routes.PROFILE)
        assertTrue(out is com.example.postku.ui.GuardResult.Redirect)
        val inn = com.example.postku.ui.AuthGuard.check(
            AuthState.SignedIn(UserProfile("1", "A", "a@b.c")), com.example.postku.ui.Routes.PROFILE
        )
        assertTrue(inn is com.example.postku.ui.GuardResult.Allowed)
    }
}
