package com.tumbuhkita.app.ui

import android.annotation.SuppressLint
import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.View
import android.view.animation.AnimationUtils
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.tumbuhkita.app.R
import com.tumbuhkita.app.databinding.ActivitySplashBinding
import com.tumbuhkita.app.ui.auth.LoginActivity
import com.tumbuhkita.app.ui.home.HomeActivity
import com.tumbuhkita.app.viewmodel.AuthViewModel

@SuppressLint("CustomSplashScreen")
class SplashActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySplashBinding
    private val authViewModel: AuthViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // FULLSCREEN
        window.decorView.systemUiVisibility =
            View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_LAYOUT_STABLE

        binding = ActivitySplashBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // ===================== ANIMASI =====================
        val logoAnim = AnimationUtils.loadAnimation(this, R.anim.wipe_in_up)

        val textAnim = AnimationUtils.loadAnimation(this, R.anim.fade_in).apply {
            startOffset = 300
        }

        val taglineAnim = AnimationUtils.loadAnimation(this, R.anim.fade_in).apply {
            startOffset = 600
        }

        binding.logoView.startAnimation(logoAnim)
        binding.logoViewText.startAnimation(textAnim)
        binding.taglineView.startAnimation(taglineAnim)

        // ===================== PINDAH HALAMAN =====================
        Handler(Looper.getMainLooper()).postDelayed({

            val destination = if (authViewModel.isLoggedIn())
                HomeActivity::class.java
            else
                LoginActivity::class.java

            startActivity(Intent(this, destination))

            // Animasi transisi antar activity
            overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)

            finish()

        }, 1800)
    }
}