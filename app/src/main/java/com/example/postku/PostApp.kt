package com.example.postku

import android.app.Application
import com.example.postku.data.PostRepository
import com.example.postku.data.auth.AuthRepository
import com.example.postku.data.auth.DefaultAuthRepository
import com.example.postku.data.auth.FakeAuthProvider
import com.example.postku.data.remote.RetrofitClient

class PostApp : Application() {
    val repository by lazy { PostRepository(RetrofitClient.api) }

    // Satu AuthRepository untuk seluruh aplikasi, sehingga sesi bertahan saat layar diputar.
    val authRepository: AuthRepository by lazy { DefaultAuthRepository(FakeAuthProvider()) }
}
