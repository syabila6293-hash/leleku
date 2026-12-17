package com.example.lelesmart.model

data class Report(
    val kolamId: Long,
    val biayaPakan: Double,
    val biayaBibit: Double,
    val biayaLain: Double,
    val pendapatan: Double
) {
    val totalBiaya: Double get() = biayaPakan + biayaBibit + biayaLain
    val laba: Double get() = pendapatan - totalBiaya
}
