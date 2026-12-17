package com.example.lelesmart.ui.kolam

import android.content.DialogInterface
import android.text.InputType
import android.widget.EditText
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.lelesmart.adapter.KolamAdapter
import com.example.lelesmart.databinding.DialogKolamFormBinding
import com.example.lelesmart.databinding.FragmentKolamBinding
import com.example.lelesmart.model.Kolam
import com.example.lelesmart.model.KolamRepository
import com.example.lelesmart.utils.CalculatorHelper
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

class KolamFragment : Fragment() {

    private var _binding: FragmentKolamBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(i: LayoutInflater, c: ViewGroup?, s: Bundle?): View {
        _binding = FragmentKolamBinding.inflate(i, c, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val adapter = KolamAdapter(
            simple = false,
            onEdit = { tampilkanForm(it) },
            onHapus = { konfirmasiHapus(it) },
            onPanen = { if (it.kosong) tampilkanForm(it) else tampilkanPanen(it) }
        )
        binding.rvKolam.layoutManager = LinearLayoutManager(requireContext())
        binding.rvKolam.adapter = adapter

        KolamRepository.kolam.observe(viewLifecycleOwner) { list ->
            binding.tvKosong.visibility = if (list.isEmpty()) View.VISIBLE else View.GONE
            adapter.submitList(list)
        }
        binding.btnTambah.setOnClickListener { tampilkanForm(null) }
    }

    /** kolam == null -> mode Tambah, selain itu mode Edit. */
    private fun tampilkanForm(kolam: Kolam?) {
        val form = DialogKolamFormBinding.inflate(layoutInflater)
        form.tilFcr.isEnabled = false // read-only
        form.etFcr.setText(kolam?.fcr?.let { CalculatorHelper.formatAngka(it) } ?: "-")
        kolam?.let { form.etNama.setText(it.nama) }
        kolam?.takeIf { !it.kosong }?.let {
            form.etBibit.setText(it.jumlahBibit.toString())
            form.etBeratBibit.setText(it.beratBibitAwalKg.toString())
            form.etTanggal.setText(it.tanggalTebar)
        }

        form.etTanggal.setOnClickListener {
            val picker = MaterialDatePicker.Builder.datePicker().setTitleText("Tanggal tebar").build()
            picker.addOnPositiveButtonClickListener { millis ->
                val fmt = SimpleDateFormat("dd/MM/yyyy", Locale("in", "ID"))
                fmt.timeZone = TimeZone.getTimeZone("UTC")
                form.etTanggal.setText(fmt.format(Date(millis)))
            }
            picker.show(parentFragmentManager, "tanggal_tebar")
        }

        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle(if (kolam == null) "Tambah Kolam" else if (kolam.kosong) "Isi Bibit Baru" else "Edit Kolam")
            .setView(form.root)
            .setPositiveButton("Simpan", null) // di-override agar dialog tidak tertutup saat input salah
            .setNegativeButton("Batal", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val nama = form.etNama.text.toString().trim()
                val bibit = form.etBibit.text.toString().trim().toIntOrNull()
                val berat = form.etBeratBibit.text.toString().trim().replace(',', '.').toDoubleOrNull()
                val tanggal = form.etTanggal.text.toString().trim()

                form.tilNama.error = if (nama.isEmpty()) "Nama kolam wajib diisi" else null
                form.tilBibit.error = if (bibit == null || bibit <= 0) "Masukkan jumlah bibit yang valid" else null
                form.tilBeratBibit.error = if (berat == null || berat <= 0) "Masukkan berat bibit awal yang valid" else null
                form.tilTanggal.error = if (tanggal.isEmpty()) "Pilih tanggal tebar" else null
                if (nama.isEmpty() || bibit == null || bibit <= 0 || berat == null || berat <= 0 || tanggal.isEmpty()) return@setOnClickListener

                if (kolam == null) KolamRepository.tambahKolam(nama, bibit, berat, tanggal)
                else KolamRepository.ubahKolam(kolam.id, nama, bibit, berat, tanggal)
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun tampilkanPanen(k: Kolam) {
        val input = EditText(requireContext()).apply {
            hint = "Berat hasil panen (kg)"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
            KolamRepository.getFcrData(k.id)?.let { setText(it.beratPanenKg.toString()) }
        }
        val dialog = MaterialAlertDialogBuilder(requireContext())
            .setTitle("Selesai panen ${k.nama}?")
            .setView(input)
            .setPositiveButton("Simpan", null)
            .setNegativeButton("Batal", null)
            .create()
        dialog.setOnShowListener {
            dialog.getButton(DialogInterface.BUTTON_POSITIVE).setOnClickListener {
                val berat = input.text.toString().replace(',', '.').toDoubleOrNull()
                if (berat == null || berat <= 0) {
                    input.error = "Masukkan berat panen yang valid"
                    return@setOnClickListener
                }
                val hariIni = SimpleDateFormat("dd/MM/yyyy", Locale("in", "ID")).format(Date())
                KolamRepository.selesaiPanen(k.id, berat, hariIni)
                dialog.dismiss()
            }
        }
        dialog.show()
    }

    private fun konfirmasiHapus(k: Kolam) {
        MaterialAlertDialogBuilder(requireContext())
            .setTitle("Apakah Anda yakin menghapus data kolam?")
            .setMessage("Kolam \"${k.nama}\" beserta data FCR dan riwayat panennya akan dihapus permanen.")
            .setPositiveButton("Oke") { _, _ -> KolamRepository.hapusKolam(k.id) }
            .setNegativeButton("Batal", null)
            .show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
