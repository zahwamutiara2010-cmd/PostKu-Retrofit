package com.example.postku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    state: ProfileUiState,
    offline: Boolean,
    onRetry: () -> Unit,
    onSimulate401: () -> Unit,
    onSimulateRevoked: () -> Unit,
    onOfflineChange: (Boolean) -> Unit,
    onSignOut: () -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profil") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (state) {
                is ProfileUiState.Loading -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { LoadingView() }
                is ProfileUiState.Error -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    MessageView(state.message, "Coba lagi", onRetry)
                }
                is ProfileUiState.Success -> {
                    // Hanya data profil. Token tidak pernah ditampilkan.
                    Text(state.user.name, style = MaterialTheme.typography.headlineSmall)
                    Text("Email: ${state.user.email}")
                    Text("ID pengguna: ${state.user.id}")
                    Text("Status sesi: aktif", color = MaterialTheme.colorScheme.primary)
                    OutlinedButton(onClick = onRetry, modifier = Modifier.fillMaxWidth()) { Text("Muat ulang profil") }
                }
            }

            HorizontalDivider()
            Text("Uji sesi", style = MaterialTheme.typography.titleMedium)
            OutlinedButton(onClick = onSimulate401, modifier = Modifier.fillMaxWidth()) {
                Text("Simulasi 401 (token kadaluarsa)")
            }
            OutlinedButton(onClick = onSimulateRevoked, modifier = Modifier.fillMaxWidth()) {
                Text("Simulasi sesi berakhir total")
            }
            Text(
                "Setelah menekan salah satu tombol di atas, tekan Muat ulang profil.",
                style = MaterialTheme.typography.bodySmall
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Simulasi jaringan mati")
                Switch(checked = offline, onCheckedChange = onOfflineChange)
            }

            Button(
                onClick = onSignOut,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) { Text("Keluar") }
        }
    }
}
