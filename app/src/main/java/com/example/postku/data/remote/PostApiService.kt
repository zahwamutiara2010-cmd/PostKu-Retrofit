package com.example.postku.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

/** Daftar endpoint REST API. Retrofit membuat implementasinya otomatis. */
interface PostApiService {

    // GET https://jsonplaceholder.typicode.com/posts
    // (untuk uji "endpoint salah": ubah sementara jadi "postsx", lalu kembalikan)
    @GET("posts")
    suspend fun getPosts(): List<PostDto>

    // GET https://jsonplaceholder.typicode.com/posts/{id}
    @GET("posts/{id}")
    suspend fun getPost(@Path("id") id: Int): PostDto
}
