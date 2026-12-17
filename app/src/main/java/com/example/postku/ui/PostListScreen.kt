package com.example.postku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.postku.data.model.Post

/**
 * Composable ini "bodoh": hanya menerima state dan mengirim event lewat lambda.
 * Tidak ada Retrofit, Repository, atau logika filter di sini.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PostListScreen(
    state: PostListUiState,
    query: String,
    onQueryChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onPostClick: (Int) -> Unit,
    onProfileClick: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("PostKu - Artikel") },
                actions = {
                    TextButton(onClick = onRefresh, enabled = !state.isRefreshing) { Text("Refresh") }
                    TextButton(onClick = onProfileClick) { Text("Profil") }
                }
            )
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {

            // Kotak pencarian: hasil berubah otomatis saat mengetik (tanpa tombol Submit).
            OutlinedTextField(
                value = query,
                onValueChange = onQueryChange,
                label = { Text("Cari judul artikel") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp)
            )

            // Indikator refresh (saat data lama masih tampil).
            if (state.isRefreshing && state.content !is PostContent.Loading) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
            }

            // Error refresh, tetapi data lama tetap tampil (mis. saat offline).
            state.refreshError?.let { msg ->
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp)
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(msg, style = MaterialTheme.typography.bodyMedium)
                        TextButton(onClick = onRefresh) { Text("Coba lagi") }
                    }
                }
            }

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                when (val content = state.content) {
                    is PostContent.Loading -> LoadingView()
                    is PostContent.Error -> MessageView(content.message, "Coba lagi", onRefresh)
                    is PostContent.Empty -> MessageView(
                        if (content.query.isEmpty()) "Belum ada artikel untuk ditampilkan."
                        else "Tidak ada artikel yang cocok dengan \"${content.query}\".",
                        "Muat ulang",
                        onRefresh
                    )
                    is PostContent.Success -> LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(content.posts, key = { it.id }) { post ->
                            PostItem(post) { onPostClick(post.id) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PostItem(post: Post, onClick: () -> Unit) {
    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                post.title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                post.body,
                style = MaterialTheme.typography.bodySmall,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 4.dp)
            )
            Text(
                "Penulis #${post.userId}",
                style = MaterialTheme.typography.labelMedium,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
    }
}

@Composable
fun LoadingView() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        CircularProgressIndicator()
        Text("Memuat data...", modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
fun MessageView(message: String, buttonLabel: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(message, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyLarge)
        Button(onClick = onRetry) { Text(buttonLabel) }
    }
}
