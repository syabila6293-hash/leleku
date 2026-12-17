package com.example.lelesmart.ui.profile

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.lelesmart.databinding.FragmentRiwayatBinding
import com.example.lelesmart.databinding.ItemRiwayatBinding
import com.example.lelesmart.model.KolamRepository
import com.example.lelesmart.utils.CalculatorHelper

class RiwayatFragment : Fragment() {

    private var _binding: FragmentRiwayatBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentRiwayatBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnKembali.setOnClickListener { parentFragmentManager.popBackStack() }

        val daftar = KolamRepository.getRiwayat()
        binding.tvKosong.visibility = if (daftar.isEmpty()) View.VISIBLE else View.GONE

        daftar.forEach { r ->
            val item = ItemRiwayatBinding.inflate(layoutInflater, binding.listRiwayat, true)
            item.tvNamaKolam.text = r.nama
            item.tvTanggal.text = "Tebar: ${r.tanggalTebar}\nPanen: ${r.tanggalPanen}"
            item.tvBibit.text =
                "Bibit: ${r.jumlahBibit} ekor (${CalculatorHelper.formatAngka(r.beratBibitAwalKg)} kg)"
            item.tvHasil.text = "Hasil panen: ${CalculatorHelper.formatAngka(r.beratPanenKg)} kg"
            item.tvFcr.text = "FCR: ${r.fcr?.let { CalculatorHelper.formatAngka(it) } ?: "-"}"
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
