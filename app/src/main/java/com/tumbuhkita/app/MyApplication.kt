package com.tumbuhkita.app

import android.app.Application
import com.google.android.gms.ads.MobileAds

/**
 * MyApplication.kt
 * Kelas ini dijalankan pertama kali saat aplikasi dibuka.
 * Digunakan untuk inisialisasi AdMob.
 */
class MyApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Inisialisasi AdMob — wajib sebelum tampilkan iklan apapun
        MobileAds.initialize(this) {
            // AdMob siap digunakan
        }
    }
}