package com.tumbuhkita.app.ui.child

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.tumbuhkita.app.data.adapter.GrowthAdapter
import com.tumbuhkita.app.data.model.GrowthRecord
import com.tumbuhkita.app.databinding.ActivityAddChildBinding
import com.tumbuhkita.app.databinding.DialogAddGrowthBinding
import com.tumbuhkita.app.utils.Constants
import com.tumbuhkita.app.utils.GrowthCalculator
import com.tumbuhkita.app.utils.hide
import com.tumbuhkita.app.utils.show
import com.tumbuhkita.app.utils.showToast
import com.tumbuhkita.app.viewmodel.ChildViewModel
import java.text.SimpleDateFormat
import java.util.Locale

class AddChildActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddChildBinding
    private val childViewModel: ChildViewModel by viewModels()
    private lateinit var growthAdapter: GrowthAdapter

    private var childId   = ""
    private var childName = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAddChildBinding.inflate(layoutInflater)
        setContentView(binding.root)

        childId   = intent.getStringExtra(Constants.EXTRA_CHILD_ID) ?: ""
        childName = intent.getStringExtra(Constants.EXTRA_CHILD_NAME) ?: "Anak"

        if (childId.isEmpty()) {
            showToast("Error: ID anak tidak ditemukan")
            finish()
            return
        }

        setupToolbar()
        setupRecyclerView()
        observeViewModel()

        binding.fabAddRecord.setOnClickListener {
            showAddEditRecordDialog(null)
        }

        binding.btnChart.setOnClickListener {
            startActivity(
                Intent(this, GrowthChartActivity::class.java)
                    .putExtra(Constants.EXTRA_CHILD_ID, childId)
                    .putExtra(Constants.EXTRA_CHILD_NAME, childName)
            )
        }

        childViewModel.loadGrowthRecords(childId)
    }

    override fun onResume() {
        super.onResume()
        childViewModel.loadGrowthRecords(childId)
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Riwayat: $childName"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    // ===============================
    // RECYCLER VIEW + DETAIL CLICK
    // ===============================
    private fun setupRecyclerView() {
        growthAdapter = GrowthAdapter(
            onEditClick = { showAddEditRecordDialog(it) },
            onDeleteClick = { record ->
                AlertDialog.Builder(this)
                    .setTitle("Hapus Catatan")
                    .setMessage("Yakin ingin menghapus catatan ini?")
                    .setPositiveButton("Hapus") { _, _ ->
                        childViewModel.deleteGrowthRecord(record.id, childId)
                    }
                    .setNegativeButton("Batal", null)
                    .show()
            },
            onDetailClick = { record ->
                tampilkanDetailRiwayat(record)
            }
        )

        binding.rvGrowthRecords.apply {
            layoutManager = LinearLayoutManager(this@AddChildActivity)
            adapter = growthAdapter
            itemAnimator = null
        }
    }

    private fun observeViewModel() {
        childViewModel.isLoading.observe(this) {
            if (it) binding.progressBar.show() else binding.progressBar.hide()
        }

        childViewModel.growthRecords.observe(this) { records ->
            if (records.isEmpty()) {
                binding.tvEmpty.show()
                binding.rvGrowthRecords.hide()
            } else {
                binding.tvEmpty.hide()
                binding.rvGrowthRecords.show()
                growthAdapter.submitList(records.toList())
            }
        }

        childViewModel.operationResult.observe(this) { result ->
            result.onSuccess {
                showToast(it)
                childViewModel.loadGrowthRecords(childId)
            }.onFailure {
                showToast(it.message ?: "Terjadi kesalahan")
            }
        }
    }

    // ===============================
    // INPUT + VALIDASI + CEK
    // ===============================
    private fun showAddEditRecordDialog(record: GrowthRecord?) {
        val dlg = DialogAddGrowthBinding.inflate(LayoutInflater.from(this))
        val isEdit = record != null

        if (isEdit) {
            dlg.etAgeMonths.setText(record!!.ageMonths.toString())
            dlg.etWeight.setText(record.weight.toString())
            dlg.etHeight.setText(record.height.toString())
        }

        AlertDialog.Builder(this)
            .setTitle(if (isEdit) "Edit Catatan" else "Tambah Catatan")
            .setView(dlg.root)
            .setPositiveButton(if (isEdit) "Cek & Simpan" else "Cek & Tambah") { _, _ ->

                val ageStr = dlg.etAgeMonths.text.toString().trim()
                val weightStr = dlg.etWeight.text.toString().trim()
                val heightStr = dlg.etHeight.text.toString().trim()

                if (ageStr.isEmpty() || weightStr.isEmpty() || heightStr.isEmpty()) {
                    showToast("Semua field harus diisi")
                    return@setPositiveButton
                }

                val age = ageStr.toIntOrNull()
                val weight = weightStr.toDoubleOrNull()
                val height = heightStr.toDoubleOrNull()

                when {
                    age == null || age <= 0 || age > 60 ->
                        showToast("Usia harus 1–60 bulan")

                    weight == null || weight < 1 || weight > 50 ->
                        showToast("Berat harus 1–50 kg")

                    height == null || height < 40 || height > 150 ->
                        showToast("Tinggi harus 40–150 cm")

                    else -> tampilkanRingkasanStatus(
                        age, weight, height, isEdit, record?.id ?: ""
                    )
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // ===============================
    // RINGKASAN SEBELUM SIMPAN
    // ===============================
    private fun tampilkanRingkasanStatus(
        age: Int,
        weight: Double,
        height: Double,
        isEdit: Boolean,
        recordId: String
    ) {
        val result = GrowthCalculator.calculateDetail(weight, height, age)

        val title = if (result.statusOverall == GrowthCalculator.STATUS_NORMAL)
            "✅ Status: Normal"
        else
            "⚠️ Perlu Perhatian"

        val message = """
            Usia: ${GrowthCalculator.formatAge(age)}
            
            Berat: $weight kg
            Tinggi: $height cm
            
            BB/U  : ${result.statusBBU}
            TB/U  : ${result.statusTBU}
            BB/TB : ${result.statusBBTB}
            
            -------------------------
            Ideal:
            Berat  : ${"%.1f".format(result.beratIdeal)} kg
            Tinggi : ${"%.1f".format(result.tinggiIdeal)} cm
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle(title)
            .setMessage(message)
            .setPositiveButton("Simpan") { _, _ ->
                if (isEdit) {
                    childViewModel.updateGrowthRecord(
                        recordId, childId, age, weight, height
                    )
                } else {
                    childViewModel.addGrowthRecord(
                        childId, age, weight, height
                    )
                }
            }
            .setNegativeButton("Periksa Ulang", null)
            .show()
    }

    // ===============================
    // DETAIL SAAT ITEM DIKLIK
    // ===============================
    private fun tampilkanDetailRiwayat(record: GrowthRecord) {

        val result = GrowthCalculator.calculateDetail(
            weightKg  = record.weight,
            heightCm  = record.height,
            ageMonths = record.ageMonths
        )

        val sdf = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID"))
        val tanggal = sdf.format(record.date.toDate())

        val message = """
            Tanggal: $tanggal
            
            Usia: ${GrowthCalculator.formatAge(record.ageMonths)}
            
            Berat: ${record.weight} kg
            Tinggi: ${record.height} cm
            
            BB/U  : ${result.statusBBU}
            TB/U  : ${result.statusTBU}
            BB/TB : ${result.statusBBTB}
            
            -------------------------
            Ideal:
            Berat  : ${"%.1f".format(result.beratIdeal)} kg
            Tinggi : ${"%.1f".format(result.tinggiIdeal)} cm
        """.trimIndent()

        AlertDialog.Builder(this)
            .setTitle("Detail Pertumbuhan")
            .setMessage(message)
            .setPositiveButton("Tutup", null)
            .show()
    }
}