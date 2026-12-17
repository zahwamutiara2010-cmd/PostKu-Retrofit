package com.example.postku.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.postku.data.auth.AuthState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    state: AuthState,
    offline: Boolean,
    onSignIn: (String, String) -> Unit,
    onCancel: () -> Unit,
    onOfflineChange: (Boolean) -> Unit,
    onTryProtected: () -> String
) {
    // Email boleh bertahan saat rotasi. Password sengaja TIDAK disimpan ke saved state.
    var email by rememberSaveable { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var guardMessage by rememberSaveable { mutableStateOf<String?>(null) }
    val loading = state is AuthState.Loading

    Scaffold(topBar = { TopAppBar(title = { Text("PostKu - Masuk") }) }) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Masuk untuk membuka halaman Profil.", style = MaterialTheme.typography.bodyLarge)

            OutlinedTextField(
                value = email,
                onValueChange = { email = it },
                label = { Text("Email") },
                singleLine = true,
                enabled = !loading,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = password,
                onValueChange = { password = it },
                label = { Text("Password") },
                singleLine = true,
                enabled = !loading,
                visualTransformation = PasswordVisualTransformation(),
                modifier = Modifier.fillMaxWidth()
            )

            // Pesan dari status: error masuk, atau alasan sesi berakhir.
            when (state) {
                is AuthState.Error -> Text(state.message, color = MaterialTheme.colorScheme.error)
                is AuthState.SignedOut -> state.notice?.let {
                    Text(it, color = MaterialTheme.colorScheme.error)
                }
                else -> Unit
            }

            if (loading) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                    Text("Sedang masuk...")
                }
                OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) { Text("Batal") }
            } else {
                Button(onClick = { onSignIn(email, password) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Masuk")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Simulasi jaringan mati")
                Switch(checked = offline, onCheckedChange = onOfflineChange)
            }

            OutlinedButton(
                onClick = { guardMessage = onTryProtected() },
                modifier = Modifier.fillMaxWidth()
            ) { Text("Simulasi buka deep link ke Profil") }
            guardMessage?.let { Text(it, color = MaterialTheme.colorScheme.error) }

            Text(
                "Demo: isi email berformat valid dan password minimal 6 karakter. " +
                    "Password kurang dari 6 karakter akan ditolak (untuk uji error).",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
