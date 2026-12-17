package com.example.postku.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.postku.data.PostRepository
import com.example.postku.data.model.Post
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ================= UI STATE DAFTAR =================

/** Isi utama layar: Loading / Success / Empty / Error. */
sealed interface PostContent {
    data object Loading : PostContent
    data class Success(val posts: List<Post>) : PostContent
    data class Empty(val query: String) : PostContent
    data class Error(val message: String) : PostContent
}

data class PostListUiState(
    val content: PostContent = PostContent.Loading,
    /** true saat sedang mengambil data (pertama kali maupun refresh). */
    val isRefreshing: Boolean = true,
    /** Pesan error refresh saat data lama masih ada (mis. offline). Data tidak dihapus. */
    val refreshError: String? = null
)

/** Status pengambilan data dari jaringan. Internal ViewModel. */
private data class LoadState(
    val isRefreshing: Boolean = true,
    val error: String? = null
)

class PostListViewModel(private val repo: PostRepository) : ViewModel() {

    // Teks search. Tetap hidup saat rotasi karena ViewModel tidak ikut dihancurkan.
    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val loadState = MutableStateFlow(LoadState())

    /**
     * Pipeline reaktif pencarian:
     *   debounce  -> tunggu pengguna berhenti mengetik 400 ms
     *   onStart   -> kirim "" lebih dulu supaya layar tidak menunggu 400 ms saat pertama dibuka
     *   map       -> rapikan spasi
     *   distinctUntilChanged -> abaikan kalau hasilnya sama dengan sebelumnya
     */
    @OptIn(FlowPreview::class)
    private val debouncedQuery = _query
        .debounce(400)
        .onStart { emit("") }
        .map { it.trim() }
        .distinctUntilChanged()

    /**
     * combine menggabungkan 3 sumber: data dari Repository, query, dan status load.
     * Setiap salah satu berubah, UiState dihitung ulang tanpa tombol Submit.
     * Hanya StateFlow read-only (tanpa Mutable) yang diekspos ke UI.
     */
    val uiState: StateFlow<PostListUiState> =
        combine(repo.posts, debouncedQuery, loadState) { posts, q, load ->
            val filtered =
                if (q.isEmpty()) posts else posts.filter { it.title.contains(q, ignoreCase = true) }

            val content = when {
                posts.isEmpty() && load.isRefreshing -> PostContent.Loading
                posts.isEmpty() && load.error != null -> PostContent.Error(load.error)
                filtered.isEmpty() -> PostContent.Empty(q)
                else -> PostContent.Success(filtered)
            }
            PostListUiState(
                content = content,
                isRefreshing = load.isRefreshing,
                refreshError = if (posts.isNotEmpty()) load.error else null
            )
        }
            .flowOn(Dispatchers.Default) // filter dikerjakan di luar main thread
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PostListUiState())

    // Menyimpan job refresh yang sedang berjalan, supaya tidak ada dua refresh bersamaan.
    private var refreshJob: Job? = null

    init { refresh() }

    /** EVENT dari UI: pengguna mengetik. */
    fun onQueryChange(newQuery: String) { _query.value = newQuery }

    /** EVENT dari UI: refresh / retry. Berjalan di viewModelScope, otomatis batal saat ViewModel di-clear. */
    fun refresh() {
        if (refreshJob?.isActive == true) return
        refreshJob = viewModelScope.launch {
            loadState.update { it.copy(isRefreshing = true, error = null) }
            val result = repo.refresh()
            loadState.value = LoadState(
                isRefreshing = false,
                error = result.exceptionOrNull()?.message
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
