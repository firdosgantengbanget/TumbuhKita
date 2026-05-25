package com.tumbuhkita.app.ui.auth

import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.android.gms.auth.api.signin.GoogleSignInClient
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.common.api.ApiException
import com.tumbuhkita.app.R
import com.tumbuhkita.app.databinding.ActivityLoginBinding
import com.tumbuhkita.app.ui.home.HomeActivity
import com.tumbuhkita.app.utils.hide
import com.tumbuhkita.app.utils.show
import com.tumbuhkita.app.utils.showToast
import com.tumbuhkita.app.viewmodel.AuthViewModel

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val authViewModel: AuthViewModel by viewModels()
    private lateinit var googleSignInClient: GoogleSignInClient

    // Launcher untuk Google Sign-In
    private val googleLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        Log.d("GoogleSignIn", "Result code: ${result.resultCode}")
        val task = GoogleSignIn.getSignedInAccountFromIntent(result.data)
        try {
            val account = task.getResult(ApiException::class.java)
            Log.d("GoogleSignIn", "Account: ${account.email}")
            Log.d("GoogleSignIn", "ID Token: ${account.idToken?.take(20)}...")

            if (account.idToken != null) {
                authViewModel.signInWithGoogle(account.idToken!!)
            } else {
                showToast("Token Google kosong. Pastikan SHA-1 sudah didaftarkan.")
                Log.e("GoogleSignIn", "ID Token is NULL - pastikan SHA-1 sudah benar di Firebase")
            }
        } catch (e: ApiException) {
            Log.e("GoogleSignIn", "ApiException code: ${e.statusCode} - ${e.message}")
            val msg = when (e.statusCode) {
                10   -> "Error konfigurasi (kode 10). Pastikan SHA-1 terdaftar di Firebase dan google-services.json sudah diperbarui."
                12500 -> "Google Play Services perlu diperbarui."
                12501 -> "Login dibatalkan oleh pengguna."
                else -> "Google Sign-In gagal (kode ${e.statusCode}): ${e.message}"
            }
            showToast(msg)
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupGoogleSignIn()
        observeViewModel()
        setupClickListeners()
    }

    /**
     * Inisialisasi Google Sign-In Client dengan Web Client ID yang benar
     */
    private fun setupGoogleSignIn() {
        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            // requestIdToken WAJIB menggunakan Web Client ID (type 3) dari google-services.json
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .requestProfile()
            .build()

        googleSignInClient = GoogleSignIn.getClient(this, gso)
    }

    private fun observeViewModel() {
        authViewModel.isLoading.observe(this) { loading ->
            if (loading) binding.progressBar.show() else binding.progressBar.hide()
            binding.btnLogin.isEnabled = !loading
            binding.btnGoogle.isEnabled = !loading
        }

        authViewModel.loginResult.observe(this) { result ->
            result
                .onSuccess {
                    showToast("Selamat datang!")
                    startActivity(Intent(this, HomeActivity::class.java)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK))
                    finish()
                }
                .onFailure {
                    Log.e("Login", "Error: ${it.message}")
                    showToast("Login gagal: ${it.message}")
                }
        }
    }

    private fun setupClickListeners() {
        binding.btnLogin.setOnClickListener {
            val email    = binding.etEmail.text.toString().trim()
            val password = binding.etPassword.text.toString()

            when {
                email.isEmpty()     -> binding.tilEmail.error = "Email wajib diisi"
                password.isEmpty()  -> binding.tilPassword.error = "Password wajib diisi"
                password.length < 6 -> binding.tilPassword.error = "Password minimal 6 karakter"
                else -> {
                    binding.tilEmail.error    = null
                    binding.tilPassword.error = null
                    authViewModel.loginWithEmail(email, password)
                }
            }
        }

        binding.btnGoogle.setOnClickListener {
            // Sign out dulu agar muncul dialog pilih akun (tidak auto-login)
            googleSignInClient.signOut().addOnCompleteListener {
                googleLauncher.launch(googleSignInClient.signInIntent)
            }
        }

        binding.tvRegister.setOnClickListener {
            startActivity(Intent(this, RegisterActivity::class.java))
        }

        binding.tvForgotPassword.setOnClickListener {
            startActivity(Intent(this, ForgotPasswordActivity::class.java))
        }
    }
}