package com.tumbuhkita.app.ui.auth

import android.content.Intent
import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.tumbuhkita.app.databinding.ActivityRegisterBinding
import com.tumbuhkita.app.utils.hide
import com.tumbuhkita.app.utils.show
import com.tumbuhkita.app.utils.showToast
import com.tumbuhkita.app.viewmodel.AuthViewModel

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }
        observeViewModel()

        binding.btnRegister.setOnClickListener {
            val name            = binding.etName.text.toString().trim()
            val email           = binding.etEmail.text.toString().trim()
            val phone           = binding.etPhone.text.toString().trim()
            val password        = binding.etPassword.text.toString()
            val confirmPassword = binding.etConfirmPassword.text.toString()

            // Validasi
            var hasError = false
            if (name.isEmpty())                      { binding.tilName.error = "Nama wajib diisi"; hasError = true }
            if (email.isEmpty())                     { binding.tilEmail.error = "Email wajib diisi"; hasError = true }
            if (phone.isEmpty())                     { binding.tilPhone.error = "No HP wajib diisi"; hasError = true }
            if (password.length < 6)                 { binding.tilPassword.error = "Minimal 6 karakter"; hasError = true }
            if (password != confirmPassword)         { binding.tilConfirmPassword.error = "Password tidak cocok"; hasError = true }
            if (hasError) return@setOnClickListener

            // Reset error dan proses
            listOf(binding.tilName, binding.tilEmail, binding.tilPhone,
                binding.tilPassword, binding.tilConfirmPassword)
                .forEach { it.error = null }

            authViewModel.registerWithEmail(name, email, phone, password)
        }

        binding.tvLogin.setOnClickListener { finish() }
    }

    private fun observeViewModel() {
        authViewModel.isLoading.observe(this) { loading ->
            if (loading) binding.progressBar.show() else binding.progressBar.hide()
            binding.btnRegister.isEnabled = !loading
        }

        authViewModel.registerResult.observe(this) { result ->
            result
                .onSuccess {
                    showToast("Akun berhasil dibuat! Silakan login.")
                    startActivity(
                        Intent(this, LoginActivity::class.java)
                            .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
                    )
                    finish()
                }
                .onFailure { showToast("Pendaftaran gagal: ${it.message}") }
        }
    }
}