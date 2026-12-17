package com.example.lelesmart.ui.fcr

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.example.lelesmart.databinding.FragmentFcrBinding
import com.example.lelesmart.model.FcrData
import com.example.lelesmart.model.FcrStatus
import com.example.lelesmart.model.Kolam
import com.example.lelesmart.model.KolamRepository
import com.example.lelesmart.utils.CalculatorHelper
import com.example.lelesmart.utils.CalculatorHelper.toDoubleOrNullId

class FcrFragment : Fragment() {

    private var _binding: FragmentFcrBinding? = null
    private val binding get() = _binding!!

    private var daftarKolam: List<Kolam> = emptyList()
    private var kolamTerpilih: Kolam? = null
    private var hasilFcr: Double? = null

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentFcrBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        KolamRepository.kolam.observe(viewLifecycleOwner) { semua ->
            val list = semua.filter { !it.kosong }
            daftarKolam = list
            binding.actKolam.setAdapter(
                ArrayAdapter(requireContext(), android.R.layout.simple_list_item_1, list.map { it.nama })
            )
        }
        binding.actKolam.setOnItemClickListener { _, _, pos, _ ->
            kolamTerpilih = daftarKolam.getOrNull(pos)
            // Berat bibit awal diambil otomatis dari data kolam (tetap bisa diedit)
            kolamTerpilih?.let { binding.etBibitAwal.setText(CalculatorHelper.formatAngka(it.beratBibitAwalKg)) }
            hitung()
        }

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, st: Int, c: Int, a: Int) {}
            override fun onTextChanged(s: CharSequence?, st: Int, b: Int, c: Int) {}
            override fun afterTextChanged(s: Editable?) = hitung()
        }
        binding.etPakan.addTextChangedListener(watcher)
        binding.etBibitAwal.addTextChangedListener(watcher)
        binding.etPanen.addTextChangedListener(watcher)

        binding.btnSimpanFcr.setOnClickListener { simpan() }
        isiLegenda()
    }

    private fun hitung() {
        val pakan = binding.etPakan.text.toString().toDoubleOrNullId()
        val bibit = binding.etBibitAwal.text.toString().toDoubleOrNullId()
        val panen = binding.etPanen.text.toString().toDoubleOrNullId()

        val fcr = if (pakan != null && bibit != null && panen != null)
            CalculatorHelper.hitungFcr(pakan, bibit, panen) else null
        hasilFcr = fcr

        if (fcr == null) {
            binding.tvFcrValue.text = "-"
            binding.tvFcrStatus.text = "Isi semua data (berat panen harus > berat bibit)"
            binding.tvFcrStatus.setBackgroundColor(ContextCompat.getColor(requireContext(), com.example.lelesmart.R.color.fcr_netral))
            return
        }
        val status = CalculatorHelper.statusFcr(fcr)
        binding.tvFcrValue.text = CalculatorHelper.formatAngka(fcr)
        binding.tvFcrStatus.text = status.label
        binding.tvFcrStatus.setBackgroundColor(ContextCompat.getColor(requireContext(), status.colorRes))
    }

    private fun simpan() {
        val kolam = kolamTerpilih
        val fcr = hasilFcr
        if (kolam == null) { binding.tilKolam.error = "Pilih kolam"; return }
        binding.tilKolam.error = null
        if (fcr == null) {
            Toast.makeText(requireContext(), "Lengkapi data FCR terlebih dahulu", Toast.LENGTH_SHORT).show()
            return
        }
        KolamRepository.simpanFcr(
            FcrData(
                kolamId = kolam.id,
                totalPakanKg = binding.etPakan.text.toString().toDoubleOrNullId() ?: 0.0,
                beratBibitAwalKg = binding.etBibitAwal.text.toString().toDoubleOrNullId() ?: 0.0,
                beratPanenKg = binding.etPanen.text.toString().toDoubleOrNullId() ?: 0.0,
                fcr = fcr
            )
        )
        Toast.makeText(requireContext(), "FCR ${kolam.nama} tersimpan", Toast.LENGTH_SHORT).show()
    }

    /** Legenda urutan status FCR: Baik -> Buruk. */
    private fun isiLegenda() {
        binding.layoutLegenda.removeAllViews()
        val pad = (12 * resources.displayMetrics.density).toInt()
        FcrStatus.values().forEach { st ->
            val tv = TextView(requireContext()).apply {
                text = "${st.label}  (${st.rentang})"
                setTextColor(ContextCompat.getColor(context, android.R.color.white))
                setBackgroundColor(ContextCompat.getColor(context, st.colorRes))
                setPadding(pad, pad / 2, pad, pad / 2)
            }
            val lp = ViewGroup.MarginLayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT)
            lp.bottomMargin = pad / 4
            binding.layoutLegenda.addView(tv, lp)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
