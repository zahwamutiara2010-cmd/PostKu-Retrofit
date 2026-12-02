package com.example.postku.data.model

import com.example.postku.data.remote.PostDto

/** Model yang dipakai UI. UI tidak tahu apa-apa soal DTO/Retrofit. */
data class Post(
    val id: Int,
    val userId: Int,
    val title: String,
    val body: String
)

/** Mapper: DTO (dari JSON) -> model UI. */
fun PostDto.toPost() = Post(
    id = id,
    userId = userId,
    title = title.trim().replaceFirstChar { it.uppercase() },
    body = body.trim()
)
