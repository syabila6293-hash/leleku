package com.example.lelesmart.model

import androidx.annotation.ColorRes
import com.example.lelesmart.R

data class FcrData(
    val kolamId: Long,
    val totalPakanKg: Double,
    val beratBibitAwalKg: Double,
    val beratPanenKg: Double,
    val fcr: Double
)

/** Urutan status FCR dari paling baik sampai paling buruk. */
enum class FcrStatus(val label: String, val rentang: String, @ColorRes val colorRes: Int) {
    SANGAT_BAIK("Sangat Baik", "≤ 1,0", R.color.fcr_sangat_baik),
    BAIK("Baik", "1,0 – 1,2", R.color.fcr_baik),
    CUKUP("Cukup", "1,2 – 1,5", R.color.fcr_cukup),
    KURANG("Kurang", "1,5 – 2,0", R.color.fcr_kurang),
    BURUK("Buruk", "> 2,0", R.color.fcr_buruk)
}
