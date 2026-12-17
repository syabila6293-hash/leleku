package com.example.lelesmart.model

data class ChatMessage(
    val teks: String,
    val dariUser: Boolean,
    val loading: Boolean = false,
    val abaikan: Boolean = false // pesan error / sapaan: tidak dikirim ke AI sebagai riwayat
)
