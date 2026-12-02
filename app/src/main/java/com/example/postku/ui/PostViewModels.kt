package com.example.postku.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postku.data.PostRepository
import com.example.postku.data.model.Post
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// ================= UI STATE DAFTAR =================
sealed interface PostListUiState {
    data object Loading : PostListUiState
    data class Success(val posts: List<Post>) : PostListUiState
    data object Empty : PostListUiState
    data class Error(val message: String) : PostListUiState
}

class PostListViewModel(private val repo: PostRepository) : ViewModel() {

    private val _uiState = MutableStateFlow<PostListUiState>(PostListUiState.Loading)
    val uiState: StateFlow<PostListUiState> = _uiState.asStateFlow()

    init { load() }

    /** Dipakai saat pertama dibuka DAN oleh tombol Retry. */
    fun load() {
        _uiState.value = PostListUiState.Loading
        viewModelScope.launch {
            repo.getPosts().fold(
                onSuccess = { posts ->
                    _uiState.value =
                        if (posts.isEmpty()) PostListUiState.Empty
                        else PostListUiState.Success(posts)
                },
                onFailure = { _uiState.value = PostListUiState.Error(it.message ?: "Terjadi kesalahan") }
            )
        }
    }
}

// ================= UI STATE DETAIL =================
sealed interface PostDetailUiState {
    data object Loading : PostDetailUiState
    data class Success(val post: Post) : PostDetailUiState
    data class Error(val message: String) : PostDetailUiState
}

class PostDetailViewModel(
    private val repo: PostRepository,
    private val id: Int
) : ViewModel() {

    private val _uiState = MutableStateFlow<PostDetailUiState>(PostDetailUiState.Loading)
    val uiState: StateFlow<PostDetailUiState> = _uiState.asStateFlow()

    init { load() }

    fun load() {
        _uiState.value = PostDetailUiState.Loading
        viewModelScope.launch {
            repo.getPost(id).fold(
                onSuccess = { _uiState.value = PostDetailUiState.Success(it) },
                onFailure = { _uiState.value = PostDetailUiState.Error(it.message ?: "Terjadi kesalahan") }
            )
        }
    }
}
