package com.example.lelesmart.adapter

import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.res.ColorStateList
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.lelesmart.R
import com.example.lelesmart.databinding.ItemKolamBinding
import com.example.lelesmart.model.Kolam
import com.example.lelesmart.utils.CalculatorHelper

/**
 * simple = true  -> mode Home: kartu ringkas + chevron.
 * simple = false -> mode menu Kolam: info lengkap + tombol Edit & Hapus.
 */
class KolamAdapter(
    private val simple: Boolean = false,
    private val onClick: (Kolam) -> Unit = {},
    private val onEdit: (Kolam) -> Unit = {},
    private val onHapus: (Kolam) -> Unit = {},
    private val onPanen: (Kolam) -> Unit = {}
) : ListAdapter<Kolam, KolamAdapter.VH>(Diff) {

    inner class VH(private val b: ItemKolamBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(k: Kolam) {
            val jumlah = CalculatorHelper.formatRibuan(k.jumlahBibit.toLong())
            b.tvNama.text = k.nama
            b.tvJumlah.text = if (simple) "$jumlah ekor bibit"
            else "$jumlah ekor bibit • ${CalculatorHelper.formatAngka(k.beratBibitAwalKg, 1)} kg"
            b.tvInfo.text = "Tanggal tebar: ${k.tanggalTebar}"
            b.tvFcr.text = "FCR: " + (k.fcr?.let { CalculatorHelper.formatAngka(it) } ?: "-")
            b.tvChevron.visibility = if (simple) View.VISIBLE else View.GONE
            b.layoutAksi.visibility = if (simple) View.GONE else View.VISIBLE
            b.tvBadge.text = if (k.kosong) "Kosong" else "Aktif"
            if (k.kosong) {
                b.tvJumlah.text = "Sudah dipanen, siap diisi lagi"
                b.tvInfo.text = ""
            }
            b.btnEdit.visibility = if (k.kosong) View.GONE else View.VISIBLE
            b.btnPanen.text = if (k.kosong) "Isi Bibit" else "Selesai Panen"
            b.btnPanen.setOnClickListener { onPanen(k) }
            tampilkanReminder(CalculatorHelper.infoPanen(k.tanggalTebar))
            b.root.setOnClickListener { onClick(k) }
            b.btnEdit.setOnClickListener { onEdit(k) }
            b.btnHapus.setOnClickListener { onHapus(k) }
        }

        fun hentikanAnimasi() {
            (b.layoutReminder.tag as? ObjectAnimator)?.cancel()
            b.layoutReminder.tag = null
            b.layoutReminder.alpha = 1f
        }

        private fun tampilkanReminder(info: CalculatorHelper.PanenInfo?) {
            hentikanAnimasi()
            if (info == null) { b.layoutReminder.visibility = View.GONE; return }
            b.layoutReminder.visibility = View.VISIBLE
            val ctx = b.root.context
            val warn = info.sisaHari <= 7

            b.tvReminder.text = when {
                info.sisaHari > 7 -> "🗓 Panen dalam ${info.sisaHari} hari"
                info.sisaHari > 0 -> "⏰ Seminggu lagi kolam akan dipanen (${info.sisaHari} hari lagi)"
                info.sisaHari == 0 -> "🎣 Hari ini waktunya panen!"
                else -> "⚠️ Panen terlambat ${-info.sisaHari} hari"
            }
            b.tvHariKe.text = "Hari ke-${info.hariKe.coerceAtLeast(0)} dari ${CalculatorHelper.MASA_PELIHARA_HARI}"
            b.layoutReminder.backgroundTintList = ColorStateList.valueOf(
                ctx.getColor(if (warn) R.color.reminder_warn_bg else R.color.primary_container))
            b.tvReminder.setTextColor(ctx.getColor(if (warn) R.color.reminder_warn_text else R.color.primary_dark))
            b.progressPanen.progressTintList = ColorStateList.valueOf(
                ctx.getColor(if (warn) R.color.fcr_kurang else R.color.primary))

            // Bar terisi dengan animasi; saat H-7 sampai hari H, kartu berkedip pelan
            ObjectAnimator.ofInt(b.progressPanen, "progress", 0, info.persen).setDuration(1000).start()
            if (warn) {
                b.layoutReminder.tag = ObjectAnimator.ofFloat(b.layoutReminder, "alpha", 1f, 0.65f).apply {
                    duration = 800
                    repeatCount = ValueAnimator.INFINITE
                    repeatMode = ValueAnimator.REVERSE
                    start()
                }
            }
        }
    }

    override fun onViewRecycled(holder: VH) {
        holder.hentikanAnimasi()
        super.onViewRecycled(holder)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemKolamBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(getItem(position))

    private object Diff : DiffUtil.ItemCallback<Kolam>() {
        override fun areItemsTheSame(a: Kolam, b: Kolam) = a.id == b.id
        override fun areContentsTheSame(a: Kolam, b: Kolam) = a == b
    }
}
