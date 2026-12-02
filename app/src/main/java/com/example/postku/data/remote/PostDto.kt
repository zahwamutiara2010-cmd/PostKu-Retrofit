package com.example.postku.data.remote

/**
 * DTO = bentuk data persis seperti JSON dari server.
 * Contoh respons https://jsonplaceholder.typicode.com/posts/1 :
 * { "userId": 1, "id": 1, "title": "...", "body": "..." }
 */
data class PostDto(
    val userId: Int = 0,
    val id: Int = 0,
    val title: String = "",
    val body: String = ""
)
