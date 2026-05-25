package com.tumbuhkita.app.ui.child

import android.graphics.Color
import android.os.Bundle
import android.util.Log
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.components.XAxis
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter
import com.github.mikephil.charting.formatter.ValueFormatter
import com.tumbuhkita.app.databinding.ActivityGrowthChartBinding
import com.tumbuhkita.app.utils.Constants
import com.tumbuhkita.app.utils.hide
import com.tumbuhkita.app.utils.show
import com.tumbuhkita.app.viewmodel.ChildViewModel
import java.text.SimpleDateFormat
import java.util.Locale

class GrowthChartActivity : AppCompatActivity() {

    private lateinit var binding: ActivityGrowthChartBinding
    private val childViewModel: ChildViewModel by viewModels()
    private val sdf = SimpleDateFormat("dd/MM", Locale("id", "ID"))
    private val TAG = "GrowthChartActivity"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityGrowthChartBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val childId   = intent.getStringExtra(Constants.EXTRA_CHILD_ID)   ?: ""
        val childName = intent.getStringExtra(Constants.EXTRA_CHILD_NAME) ?: "Anak"

        Log.d(TAG, "childId=$childId")

        if (childId.isEmpty()) {
            showError("Error: ID anak tidak ditemukan")
            return
        }

        setupToolbar(childName)
        observeViewModel()
        childViewModel.loadGrowthRecords(childId)
    }

    private fun setupToolbar(name: String) {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Grafik: $name"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun observeViewModel() {
        childViewModel.isLoading.observe(this) { loading ->
            if (loading) {
                binding.progressBar.show()
                binding.tvEmpty.hide()
            } else {
                binding.progressBar.hide()
            }
        }

        childViewModel.growthRecords.observe(this) { records ->
            Log.d(TAG, "Data grafik: ${records.size} catatan")

            if (records.isEmpty()) {
                showError("Belum ada data pertumbuhan.\nTambahkan catatan terlebih dahulu.")
                return@observe
            }

            if (records.size < 2) {
                showError("Minimal 2 catatan diperlukan untuk menampilkan grafik.\nSaat ini: ${records.size} catatan.")
                return@observe
            }

            // Sembunyikan pesan error, tampilkan grafik
            binding.tvEmpty.hide()
            binding.cardWeight.show()
            binding.cardHeight.show()

            // Urutkan dari terlama ke terbaru
            val sorted = records.sortedBy { it.date.seconds }
            val labels = sorted.mapIndexed { idx, r ->
                try { sdf.format(r.date.toDate()) } catch (e: Exception) { "Data ${idx+1}" }
            }

            Log.d(TAG, "Labels: $labels")
            Log.d(TAG, "Weights: ${sorted.map { it.weight }}")
            Log.d(TAG, "Heights: ${sorted.map { it.height }}")

            drawWeightChart(
                sorted.mapIndexed { i, r -> Entry(i.toFloat(), r.weight.toFloat()) },
                labels
            )
            drawHeightChart(
                sorted.mapIndexed { i, r -> Entry(i.toFloat(), r.height.toFloat()) },
                labels
            )
        }
    }

    private fun showError(msg: String) {
        binding.progressBar.hide()
        binding.tvEmpty.show()
        binding.tvEmpty.text = msg
        binding.cardWeight.hide()
        binding.cardHeight.hide()
    }

    /** Grafik Berat Badan — garis hijau */
    private fun drawWeightChart(entries: List<Entry>, labels: List<String>) {
        if (entries.isEmpty()) return

        val dataSet = LineDataSet(entries, "Berat Badan (kg)").apply {
            color             = Color.parseColor("#4CAF50")
            setCircleColor(Color.parseColor("#388E3C"))
            lineWidth         = 2.5f
            circleRadius      = 6f
            circleHoleRadius  = 3f
            circleHoleColor   = Color.WHITE
            valueTextSize     = 11f
            valueTextColor    = Color.parseColor("#212121")
            mode              = LineDataSet.Mode.CUBIC_BEZIER
            setDrawFilled(true)
            fillColor         = Color.parseColor("#C8E6C9")
            fillAlpha         = 150
            highLightColor    = Color.parseColor("#A5D6A7")

            // Format value di atas titik data
            valueFormatter = object : ValueFormatter() {
                override fun getPointLabel(entry: Entry?) =
                    "${entry?.y?.toInt() ?: ""}kg"
            }
        }

        binding.chartWeight.apply {
            data = LineData(dataSet)

            // Konfigurasi sumbu X (label tanggal)
            xAxis.apply {
                valueFormatter     = IndexAxisValueFormatter(labels)
                position           = XAxis.XAxisPosition.BOTTOM
                granularity        = 1f
                textSize           = 10f
                textColor          = Color.parseColor("#616161")
                labelRotationAngle = if (labels.size > 4) -30f else 0f
                setDrawGridLines(false)
                labelCount         = minOf(labels.size, 6)
            }

            // Sumbu Y kiri
            axisLeft.apply {
                textSize  = 10f
                textColor = Color.parseColor("#616161")
                setDrawGridLines(true)
                gridColor = Color.parseColor("#F5F5F5")
                axisMinimum = (entries.minOf { it.y } - 2f).coerceAtLeast(0f)
                axisMaximum = entries.maxOf { it.y } + 3f
            }

            axisRight.isEnabled  = false
            description.isEnabled = false

            legend.apply {
                textSize  = 12f
                textColor = Color.parseColor("#212121")
                form      = Legend.LegendForm.LINE
            }

            setTouchEnabled(true)
            setScaleEnabled(false)
            setPinchZoom(false)
            setNoDataText("Tidak ada data")
            setNoDataTextColor(Color.parseColor("#757575"))

            animateX(800)
            invalidate()
        }
    }

    /** Grafik Tinggi Badan — garis biru */
    private fun drawHeightChart(entries: List<Entry>, labels: List<String>) {
        if (entries.isEmpty()) return

        val dataSet = LineDataSet(entries, "Tinggi Badan (cm)").apply {
            color             = Color.parseColor("#2196F3")
            setCircleColor(Color.parseColor("#1565C0"))
            lineWidth         = 2.5f
            circleRadius      = 6f
            circleHoleRadius  = 3f
            circleHoleColor   = Color.WHITE
            valueTextSize     = 11f
            valueTextColor    = Color.parseColor("#212121")
            mode              = LineDataSet.Mode.CUBIC_BEZIER
            setDrawFilled(true)
            fillColor         = Color.parseColor("#BBDEFB")
            fillAlpha         = 150
            highLightColor    = Color.parseColor("#90CAF9")

            valueFormatter = object : ValueFormatter() {
                override fun getPointLabel(entry: Entry?) =
                    "${entry?.y?.toInt() ?: ""}cm"
            }
        }

        binding.chartHeight.apply {
            data = LineData(dataSet)

            xAxis.apply {
                valueFormatter     = IndexAxisValueFormatter(labels)
                position           = XAxis.XAxisPosition.BOTTOM
                granularity        = 1f
                textSize           = 10f
                textColor          = Color.parseColor("#616161")
                labelRotationAngle = if (labels.size > 4) -30f else 0f
                setDrawGridLines(false)
                labelCount         = minOf(labels.size, 6)
            }

            axisLeft.apply {
                textSize  = 10f
                textColor = Color.parseColor("#616161")
                setDrawGridLines(true)
                gridColor = Color.parseColor("#F5F5F5")
                axisMinimum = (entries.minOf { it.y } - 5f).coerceAtLeast(0f)
                axisMaximum = entries.maxOf { it.y } + 5f
            }

            axisRight.isEnabled   = false
            description.isEnabled = false

            legend.apply {
                textSize  = 12f
                textColor = Color.parseColor("#212121")
                form      = Legend.LegendForm.LINE
            }

            setTouchEnabled(true)
            setScaleEnabled(false)
            setPinchZoom(false)

            animateX(800)
            invalidate()
        }
    }
}