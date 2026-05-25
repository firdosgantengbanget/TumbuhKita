package com.tumbuhkita.app.ui.home

import android.content.Intent
import android.graphics.Bitmap
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.AdSize
import com.google.android.gms.ads.AdView
import com.tumbuhkita.app.data.adapter.TipsAdapter
import com.tumbuhkita.app.data.model.Tips
import com.tumbuhkita.app.databinding.ActivityHomeBinding
import com.tumbuhkita.app.ui.child.ChildListActivity
import com.tumbuhkita.app.ui.menu.MenuActivity
import com.tumbuhkita.app.ui.profile.ProfileActivity
import com.tumbuhkita.app.ui.tips.TipsDetailActivity
import com.tumbuhkita.app.utils.Constants
import com.tumbuhkita.app.utils.ImageUtils
import com.tumbuhkita.app.utils.showToast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeActivity : AppCompatActivity() {

    private lateinit var binding: ActivityHomeBinding
    private val auth      = FirebaseAuth.getInstance()
    private val firestore = FirebaseFirestore.getInstance()
    private lateinit var tipsAdapter: TipsAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupMenuCards()
        setupTipsRecyclerView()
        loadTips()
        setupAdMobBanner()
    }

    // ✅ onResume dipanggil setiap kali kembali ke HomeActivity
    // Ini memastikan foto & nama selalu update setelah dari ProfileActivity
    override fun onResume() {
        super.onResume()
        loadUserProfile() // Reload setiap kali halaman ini aktif
    }

    /**
     * Ambil nama + foto Base64 dari Firestore, tampilkan di header
     */
    private fun loadUserProfile() {
        val uid = auth.currentUser?.uid ?: return

        firestore.collection(Constants.COLLECTION_USERS)
            .document(uid)
            .get()
            .addOnSuccessListener { doc ->
                if (isDestroyed) return@addOnSuccessListener

                val name   = doc.getString("name")        ?: "Bunda"
                val base64 = doc.getString("photoBase64") ?: ""

                // Update teks sapaan
                binding.tvGreeting.text = "Halo Ibu, $name"

                // Tampilkan foto dari Base64 di background thread
                if (base64.isNotEmpty()) {
                    CoroutineScope(Dispatchers.IO).launch {
                        val bitmap = ImageUtils.base64ToBitmap(base64)
                        withContext(Dispatchers.Main) {
                            if (!isDestroyed && bitmap != null) {
                                binding.ivProfile.setImageBitmap(bitmap)
                            }
                        }
                    }
                } else {
                    binding.ivProfile.setImageResource(
                        com.tumbuhkita.app.R.drawable.ic_profile_placeholder
                    )
                }
            }
            .addOnFailureListener {
                binding.tvGreeting.text = "Halo Ibu!"
            }

        binding.ivProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun setupMenuCards() {
        binding.cardDataAnak.setOnClickListener {
            startActivity(Intent(this, ChildListActivity::class.java))
        }
        binding.cardIdeMenu.setOnClickListener {
            startActivity(Intent(this, MenuActivity::class.java))
        }
    }

    private fun setupTipsRecyclerView() {
        tipsAdapter = TipsAdapter { tips ->
            startActivity(
                Intent(this, TipsDetailActivity::class.java)
                    .putExtra(Constants.EXTRA_TIPS_ID, tips.id)
            )
        }
        binding.rvTips.apply {
            layoutManager = LinearLayoutManager(this@HomeActivity)
            adapter        = tipsAdapter
            isNestedScrollingEnabled = false
        }
    }

    private fun loadTips() {
        firestore.collection(Constants.COLLECTION_TIPS)
            .get()
            .addOnSuccessListener { docs ->
                val list = docs.map { doc ->
                    Tips(
                        id      = doc.id,
                        title   = doc.getString("title")   ?: "",
                        content = doc.getString("content") ?: "",
                        pdfUrl  = doc.getString("pdfUrl")  ?: ""
                    )
                }
                tipsAdapter.submitList(list.shuffled())
            }
            .addOnFailureListener { showToast("Gagal memuat tips") }
    }

    private fun setupAdMobBanner() {
        val adView = AdView(this).apply {
            adUnitId = Constants.ADMOB_BANNER_TEST
            setAdSize(AdSize.BANNER)
        }
        binding.adContainer.addView(adView)
        adView.loadAd(AdRequest.Builder().build())
    }
}