package com.tumbuhkita.app.data.adapter

import android.graphics.BitmapFactory
import android.graphics.Color
import android.util.Base64
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.tumbuhkita.app.R
import com.tumbuhkita.app.data.model.Child
import com.tumbuhkita.app.databinding.ItemChildBinding
import com.tumbuhkita.app.utils.GrowthCalculator

class ChildAdapter(
    private val onItemClick: (Child) -> Unit,
    private val onEditClick: (Child) -> Unit,
    private val onDeleteClick: (Child) -> Unit
) : ListAdapter<Child, ChildAdapter.ChildViewHolder>(DiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ChildViewHolder {
        val binding = ItemChildBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ChildViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ChildViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ChildViewHolder(
        private val b: ItemChildBinding
    ) : RecyclerView.ViewHolder(b.root) {

        fun bind(child: Child) {

            // ===================== TEXT =====================
            b.tvChildName.text = child.name
            b.tvChildAge.text = "Usia: ${GrowthCalculator.formatAge(child.age)}"

            // ===================== GENDER =====================
            val gender = child.gender.ifEmpty { "Laki-laki" }
            b.tvGender.text = gender

            if (gender == "Perempuan") {
                b.tvGender.setBackgroundColor(Color.parseColor("#E91E8C"))
            } else {
                b.tvGender.setBackgroundColor(Color.parseColor("#1976D2"))
            }

            // ===================== FOTO =====================
            val defaultAvatar = getDefaultAvatar(gender, child.age)

            if (!child.photoBase64.isNullOrEmpty()) {
                try {
                    val decodedBytes = Base64.decode(child.photoBase64, Base64.DEFAULT)
                    val bitmap = BitmapFactory.decodeByteArray(decodedBytes, 0, decodedBytes.size)

                    Glide.with(b.root.context)
                        .load(bitmap)
                        .placeholder(defaultAvatar)
                        .error(defaultAvatar)
                        .into(b.ivChildPhoto)

                } catch (e: Exception) {
                    b.ivChildPhoto.setImageResource(defaultAvatar)
                }
            } else {
                b.ivChildPhoto.setImageResource(defaultAvatar)
            }

            // ===================== CLICK =====================
            b.root.setOnClickListener { onItemClick(child) }
            b.btnEdit.setOnClickListener { onEditClick(child) }
            b.btnDelete.setOnClickListener { onDeleteClick(child) }
        }

        // ===================== AVATAR DINAMIS =====================
        private fun getDefaultAvatar(gender: String, age: Int): Int {
            val year = (age / 12).coerceIn(1, 5)

            return when (gender) {
                "Perempuan" -> {
                    when (year) {
                        1 -> R.drawable.ic_girl_1yr
                        2 -> R.drawable.ic_girl_2yr
                        3 -> R.drawable.ic_girl_3yr
                        4 -> R.drawable.ic_girl_4yr
                        else -> R.drawable.ic_girl_5yr
                    }
                }
                else -> {
                    when (year) {
                        1 -> R.drawable.ic_boy_1yr
                        2 -> R.drawable.ic_boy_2yr
                        3 -> R.drawable.ic_boy_3yr
                        4 -> R.drawable.ic_boy_4yr
                        else -> R.drawable.ic_boy_5yr
                    }
                }
            }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<Child>() {
        override fun areItemsTheSame(old: Child, new: Child) = old.id == new.id
        override fun areContentsTheSame(old: Child, new: Child) = old == new
    }
}