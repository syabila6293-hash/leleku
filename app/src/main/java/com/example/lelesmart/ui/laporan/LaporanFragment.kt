package com.example.lelesmart.ui.laporan

import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import com.example.lelesmart.R
import com.example.lelesmart.databinding.FragmentLaporanBinding
import com.example.lelesmart.model.Kolam
import com.example.lelesmart.model.KolamRepository
import com.example.lelesmart.utils.CalculatorHelper
import com.example.lelesmart.utils.CalculatorHelper.toDoubleOrZero
import com.example.lelesmart.utils.ExportRow
import com.example.lelesmart.utils.ReportExporter
import java.io.OutputStream

class LaporanFragment : Fragment() {

    private var _binding: FragmentLaporanBinding? = null
    private val binding get() = _binding!!

    private var daftarKolam: List<Kolam> = emptyList()
    private var kolamTerpilih: Kolam? = null
    private var dataExport: List<ExportRow>? = null

    private val simpanPdf = registerForActivityResult(
        ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        uri?.let {
            tulis(it) { out ->
                ReportExporter.tulisPdf(out, dataExport.orEmpty())
            }
        }
    }

    private val simpanExcel = registerForActivityResult(
        ActivityResultContracts.CreateDocument(
            "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet"
        )
    ) { uri ->
        uri?.let {
            tulis(it) { out ->
                ReportExporter.tulisXlsx(out, dataExport.orEmpty())
            }
        }
    }

    private fun tulis(uri: android.net.Uri, isi: (OutputStream) -> Unit) {
        val berhasil = runCatching {
            val output = requireContext().contentResolver.openOutputStream(uri)
            if (output != null) {
                output.use(isi)
                true
            } else {
                false
            }
        }.getOrDefault(false)

        Toast.makeText(
            requireContext(),
            if (berhasil) "Laporan berhasil diekspor"
            else "Gagal mengekspor laporan",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun namaFile(ekstensi: String): String {
        val namaKolam = (kolamTerpilih?.nama ?: "kolam")
            .replace(Regex("\\s+"), "-")

        return "Laporan-$namaKolam.$ekstensi"
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLaporanBinding.inflate(
            inflater,
            container,
            false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        KolamRepository.kolam.observe(viewLifecycleOwner) { semua ->
            val list = semua.filter { !it.kosong }
            daftarKolam = list

            binding.actKolam.setAdapter(
                ArrayAdapter(
                    requireContext(),
                    android.R.layout.simple_list_item_1,
                    list.map { it.nama }
                )
            )
        }

        binding.actKolam.setOnItemClickListener { _, _, position, _ ->
            kolamTerpilih = daftarKolam.getOrNull(position)
            hitung()
        }

        val watcher = object : TextWatcher {
            override fun beforeTextChanged(
                s: CharSequence?, start: Int, count: Int, after: Int
            ) {}

            override fun onTextChanged(
                s: CharSequence?, start: Int, before: Int, count: Int
            ) {}

            override fun afterTextChanged(s: Editable?) {
                hitung()
            }
        }

        listOf(
            binding.etHargaPakan,
            binding.etHargaBibit,
            binding.etHargaJual,
            binding.etBiayaLain
        ).forEach {
            it.addTextChangedListener(watcher)
        }

        binding.btnExportPdf.setOnClickListener {
            if (dataExport == null) {
                belumSiap()
            } else {
                simpanPdf.launch(namaFile("pdf"))
            }
        }

        binding.btnExportExcel.setOnClickListener {
            if (dataExport == null) {
                belumSiap()
            } else {
                simpanExcel.launch(namaFile("xlsx"))
            }
        }
    }

    private fun hitung() {
        val kolam = kolamTerpilih

        if (kolam == null) {
            binding.tvInfo.text = "Pilih kolam terlebih dahulu."
            kosongkanHasil()
            return
        }

        val fcrData = KolamRepository.getFcrData(kolam.id)

        if (fcrData == null) {
            binding.tvInfo.text =
                "Data FCR belum tersedia. Silakan hitung dan simpan FCR terlebih dahulu."
            kosongkanHasil()
            return
        }

        if (fcrData.totalPakanKg <= 0 ||
            fcrData.beratPanenKg <= fcrData.beratBibitAwalKg
        ) {
            binding.tvInfo.text =
                "Data pakan atau berat panen belum valid. Periksa kembali data FCR."
            kosongkanHasil()
            return
        }

        val hargaPakan =
            binding.etHargaPakan.text.toString().toDoubleOrZero()

        val hargaBibit =
            binding.etHargaBibit.text.toString().toDoubleOrZero()

        val hargaJual =
            binding.etHargaJual.text.toString().toDoubleOrZero()

        val biayaLain =
            binding.etBiayaLain.text.toString().toDoubleOrZero()

        if (hargaPakan <= 0 ||
            hargaBibit <= 0 ||
            hargaJual <= 0
        ) {
            binding.tvInfo.text =
                "Masukkan harga pakan, harga bibit, dan harga jual dengan benar. Biaya lainnya boleh 0."
            kosongkanHasil()
            return
        }

        binding.tvInfo.text = ""

        val report = CalculatorHelper.hitungReport(
            kolamId = kolam.id,
            totalPakanKg = fcrData.totalPakanKg,
            hargaPakanPerKg = hargaPakan,
            jumlahTebar = kolam.jumlahBibit,
            hargaBibit = hargaBibit,
            beratPanenKg = fcrData.beratPanenKg,
            hargaJualPerKg = hargaJual,
            biayaLain = biayaLain
        )

        binding.tvBiayaPakan.text =
            CalculatorHelper.formatRupiah(report.biayaPakan)

        binding.tvBiayaBibit.text =
            CalculatorHelper.formatRupiah(report.biayaBibit)

        binding.tvBiayaLain.text =
            CalculatorHelper.formatRupiah(report.biayaLain)

        binding.tvPendapatan.text =
            CalculatorHelper.formatRupiah(report.pendapatan)

        binding.tvLaba.text =
            CalculatorHelper.formatRupiah(report.laba)

        val warna = if (report.laba >= 0) {
            R.color.fcr_sangat_baik
        } else {
            R.color.fcr_buruk
        }

        binding.tvLaba.setTextColor(
            requireContext().getColor(warna)
        )

        binding.tvInfo.text = if (report.laba >= 0) {
            "Status keuangan: UNTUNG"
        } else {
            "Status keuangan: RUGI. Biaya lebih besar daripada pendapatan."
        }

        dataExport = ReportExporter.buildRows(
            kolam,
            fcrData,
            hargaPakan,
            hargaBibit,
            hargaJual,
            report
        )
    }

    private fun belumSiap() {
        Toast.makeText(
            requireContext(),
            "Lengkapi data laporan dan pilih kolam yang sudah memiliki data FCR.",
            Toast.LENGTH_SHORT
        ).show()
    }

    private fun kosongkanHasil() {
        dataExport = null

        listOf(
            binding.tvBiayaPakan,
            binding.tvBiayaBibit,
            binding.tvBiayaLain,
            binding.tvPendapatan,
            binding.tvLaba
        ).forEach {
            it.text = "-"
        }

        binding.tvLaba.setTextColor(
            requireContext().getColor(R.color.text_primary)
        )
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
