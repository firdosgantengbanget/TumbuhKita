package com.tumbuhkita.app.data.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.tumbuhkita.app.R
import com.tumbuhkita.app.data.model.Menu
import com.tumbuhkita.app.databinding.ItemMenuBinding

class MenuAdapter(
    private val onItemClick: (Menu) -> Unit
) : ListAdapter<Menu, MenuAdapter.MenuViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        MenuViewHolder(ItemMenuBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) =
        holder.bind(getItem(position))

    inner class MenuViewHolder(private val binding: ItemMenuBinding)
        : RecyclerView.ViewHolder(binding.root) {

        fun bind(menu: Menu) {
            binding.tvMenuTitle.text = menu.title
            binding.tvCategory.text  = menu.category

            Glide.with(binding.root.context)
                .load(menu.image)
                .centerCrop()
                .placeholder(R.drawable.placeholder_food)
                .error(R.drawable.placeholder_food)
                .into(binding.ivMenu)

            binding.root.setOnClickListener { onItemClick(menu) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Menu>() {
        override fun areItemsTheSame(old: Menu, new: Menu) = old.id == new.id
        override fun areContentsTheSame(old: Menu, new: Menu) = old == new
    }
}