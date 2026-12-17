package com.example.lelesmart.utils

import android.graphics.Paint
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.lelesmart.model.FcrData
import com.example.lelesmart.model.Kolam
import com.example.lelesmart.model.Report
import java.io.OutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.zip.ZipEntry
import java.util.zip.ZipOutputStream

data class ExportRow(
    val label: String,
    val nilai: Any,
    val rupiah: Boolean = false,
    val tebal: Boolean = false
)

/**
 * Ekspor laporan ke PDF (android.graphics.pdf.PdfDocument) dan Excel .xlsx
 * (ditulis manual sebagai ZIP + XML, jadi tanpa library tambahan).
 */
object ReportExporter {

    private fun tanggalCetak() = SimpleDateFormat("dd MMMM yyyy", Locale("in", "ID")).format(Date())

    fun buildRows(
        k: Kolam, f: FcrData,
        hargaPakan: Double, hargaBibit: Double, hargaJual: Double, r: Report
    ) = listOf(
        ExportRow("Kolam", k.nama),
        ExportRow("Tanggal tebar", k.tanggalTebar),
        ExportRow("Jumlah bibit (ekor)", k.jumlahBibit),
        ExportRow("Berat bibit awal (kg)", k.beratBibitAwalKg),
        ExportRow("Berat panen (kg)", f.beratPanenKg),
        ExportRow("FCR", Math.round(f.fcr * 100) / 100.0),
        ExportRow("Harga pakan per kg", hargaPakan, rupiah = true),
        ExportRow("Harga bibit per ekor", hargaBibit, rupiah = true),
        ExportRow("Harga jual per kg", hargaJual, rupiah = true),
        ExportRow("Biaya Pakan", r.biayaPakan, rupiah = true),
        ExportRow("Biaya Bibit", r.biayaBibit, rupiah = true),
        ExportRow("Biaya Lainnya", r.biayaLain, rupiah = true),
        ExportRow("Total Pendapatan", r.pendapatan, rupiah = true, tebal = true),
        ExportRow("Laba Bersih", r.laba, rupiah = true, tebal = true)
    )

    private fun formatNilai(r: ExportRow): String = when {
        r.rupiah && r.nilai is Number -> CalculatorHelper.formatRupiah(r.nilai.toDouble())
        r.nilai is Double -> CalculatorHelper.formatAngka(r.nilai)
        else -> r.nilai.toString()
    }

    fun tulisPdf(out: OutputStream, rows: List<ExportRow>) {
        val doc = PdfDocument()
        val page = doc.startPage(PdfDocument.PageInfo.Builder(595, 842, 1).create()) // A4
        val c = page.canvas
        val judul = Paint().apply { textSize = 20f; typeface = Typeface.DEFAULT_BOLD }
        val normal = Paint().apply { textSize = 12f }
        val tebal = Paint(normal).apply { typeface = Typeface.DEFAULT_BOLD }
        val garis = Paint().apply { strokeWidth = 0.5f; color = 0xFFBBBBBB.toInt() }

        c.drawText("Laporan Finansial LeleSmart", 40f, 60f, judul)
        c.drawText("Dicetak: ${tanggalCetak()}", 40f, 80f, normal)
        var y = 120f
        for (r in rows) {
            val p = if (r.tebal) tebal else normal
            val teks = formatNilai(r)
            c.drawText(r.label, 40f, y, p)
            c.drawText(teks, 555f - p.measureText(teks), y, p)
            c.drawLine(40f, y + 6f, 555f, y + 6f, garis)
            y += 26f
        }
        doc.finishPage(page)
        doc.writeTo(out)
        doc.close()
    }

    fun tulisXlsx(out: OutputStream, rows: List<ExportRow>) {
        fun esc(s: String) = s.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;")
        fun str(ref: String, s: String) = """<c r="$ref" t="inlineStr"><is><t>${esc(s)}</t></is></c>"""

        val sheet = StringBuilder()
        sheet.append("""<?xml version="1.0" encoding="UTF-8" standalone="yes"?>""")
        sheet.append("""<worksheet xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main">""")
        sheet.append("""<cols><col min="1" max="1" width="28" customWidth="1"/><col min="2" max="2" width="22" customWidth="1"/></cols><sheetData>""")
        sheet.append("""<row r="1">${str("A1", "Laporan Finansial LeleSmart")}</row>""")
        sheet.append("""<row r="2">${str("A2", "Dicetak")}${str("B2", tanggalCetak())}</row>""")
        sheet.append("""<row r="4">${str("A4", "Keterangan")}${str("B4", "Nilai")}</row>""")
        rows.forEachIndexed { i, r ->
            val n = 5 + i
            val nilai = if (r.nilai is Number) """<c r="B$n"><v>${r.nilai.toDouble()}</v></c>""" else str("B$n", r.nilai.toString())
            sheet.append("""<row r="$n">${str("A$n", r.label)}$nilai</row>""")
        }
        sheet.append("</sheetData></worksheet>")

        val ns = "http://schemas.openxmlformats.org/officeDocument/2006"
        ZipOutputStream(out).use { z ->
            fun add(nama: String, isi: String) {
                z.putNextEntry(ZipEntry(nama)); z.write(isi.toByteArray(Charsets.UTF_8)); z.closeEntry()
            }
            add("[Content_Types].xml", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Types xmlns="http://schemas.openxmlformats.org/package/2006/content-types"><Default Extension="rels" ContentType="application/vnd.openxmlformats-package.relationships+xml"/><Default Extension="xml" ContentType="application/xml"/><Override PartName="/xl/workbook.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.sheet.main+xml"/><Override PartName="/xl/worksheets/sheet1.xml" ContentType="application/vnd.openxmlformats-officedocument.spreadsheetml.worksheet+xml"/></Types>""")
            add("_rels/.rels", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="$ns/relationships/officeDocument" Target="xl/workbook.xml"/></Relationships>""")
            add("xl/workbook.xml", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><workbook xmlns="http://schemas.openxmlformats.org/spreadsheetml/2006/main" xmlns:r="$ns/relationships"><sheets><sheet name="Laporan" sheetId="1" r:id="rId1"/></sheets></workbook>""")
            add("xl/_rels/workbook.xml.rels", """<?xml version="1.0" encoding="UTF-8" standalone="yes"?><Relationships xmlns="http://schemas.openxmlformats.org/package/2006/relationships"><Relationship Id="rId1" Type="$ns/relationships/worksheet" Target="worksheets/sheet1.xml"/></Relationships>""")
            add("xl/worksheets/sheet1.xml", sheet.toString())
        }
    }
}
