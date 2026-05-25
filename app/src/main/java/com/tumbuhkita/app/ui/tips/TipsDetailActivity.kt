package com.tumbuhkita.app.ui.tips

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.google.firebase.firestore.FirebaseFirestore
import com.tumbuhkita.app.data.model.Tips
import com.tumbuhkita.app.databinding.ActivityTipsDetailBinding
import com.tumbuhkita.app.utils.Constants
import com.tumbuhkita.app.utils.hide
import com.tumbuhkita.app.utils.show
import com.tumbuhkita.app.utils.showToast

class TipsDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityTipsDetailBinding
    private val firestore = FirebaseFirestore.getInstance()
    private var tipsData: Tips? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTipsDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val tipsId = intent.getStringExtra(Constants.EXTRA_TIPS_ID) ?: ""

        // ── Toolbar ──
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Tips Bunda"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        // ── Load Data ──
        loadTipsDetail(tipsId)

        // ── Ads ──
        setupAdMobBanner()

        // ── Download PDF ──
        binding.btnDownloadPdf.setOnClickListener {
            val url = tipsData?.pdfUrl
            if (!url.isNullOrEmpty()) {
                startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(url)))
            } else {
                showToast("PDF tidak tersedia untuk tips ini")
            }
        }
    }

    /**
     * Ambil data tips dari Firestore
     */
    private fun loadTipsDetail(tipsId: String) {

        // ✅ Validasi ID dulu
        if (tipsId.isEmpty()) {
            showToast("ID tips tidak ditemukan")
            finish()
            return
        }

        binding.progressBar.show()

        firestore.collection(Constants.COLLECTION_TIPS)
            .document(tipsId)
            .get()
            .addOnSuccessListener { doc ->

                binding.progressBar.hide()

                // ✅ Cek dokumen ada atau tidak
                if (!doc.exists()) {
                    showToast("Tips tidak ditemukan")
                    finish()
                    return@addOnSuccessListener
                }

                tipsData = Tips(
                    id      = doc.id,
                    title   = doc.getString("title")   ?: "",
                    content = doc.getString("content") ?: "",
                    pdfUrl  = doc.getString("pdfUrl")  ?: ""
                )

                // ── Set Judul ──
                binding.tvTitle.text = tipsData!!.title

                // ── Set Konten (anti kosong) ──
                val content = tipsData!!.content
                if (content.isNotEmpty()) {
                    binding.tvContent.text = content
                } else {
                    binding.tvContent.text = "Konten belum tersedia."
                }

                // ── Tombol PDF ──
                if (tipsData!!.pdfUrl.isNotEmpty()) {
                    binding.btnDownloadPdf.show()
                } else {
                    binding.btnDownloadPdf.hide()
                }
            }
            .addOnFailureListener { e ->
                binding.progressBar.hide()
                showToast("Gagal memuat tips: ${e.message}")
            }
    }

    /**
     * Setup AdMob Banner
     */
    private fun setupAdMobBanner() {
        val adView = AdView(this).apply {
            adUnitId = Constants.ADMOB_BANNER_TEST
            setAdSize(AdSize.BANNER)
        }
        binding.adContainer.addView(adView)
        adView.loadAd(AdRequest.Builder().build())
    }
}