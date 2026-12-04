package com.itera.pam.p6.latihan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Hands-on 2: Repository Pattern & Loading State
// Bungkus fetchUsers() (dari Handson1KtorClient.kt) di balik sebuah Repository,
// lalu buat state holder sederhana yang merepresentasikan status pengambilan
// data: Loading / Success / Error.
//
// Catatan desain: state holder ini sengaja berupa class biasa (bukan
// androidx.lifecycle.ViewModel) supaya hands-on ini tetap fokus ke konsep
// networking/repository — pola ViewModel yang lebih lengkap akan dipelajari
// di Pertemuan 4 (State Management MVVM).

class UserRepository {
    suspend fun getUsers(): List<RemoteUser> = fetchUsers()
}

sealed interface UiState {
    data object Loading : UiState
    data class Success(val users: List<RemoteUser>) : UiState
    data class Error(val message: String) : UiState
}

fun pesanUntuk(e: Exception): String = when (e) {
    is io.ktor.client.plugins.HttpRequestTimeoutException -> "Permintaan timeout. Coba lagi."
    is io.ktor.util.network.UnresolvedAddressException -> "Tidak ada koneksi internet. Periksa jaringanmu."
    else -> e.message ?: "Terjadi kesalahan"
}

class UserListStateHolder(
    private val repository: UserRepository = UserRepository()
) {
    private val _state = MutableStateFlow<UiState>(UiState.Loading)
    val state: StateFlow<UiState> = _state.asStateFlow()

    suspend fun load() {
        // TODO 1: set _state.value ke UiState.Loading sebelum mulai fetch
        _state.value = UiState.Loading
        // TODO 2: panggil repository.getUsers() di dalam try-catch
        try {
            val users = repository.getUsers()
            // TODO 3: jika berhasil, set _state.value ke UiState.Success(users)
            _state.value = UiState.Success(users)
        } catch (e: CancellationException) {
            // Tambahan dari modul (Modul 2): jangan menelan pembatalan coroutine.
            throw e
        } catch (e: Exception) {
            // TODO 4: jika gagal (catch Exception e), set _state.value ke
            //         UiState.Error(e.message ?: "Terjadi kesalahan")
            _state.value = UiState.Error(pesanUntuk(e))
        }
    }
}

@Composable
fun Handson2Screen() {
    val holder = remember { UserListStateHolder() }
    val state by holder.state.collectAsState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) { holder.load() }

    Column(modifier = Modifier.padding(16.dp)) {
        Text("Hands-on 2: Repository Pattern & Loading State")
        Text("Lengkapi TODO di UserListStateHolder.load(), lalu lihat Solusi 2 untuk contoh penggunaannya di Compose.")
        when (val s = state) {
            UiState.Loading -> Text("Memuat...")
            is UiState.Success -> {
                Text("Berhasil: ${s.users.size} user")
                s.users.take(3).forEach { Text("${it.name} - ${it.email}") }
            }
            is UiState.Error -> {
                Text(s.message)
                Button(onClick = { scope.launch { holder.load() } }) { Text("Coba Lagi") }
            }
        }
    }
}
