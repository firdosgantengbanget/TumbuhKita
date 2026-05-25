package com.tumbuhkita.app.ui.child

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.tumbuhkita.app.data.adapter.ChildAdapter
import com.tumbuhkita.app.data.model.Child
import com.tumbuhkita.app.databinding.ActivityChildListBinding
import com.tumbuhkita.app.databinding.DialogAddChildBinding
import com.tumbuhkita.app.utils.Constants
import com.tumbuhkita.app.utils.hide
import com.tumbuhkita.app.utils.show
import com.tumbuhkita.app.utils.showToast
import com.tumbuhkita.app.viewmodel.ChildViewModel

class ChildListActivity : AppCompatActivity() {

    private lateinit var binding: ActivityChildListBinding
    private val childViewModel: ChildViewModel by viewModels()
    private lateinit var childAdapter: ChildAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityChildListBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupRecyclerView()
        observeViewModel()

        binding.fabAdd.setOnClickListener {
            showAddEditDialog(null)
        }

        childViewModel.loadChildren()
    }

    // ===================== TOOLBAR =====================
    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Data Anak"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    // ===================== RECYCLER =====================
    private fun setupRecyclerView() {
        childAdapter = ChildAdapter(
            onItemClick = { child ->
                startActivity(
                    Intent(this, AddChildActivity::class.java)
                        .putExtra(Constants.EXTRA_CHILD_ID, child.id)
                        .putExtra(Constants.EXTRA_CHILD_NAME, child.name)
                )
            },
            onEditClick = { child ->
                showAddEditDialog(child)
            },
            onDeleteClick = { child ->
                showDeleteConfirmation(child)
            }
        )

        binding.rvChildren.apply {
            layoutManager = LinearLayoutManager(this@ChildListActivity)
            adapter = childAdapter
        }
    }

    // ===================== OBSERVE =====================
    private fun observeViewModel() {
        childViewModel.isLoading.observe(this) { loading ->
            if (loading) binding.progressBar.show()
            else binding.progressBar.hide()
        }

        childViewModel.children.observe(this) { children ->
            if (children.isEmpty()) {
                binding.tvEmpty.show()
                binding.rvChildren.hide()
            } else {
                binding.tvEmpty.hide()
                binding.rvChildren.show()
                childAdapter.submitList(children)
            }
        }

        childViewModel.operationResult.observe(this) { result ->
            result
                .onSuccess { showToast(it) }
                .onFailure { showToast(it.message ?: "Terjadi kesalahan") }
        }
    }

    // ===================== ADD / EDIT =====================
    private fun showAddEditDialog(child: Child?) {
        val dlg = DialogAddChildBinding.inflate(LayoutInflater.from(this))
        val isEdit = child != null

        if (isEdit) {
            dlg.etName.setText(child!!.name)
            dlg.etAge.setText(child.age.toString())

            if (child.gender == "Perempuan") {
                dlg.rbPerempuan.isChecked = true
            } else {
                dlg.rbLakiLaki.isChecked = true
            }
        }

        AlertDialog.Builder(this)
            .setTitle(if (isEdit) "Edit Data Anak" else "Tambah Anak")
            .setView(dlg.root)
            .setPositiveButton(if (isEdit) "Simpan" else "Tambah") { _, _ ->

                val name = dlg.etName.text.toString().trim()
                val age = dlg.etAge.text.toString().trim().toIntOrNull() ?: 0
                val gender = if (dlg.rbPerempuan.isChecked) "Perempuan" else "Laki-laki"

                when {
                    name.isEmpty() -> showToast("Nama wajib diisi")
                    age !in 1..60 -> showToast("Usia harus 1–60 bulan")
                    isEdit -> childViewModel.updateChild(child!!.id, name, age, gender)
                    else -> childViewModel.addChild(name, age, gender)
                }
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    // ===================== DELETE =====================
    private fun showDeleteConfirmation(child: Child) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Data Anak")
            .setMessage("Yakin hapus ${child.name}? Data tidak bisa dikembalikan.")
            .setPositiveButton("Hapus") { _, _ ->
                childViewModel.deleteChild(child.id)
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}