package com.tumbuhkita.app.ui.auth

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.tumbuhkita.app.databinding.ActivityForgotPasswordBinding
import com.tumbuhkita.app.utils.hide
import com.tumbuhkita.app.utils.show
import com.tumbuhkita.app.utils.showToast
import com.tumbuhkita.app.viewmodel.AuthViewModel

class ForgotPasswordActivity : AppCompatActivity() {

    private lateinit var binding: ActivityForgotPasswordBinding
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityForgotPasswordBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.btnBack.setOnClickListener { finish() }

        authViewModel.isLoading.observe(this) { loading ->
            if (loading) binding.progressBar.show() else binding.progressBar.hide()
            binding.btnSend.isEnabled = !loading
        }

        authViewModel.resetResult.observe(this) { result ->
            result
                .onSuccess {
                    showToast("Email reset password telah dikirim. Cek inbox Anda!")
                    finish()
                }
                .onFailure { showToast("Gagal: ${it.message}") }
        }

        binding.btnSend.setOnClickListener {
            val email = binding.etEmail.text.toString().trim()
            if (email.isEmpty()) {
                binding.tilEmail.error = "Masukkan email Anda"
                return@setOnClickListener
            }
            binding.tilEmail.error = null
            authViewModel.sendPasswordReset(email)
        }
    }
}