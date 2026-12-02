package com.example.postku

import android.app.Application
import com.example.postku.data.PostRepository
import com.example.postku.data.remote.RetrofitClient

class PostApp : Application() {
    val repository by lazy { PostRepository(RetrofitClient.api) }
}
