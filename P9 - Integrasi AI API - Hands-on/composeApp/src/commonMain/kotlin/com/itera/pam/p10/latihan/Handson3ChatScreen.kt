package com.itera.pam.p10.latihan

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.itera.pam.p10.MockAiRepository
import kotlinx.coroutines.launch

// Hands-on 3: AI-Powered Chat UI
// Tugas: buat UI chat sederhana: TextField input, tombol "Kirim", daftar
// bubble pesan (isUser: Boolean, text: String) yang bisa di-scroll, dan
// indikator loading saat menunggu jawaban dari AiRepository.ask()
// (pakai MockAiRepository() secara default).
//
// CATATAN: layar ini sengaja hanya menampilkan placeholder di bawah sampai
// semua TODO dilengkapi — itu bagian dari latihan.

data class ChatMessage(val isUser: Boolean, val text: String)

@Composable
fun Handson3Screen() {
    // TODO 1: Buat state `messages`: remember { mutableStateOf(listOf<ChatMessage>()) }
    var messages by remember { mutableStateOf(listOf<ChatMessage>()) }
    // TODO 2: Buat state `input` (String, awalnya "") dan `isLoading` (Boolean, awalnya false)
    var input by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val repository = remember { MockAiRepository() }

    // TODO 3: Buat Column berisi:
    //   - LazyColumn yang menampilkan semua `messages` (beda alignment untuk isUser=true/false)
    //   - CircularProgressIndicator jika isLoading == true
    //   - Row berisi OutlinedTextField(input) + Button("Kirim")
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Hands-on 3: AI-Powered Chat UI")

        LazyColumn(modifier = Modifier.weight(1f).fillMaxWidth()) {
            items(messages) { msg ->
                val align = if (msg.isUser) Alignment.End else Alignment.Start
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                    horizontalAlignment = align
                ) {
                    Text(if (msg.isUser) "Kamu" else "AI")
                    Text(msg.text)
                }
            }
        }

        if (isLoading) {
            CircularProgressIndicator()
        }

        Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            OutlinedTextField(
                value = input,
                onValueChange = { input = it },
                label = { Text("Pesan") },
                modifier = Modifier.weight(1f)
            )
            Button(onClick = {
                val prompt = input.trim()
                if (prompt.isEmpty() || isLoading) return@Button
                // TODO 4: Saat "Kirim" diklik:
                //   - tambahkan ChatMessage(isUser = true, text = input) ke `messages`
                //   - kosongkan `input`, set isLoading = true
                //   - di dalam rememberCoroutineScope().launch { ... }, panggil
                //     MockAiRepository().ask(pertanyaan), lalu tambahkan hasilnya sebagai
                //     ChatMessage(isUser = false, text = hasil) ke `messages`
                //   - set isLoading = false setelah selesai
                messages = messages + ChatMessage(isUser = true, text = prompt)
                input = ""
                isLoading = true
                scope.launch {
                    val hasil = repository.ask(prompt).getOrElse { "Error: ${it.message}" }
                    messages = messages + ChatMessage(isUser = false, text = hasil)
                    isLoading = false
                }
            }) {
                Text("Kirim")
            }
        }
    }
}
