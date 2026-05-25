package com.tumbuhkita.app.data.adapter

import android.graphics.Color
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.tumbuhkita.app.data.model.GrowthRecord
import com.tumbuhkita.app.databinding.ItemGrowthBinding
import com.tumbuhkita.app.utils.Constants
import com.tumbuhkita.app.utils.GrowthCalculator
import java.text.SimpleDateFormat
import java.util.Locale

class GrowthAdapter(
    private val onEditClick:   (GrowthRecord) -> Unit,
    private val onDeleteClick: (GrowthRecord) -> Unit,
    private val onDetailClick: (GrowthRecord) -> Unit = {}
) : ListAdapter<GrowthRecord, GrowthAdapter.GrowthViewHolder>(DiffCallback()) {

    private val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int) =
        GrowthViewHolder(
            ItemGrowthBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        )

    override fun onBindViewHolder(holder: GrowthViewHolder, position: Int) =
        holder.bind(getItem(position))

    inner class GrowthViewHolder(private val b: ItemGrowthBinding)
        : RecyclerView.ViewHolder(b.root) {

        fun bind(record: GrowthRecord) {

            // ── Tanggal ──
            b.tvDate.text = sdf.format(record.date.toDate())
            b.tvDate.setTextColor(Color.parseColor("#616161"))

            // ── Berat & Tinggi ──
            b.tvWeight.text = "${"%.1f".format(record.weight)} kg"
            b.tvHeight.text = "${"%.1f".format(record.height)} cm"
            b.tvWeight.setTextColor(Color.parseColor("#4CAF50"))
            b.tvHeight.setTextColor(Color.parseColor("#4CAF50"))

            // ── Status (support 2 sumber: Constants & GrowthCalculator) ──
            val isNormal =
                record.status == Constants.STATUS_NORMAL ||
                        record.status == GrowthCalculator.STATUS_NORMAL

            if (isNormal) {
                b.tvStatus.text = "✓ Normal"
                b.tvStatus.setTextColor(Color.parseColor("#2E7D32"))
                b.tvStatus.setBackgroundColor(Color.parseColor("#E8F5E9"))

                // warna box reason
                b.layoutReason.setBackgroundColor(Color.parseColor("#F1F8E9"))
                b.tvStatusReason.setTextColor(Color.parseColor("#558B2F"))

            } else {
                b.tvStatus.text = "⚠ Perlu Perhatian"
                b.tvStatus.setTextColor(Color.parseColor("#C62828"))
                b.tvStatus.setBackgroundColor(Color.parseColor("#FFEBEE"))

                // warna box reason
                b.layoutReason.setBackgroundColor(Color.parseColor("#FFF3E0"))
                b.tvStatusReason.setTextColor(Color.parseColor("#E65100"))
            }

            // ── Reason (alasan status) ──
            val reason = record.statusReason

            if (!reason.isNullOrEmpty()) {
                b.tvStatusReason.text = reason
                b.layoutReason.visibility = View.VISIBLE
            } else {
                // fallback hitung ulang kalau belum ada di DB
                val fallbackReason = GrowthCalculator.buildStatusReason(
                    record.weight,
                    record.height,
                    record.ageMonths
                )
                b.tvStatusReason.text = fallbackReason
                b.layoutReason.visibility = View.VISIBLE
            }

            // ── Aksi ──
            b.btnEdit.setOnClickListener   { onEditClick(record) }
            b.btnDelete.setOnClickListener { onDeleteClick(record) }

            // klik item → detail
            b.root.setOnClickListener { onDetailClick(record) }
        }
    }

    class DiffCallback : DiffUtil.ItemCallback<GrowthRecord>() {
        override fun areItemsTheSame(old: GrowthRecord, new: GrowthRecord) =
            old.id == new.id

        override fun areContentsTheSame(old: GrowthRecord, new: GrowthRecord) =
            old == new
    }
}