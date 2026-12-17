package com.example.lelesmart.model

data class Riwayat(
    val nama: String, val jumlahBibit: Int, val beratBibitAwalKg: Double,
    val tanggalTebar: String, val tanggalPanen: String, val beratPanenKg: Double, val fcr: Double?
)
