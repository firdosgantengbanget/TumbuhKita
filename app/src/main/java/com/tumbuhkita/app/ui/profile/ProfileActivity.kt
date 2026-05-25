package com.tumbuhkita.app.ui.profile

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.LayoutInflater
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.textfield.TextInputEditText
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.tumbuhkita.app.R
import com.tumbuhkita.app.databinding.ActivityProfileBinding
import com.tumbuhkita.app.ui.auth.LoginActivity
import com.tumbuhkita.app.utils.Constants
import com.tumbuhkita.app.utils.ImageUtils
import com.tumbuhkita.app.utils.hide
import com.tumbuhkita.app.utils.show
import com.tumbuhkita.app.utils.showToast
import com.tumbuhkita.app.viewmodel.AuthViewModel
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private val authViewModel: AuthViewModel by viewModels()
    private val auth = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()

    private var currentName = ""
    private var currentPhone = ""

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) galleryLauncher.launch("image/*")
        else showToast("Izin galeri diperlukan")
    }

    private val galleryLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { savePhotoAsBase64(it) }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        loadProfile()

        binding.ivProfile.setOnClickListener { openGallery() }
        binding.tvChangePhoto.setOnClickListener { openGallery() }

        binding.btnEditProfile.setOnClickListener {
            showEditProfileDialog()
        }

        binding.btnLogout.setOnClickListener {
            showLogoutDialog()
        }
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Profil"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun loadProfile() {
        val uid = auth.currentUser?.uid ?: return

        firestore.collection(Constants.COLLECTION_USERS)
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->

                currentName = doc.getString("name") ?: ""
                currentPhone = doc.getString("phone") ?: ""

                binding.tvName.text = currentName.ifEmpty { "-" }
                binding.tvEmail.text = doc.getString("email") ?: "-"
                binding.tvPhone.text = currentPhone.ifEmpty { "-" }

                val base64 = doc.getString("photoBase64") ?: ""
                if (base64.isNotEmpty()) {
                    CoroutineScope(Dispatchers.IO).launch {
                        val bitmap = ImageUtils.base64ToBitmap(base64)
                        withContext(Dispatchers.Main) {
                            bitmap?.let {
                                binding.ivProfile.setImageBitmap(it)
                            }
                        }
                    }
                } else {
                    binding.ivProfile.setImageResource(R.drawable.ic_profile_placeholder)
                }
            }
    }

    // ================= EDIT PROFILE =================
    private fun showEditProfileDialog() {
        val view = LayoutInflater.from(this)
            .inflate(R.layout.dialog_edit_profile, null)

        val etName = view.findViewById<TextInputEditText>(R.id.etEditName)
        val etPhone = view.findViewById<TextInputEditText>(R.id.etEditPhone)

        etName.setText(currentName)
        etPhone.setText(currentPhone)

        AlertDialog.Builder(this)
            .setTitle("Edit Profil")
            .setView(view)
            .setPositiveButton("Simpan") { _, _ ->

                val name = etName.text.toString().trim()
                val phone = etPhone.text.toString().trim()

                if (name.isEmpty()) {
                    showToast("Nama tidak boleh kosong")
                    return@setPositiveButton
                }

                saveProfile(name, phone)
            }
            .setNegativeButton("Batal", null)
            .show()
    }

    private fun saveProfile(name: String, phone: String) {
        val uid = auth.currentUser?.uid ?: return

        binding.btnEditProfile.isEnabled = false
        binding.btnEditProfile.text = "Menyimpan..."

        firestore.collection(Constants.COLLECTION_USERS)
            .document(uid)
            .update(
                mapOf(
                    "name" to name,
                    "phone" to phone
                )
            )
            .addOnSuccessListener {
                currentName = name
                currentPhone = phone

                binding.tvName.text = name
                binding.tvPhone.text = phone.ifEmpty { "-" }

                binding.btnEditProfile.isEnabled = true
                binding.btnEditProfile.text = "Edit Profil"

                showToast("Profil berhasil diperbarui")
            }
            .addOnFailureListener { e ->
                binding.btnEditProfile.isEnabled = true
                binding.btnEditProfile.text = "Edit Profil"

                showToast("Gagal update profil: ${e.message}")
            }
    }

    // ================= FOTO =================
    private fun openGallery() {
        val perm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU)
            Manifest.permission.READ_MEDIA_IMAGES
        else Manifest.permission.READ_EXTERNAL_STORAGE

        if (ContextCompat.checkSelfPermission(this, perm)
            == PackageManager.PERMISSION_GRANTED
        ) {
            galleryLauncher.launch("image/*")
        } else {
            permissionLauncher.launch(perm)
        }
    }

    private fun savePhotoAsBase64(uri: Uri) {
        val uid = auth.currentUser?.uid ?: return

        CoroutineScope(Dispatchers.IO).launch {
            val base64 = ImageUtils.uriToBase64(this@ProfileActivity, uri)

            withContext(Dispatchers.Main) {
                if (base64 == null) {
                    showToast("Gagal memproses foto")
                    return@withContext
                }

                firestore.collection(Constants.COLLECTION_USERS)
                    .document(uid)
                    .update("photoBase64", base64)
                    .addOnSuccessListener {
                        showToast("Foto berhasil diperbarui")
                        ImageUtils.base64ToBitmap(base64)?.let {
                            binding.ivProfile.setImageBitmap(it)
                        }
                    }
            }
        }
    }

    // ================= LOGOUT =================
    private fun showLogoutDialog() {
        AlertDialog.Builder(this)
            .setTitle("Keluar")
            .setMessage("Yakin ingin keluar?")
            .setPositiveButton("Ya") { _, _ ->
                authViewModel.logout()
                startActivity(
                    Intent(this, LoginActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
                )
            }
            .setNegativeButton("Batal", null)
            .show()
    }
}