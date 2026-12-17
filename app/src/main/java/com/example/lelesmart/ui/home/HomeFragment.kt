package com.example.lelesmart.ui.home

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.content.Intent
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lelesmart.adapter.KolamAdapter
import com.example.lelesmart.databinding.FragmentHomeBinding
import com.example.lelesmart.model.Kolam
import com.example.lelesmart.model.KolamRepository
import com.example.lelesmart.ui.auth.LoginActivity
import com.example.lelesmart.ui.chat.ChatActivity
import com.example.lelesmart.utils.CalculatorHelper
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!
    private lateinit var adapter: KolamAdapter

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val nama = requireContext().getSharedPreferences(LoginActivity.PREFS, Context.MODE_PRIVATE)
            .getString(LoginActivity.KEY_NAMA, "") ?: ""
        binding.tvSalam.text = "Selamat datang, $nama!"

        adapter = KolamAdapter(simple = true, onClick = { tampilkanDetail(it) })
        binding.rvKolam.layoutManager = LinearLayoutManager(requireContext())
        binding.rvKolam.adapter = adapter

        KolamRepository.kolam.observe(viewLifecycleOwner) { list ->
            val totalBibit = CalculatorHelper.formatRibuan(list.sumOf { it.jumlahBibit }.toLong())
            binding.tvStatKolam.text = list.size.toString()
            binding.tvStatBibit.text = totalBibit
            binding.tvSumKolam.text = "${list.size} kolam"
            binding.tvSumBibit.text = "$totalBibit ekor"
            binding.tvKosong.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            adapter.submitList(list)
        }

        binding.btnKonsultasi.setOnClickListener {
            startActivity(Intent(requireContext(), ChatActivity::class.java))
        }
    }

    private fun tampilkanDetail(k: Kolam) {
        val fcr = KolamRepository.getFcrData(k.id)
        val pesan = buildString {
            appendLine("Jumlah bibit: ${k.jumlahBibit} ekor")
            appendLine("Berat bibit awal: ${CalculatorHelper.formatAngka(k.beratBibitAwalKg)} kg")
            appendLine("Tanggal tebar: ${k.tanggalTebar}")
            if (fcr != null) {
                appendLine("Total pakan: ${CalculatorHelper.formatAngka(fcr.totalPakanKg)} kg")
                appendLine("Berat panen: ${CalculatorHelper.formatAngka(fcr.beratPanenKg)} kg")
                append("FCR: ${CalculatorHelper.formatAngka(fcr.fcr)} (${CalculatorHelper.statusFcr(fcr.fcr).label})")
            } else {
                append("FCR: belum dihitung")
            }
        }
        MaterialAlertDialogBuilder(requireContext())
            .setTitle(k.nama)
            .setMessage(pesan)
            .setPositiveButton("Tutup", null)
            .show()
    }

    override fun onResume() {
        super.onResume()
        // Hitung ulang sisa hari panen setiap layar dibuka
        if (::adapter.isInitialized) adapter.notifyDataSetChanged()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
