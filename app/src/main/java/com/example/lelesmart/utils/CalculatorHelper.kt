package com.example.lelesmart.utils

import com.example.lelesmart.model.FcrStatus
import com.example.lelesmart.model.Report
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object CalculatorHelper {

    // Lama masa pemeliharaan ikan lele
    const val MASA_PELIHARA_HARI = 90

    data class PanenInfo(
        val hariKe: Int,
        val sisaHari: Int,
        val persen: Int
    )

    // =========================
    // PERHITUNGAN FCR
    // =========================

    fun hitungFcr(
        totalPakanKg: Double,
        beratBibitAwalKg: Double,
        beratPanenKg: Double
    ): Double? {
        val pertambahanBerat = beratPanenKg - beratBibitAwalKg

        if (totalPakanKg <= 0 ||
            pertambahanBerat <= 0 ||
            !totalPakanKg.isFinite() ||
            !pertambahanBerat.isFinite()
        ) {
            return null
        }

        return totalPakanKg / pertambahanBerat
    }

    fun statusFcr(fcr: Double): FcrStatus {
        return when {
            fcr <= 1.0 -> FcrStatus.SANGAT_BAIK
            fcr <= 1.2 -> FcrStatus.BAIK
            fcr <= 1.5 -> FcrStatus.CUKUP
            fcr <= 2.0 -> FcrStatus.KURANG
            else -> FcrStatus.BURUK
        }
    }

    // =========================
    // PERHITUNGAN LAPORAN
    // =========================

    fun hitungReport(
        kolamId: Long,
        totalPakanKg: Double,
        hargaPakanPerKg: Double,
        jumlahTebar: Int,
        hargaBibit: Double,
        beratPanenKg: Double,
        hargaJualPerKg: Double,
        biayaLain: Double
    ): Report {
        val biayaPakan = totalPakanKg * hargaPakanPerKg
        val biayaBibit = jumlahTebar * hargaBibit
        val pendapatan = beratPanenKg * hargaJualPerKg

        return Report(
            kolamId = kolamId,
            biayaPakan = biayaPakan,
            biayaBibit = biayaBibit,
            biayaLain = biayaLain,
            pendapatan = pendapatan
        )
    }

    // =========================
    // FORMAT ANGKA
    // =========================

    fun formatAngka(nilai: Double): String {
        return formatAngka(nilai, 2)
    }

    fun formatAngka(nilai: Double, digit: Int): String {
        return NumberFormat.getNumberInstance(
            Locale("in", "ID")
        ).apply {
            maximumFractionDigits = digit
            minimumFractionDigits = 0
        }.format(nilai)
    }

    fun formatRibuan(nilai: Long): String {
        return NumberFormat.getNumberInstance(
            Locale("in", "ID")
        ).format(nilai)
    }

    fun formatRupiah(nilai: Double): String {
        return NumberFormat.getCurrencyInstance(
            Locale("in", "ID")
        ).apply {
            maximumFractionDigits = 0
            minimumFractionDigits = 0
        }.format(nilai)
    }

    // =========================
    // INPUT ANGKA
    // =========================

    fun String.toDoubleOrNullId(): Double? {
        return trim()
            .replace(",", ".")
            .toDoubleOrNull()
            ?.takeIf { it.isFinite() && it >= 0 }
    }

    fun String.toDoubleOrZero(): Double {
        return toDoubleOrNullId() ?: 0.0
    }

    // =========================
    // INFORMASI PENGINGAT PANEN
    // =========================

    fun infoPanen(tanggalTebar: String): PanenInfo? {
        return try {
            val format = SimpleDateFormat(
                "dd/MM/yyyy",
                Locale("in", "ID")
            ).apply {
                isLenient = false
            }

            val tanggal = format.parse(tanggalTebar) ?: return null

            val kalenderTebar = Calendar.getInstance().apply {
                time = tanggal
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val kalenderSekarang = Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }

            val selisih = TimeUnit.MILLISECONDS.toDays(
                kalenderSekarang.timeInMillis -
                        kalenderTebar.timeInMillis
            ).toInt()

            val hariKe = selisih + 1
            val sisaHari = MASA_PELIHARA_HARI - hariKe

            val persen = (
                    hariKe.toFloat() / MASA_PELIHARA_HARI * 100
                    ).toInt().coerceIn(0, 100)

            PanenInfo(
                hariKe = hariKe,
                sisaHari = sisaHari,
                persen = persen
            )
        } catch (e: Exception) {
            null
        }
    }
}
