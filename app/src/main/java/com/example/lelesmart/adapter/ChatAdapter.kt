package com.example.lelesmart.adapter

import android.view.Gravity
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.FrameLayout
import androidx.recyclerview.widget.RecyclerView
import com.example.lelesmart.R
import com.example.lelesmart.databinding.ItemChatBinding
import com.example.lelesmart.model.ChatMessage

class ChatAdapter(private val items: List<ChatMessage>) : RecyclerView.Adapter<ChatAdapter.VH>() {

    inner class VH(private val b: ItemChatBinding) : RecyclerView.ViewHolder(b.root) {
        fun bind(m: ChatMessage) {
            val ctx = b.root.context
            b.tvPesan.text = m.teks
            val lp = b.tvPesan.layoutParams as FrameLayout.LayoutParams
            lp.gravity = if (m.dariUser) Gravity.END else Gravity.START
            b.tvPesan.layoutParams = lp
            b.tvPesan.setBackgroundResource(if (m.dariUser) R.drawable.bg_bubble_user else R.drawable.bg_bubble_ai)
            b.tvPesan.setTextColor(ctx.getColor(if (m.dariUser) android.R.color.white else R.color.text_primary))
            b.tvPesan.alpha = if (m.loading) 0.6f else 1f
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        VH(ItemChatBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: VH, position: Int) = holder.bind(items[position])
    override fun getItemCount() = items.size
}
