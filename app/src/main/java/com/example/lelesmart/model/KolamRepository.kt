package com.example.lelesmart.model

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

private class Db(c: Context) : SQLiteOpenHelper(c, "leleku.db", null, 1) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("CREATE TABLE kolam(id INTEGER PRIMARY KEY AUTOINCREMENT, nama TEXT, bibit INTEGER, berat REAL, tanggal TEXT)")
        db.execSQL("CREATE TABLE fcr(kolam_id INTEGER PRIMARY KEY, pakan REAL, bibit REAL, panen REAL, fcr REAL)")
        db.execSQL("CREATE TABLE riwayat(id INTEGER PRIMARY KEY AUTOINCREMENT, kolam_id INTEGER, nama TEXT, bibit INTEGER, berat REAL, tebar TEXT, tgl_panen TEXT, berat_panen REAL, fcr REAL)")
    }
    override fun onUpgrade(db: SQLiteDatabase, lama: Int, baru: Int) {}
}

object KolamRepository {
    private lateinit var db: SQLiteDatabase
    private val _kolam = MutableLiveData<List<Kolam>>(emptyList())
    val kolam: LiveData<List<Kolam>> = _kolam

    fun init(context: Context) {
        db = Db(context.applicationContext).writableDatabase
        muat()
    }

    private fun <T> baca(sql: String, vararg arg: Any, baris: (Cursor) -> T): List<T> =
        db.rawQuery(sql, arg.map { it.toString() }.toTypedArray()).use { c ->
            buildList { while (c.moveToNext()) add(baris(c)) }
        }

    private fun muat() {
        _kolam.value = baca("SELECT k.id,k.nama,k.bibit,k.berat,k.tanggal,f.fcr FROM kolam k LEFT JOIN fcr f ON f.kolam_id=k.id ORDER BY k.id") {
            Kolam(it.getLong(0), it.getString(1), it.getInt(2), it.getDouble(3), it.getString(4),
                if (it.isNull(5)) null else it.getDouble(5))
        }
    }

    private fun nilai(nama: String, bibit: Int, berat: Double, tanggal: String) = ContentValues().apply {
        put("nama", nama); put("bibit", bibit); put("berat", berat); put("tanggal", tanggal)
    }

    fun tambahKolam(nama: String, jumlahBibit: Int, beratBibitAwalKg: Double, tanggalTebar: String) {
        db.insert("kolam", null, nilai(nama, jumlahBibit, beratBibitAwalKg, tanggalTebar))
        muat()
    }

    fun ubahKolam(id: Long, nama: String, jumlahBibit: Int, beratBibitAwalKg: Double, tanggalTebar: String) {
        db.update("kolam", nilai(nama, jumlahBibit, beratBibitAwalKg, tanggalTebar), "id=?", arrayOf("$id"))
        muat()
    }

    /** Simpan siklus ke riwayat, lalu kosongkan kolam (kolam TIDAK dihapus). */
    fun selesaiPanen(id: Long, beratPanenKg: Double, tanggalPanen: String) {
        val k = getKolam(id) ?: return
        if (k.kosong) return
        db.beginTransaction()
        try {
            db.insertOrThrow("riwayat", null, ContentValues().apply {
                put("kolam_id", id); put("nama", k.nama); put("bibit", k.jumlahBibit)
                put("berat", k.beratBibitAwalKg); put("tebar", k.tanggalTebar)
                put("tgl_panen", tanggalPanen); put("berat_panen", beratPanenKg); put("fcr", k.fcr)
            })
            db.update("kolam", nilai(k.nama, 0, 0.0, ""), "id=?", arrayOf("$id"))
            db.delete("fcr", "kolam_id=?", arrayOf("$id"))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        muat()
    }

    /** Hapus permanen: kolam, data FCR, dan seluruh riwayatnya. */
    fun hapusKolam(id: Long) {
        db.beginTransaction()
        try {
            db.delete("riwayat", "kolam_id=?", arrayOf("$id"))
            db.delete("fcr", "kolam_id=?", arrayOf("$id"))
            db.delete("kolam", "id=?", arrayOf("$id"))
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
        muat()
    }

    fun simpanFcr(data: FcrData) {
        db.replace("fcr", null, ContentValues().apply {
            put("kolam_id", data.kolamId); put("pakan", data.totalPakanKg)
            put("bibit", data.beratBibitAwalKg); put("panen", data.beratPanenKg); put("fcr", data.fcr)
        })
        muat()
    }

    fun getFcrData(kolamId: Long): FcrData? =
        baca("SELECT pakan,bibit,panen,fcr FROM fcr WHERE kolam_id=?", kolamId) {
            FcrData(kolamId, it.getDouble(0), it.getDouble(1), it.getDouble(2), it.getDouble(3))
        }.firstOrNull()

    fun getRiwayat(): List<Riwayat> =
        baca("SELECT nama,bibit,berat,tebar,tgl_panen,berat_panen,fcr FROM riwayat ORDER BY id DESC") {
            Riwayat(it.getString(0), it.getInt(1), it.getDouble(2), it.getString(3), it.getString(4),
                it.getDouble(5), if (it.isNull(6)) null else it.getDouble(6))
        }

    fun getKolam(id: Long): Kolam? = _kolam.value.orEmpty().firstOrNull { it.id == id }
}
