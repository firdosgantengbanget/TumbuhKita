package com.tumbuhkita.app.data.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.tumbuhkita.app.data.model.Tips
import com.tumbuhkita.app.databinding.ItemTipsBinding

class TipsAdapter(
    private val onItemClick: (Tips) -> Unit
) : ListAdapter<Tips, TipsAdapter.TipsViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        TipsViewHolder(ItemTipsBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: TipsViewHolder, position: Int) =
        holder.bind(getItem(position))

    inner class TipsViewHolder(private val binding: ItemTipsBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(tips: Tips) {
            binding.tvTitle.text   = tips.title
            // Tampilkan 80 karakter pertama sebagai preview
            binding.tvPreview.text = if (tips.content.length > 80)
                "${tips.content.take(80)}…" else tips.content
            binding.root.setOnClickListener { onItemClick(tips) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Tips>() {
        override fun areItemsTheSame(old: Tips, new: Tips) = old.id == new.id
        override fun areContentsTheSame(old: Tips, new: Tips) = old == new
    }
}