package com.example.lelesmart.model

data class Kolam(
    val id: Long,
    val nama: String,
    val jumlahBibit: Int,
    val beratBibitAwalKg: Double,
    val tanggalTebar: String,
    val fcr: Double? = null // read-only di menu Kolam, diisi dari menu Kalkulasi FCR
) {
    val kosong: Boolean get() = jumlahBibit == 0 // sudah dipanen, siap diisi lagi
}
