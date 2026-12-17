package com.example.lelesmart.ui.chat

import android.os.Bundle
import android.view.inputmethod.EditorInfo
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.children
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lelesmart.adapter.ChatAdapter
import com.example.lelesmart.databinding.ActivityChatBinding
import com.example.lelesmart.model.ChatMessage
import com.example.lelesmart.model.KolamRepository
import com.example.lelesmart.utils.AiClient
import com.example.lelesmart.utils.CalculatorHelper
import com.google.android.material.chip.Chip
import kotlinx.coroutines.launch

class ChatActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChatBinding
    private val pesan = mutableListOf<ChatMessage>()
    private lateinit var adapter: ChatAdapter
    private var sibuk = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChatBinding.inflate(layoutInflater)
        setContentView(binding.root)

        adapter = ChatAdapter(pesan)
        binding.rvChat.layoutManager = LinearLayoutManager(this).apply { stackFromEnd = true }
        binding.rvChat.adapter = adapter

        tambah(ChatMessage("Halo! Saya asisten AI LeleSmart. Tanyakan soal pakan, kualitas air, penyakit, atau waktu panen lele kamu 🐟", false, abaikan = true))

        binding.btnKembali.setOnClickListener { finish() }
        binding.btnKirim.setOnClickListener { kirim(binding.etPesan.text.toString()) }
        binding.etPesan.setOnEditorActionListener { _, id, _ ->
            if (id == EditorInfo.IME_ACTION_SEND) { kirim(binding.etPesan.text.toString()); true } else false
        }
        binding.chipGroup.children.forEach { c -> (c as Chip).setOnClickListener { kirim(c.text.toString()) } }
    }

    private fun tambah(m: ChatMessage) {
        pesan.add(m)
        adapter.notifyItemInserted(pesan.lastIndex)
        binding.rvChat.scrollToPosition(pesan.lastIndex)
    }

    private fun ganti(index: Int, m: ChatMessage) {
        pesan[index] = m
        adapter.notifyItemChanged(index)
        binding.rvChat.scrollToPosition(pesan.lastIndex)
    }

    private fun kirim(teks: String) {
        val t = teks.trim()
        if (t.isEmpty() || sibuk) return
        binding.etPesan.text?.clear()
        binding.chipGroup.visibility = android.view.View.GONE

        tambah(ChatMessage(t, true))
        tambah(ChatMessage("Sedang berpikir…", false, loading = true, abaikan = true))
        val idxJawaban = pesan.lastIndex
        sibuk = true

        if (AiClient.apiKeyBelumDiatur()) {
            ganti(idxJawaban, ChatMessage("API key belum diatur. Isi AI_API_KEY di local.properties lalu build ulang.", false, abaikan = true))
            sibuk = false
            return
        }

        val riwayat = pesan.filter { !it.abaikan }
        lifecycleScope.launch {
            AiClient.kirim(susunKonteks(), riwayat)
                .onSuccess { ganti(idxJawaban, ChatMessage(it.ifBlank { "(Jawaban kosong)" }, false)) }
                .onFailure { ganti(idxJawaban, ChatMessage("Maaf, AI belum bisa menjawab. Periksa koneksi internet lalu coba lagi.", false, abaikan = true)) }
            sibuk = false
        }
    }

    /** Konteks agar jawaban AI relevan dengan kolam milik pengguna. */
    private fun susunKonteks(): String {
        val data = KolamRepository.kolam.value.orEmpty().ifEmpty { null }?.joinToString("; ") {
            "${it.nama}: ${it.jumlahBibit} ekor bibit, bibit awal ${it.beratBibitAwalKg} kg, tebar ${it.tanggalTebar}, " +
                "FCR ${it.fcr?.let { f -> CalculatorHelper.formatAngka(f) } ?: "belum dihitung"}"
        } ?: "belum ada kolam terdaftar"
        return "Kamu adalah asisten AI LeleSmart, penyuluh budidaya lele yang ramah. " +
            "Jawab dalam bahasa Indonesia, ringkas dan praktis (sekitar 150 kata), tanpa format markdown berat. " +
            "Jika perlu info lapangan yang belum ada, ajukan satu pertanyaan klarifikasi. " +
            "Data peternak saat ini: $data."
    }
}
