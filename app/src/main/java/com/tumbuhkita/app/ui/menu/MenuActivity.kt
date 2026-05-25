package com.tumbuhkita.app.ui.menu

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.gms.ads.*
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import com.google.firebase.firestore.FirebaseFirestore
import com.tumbuhkita.app.data.adapter.MenuAdapter
import com.tumbuhkita.app.data.model.Menu
import com.tumbuhkita.app.databinding.ActivityMenuBinding
import com.tumbuhkita.app.utils.Constants
import com.tumbuhkita.app.utils.hide
import com.tumbuhkita.app.utils.show
import com.tumbuhkita.app.utils.showToast

class MenuActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMenuBinding
    private val firestore = FirebaseFirestore.getInstance()
    private lateinit var menuAdapter: MenuAdapter
    private var interstitialAd: InterstitialAd? = null
    private var currentCategory = Constants.CATEGORY_1_2

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        setupCategoryButtons()
        setupRecyclerView()
        loadInterstitialAd()
        loadMenus(currentCategory)
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = "Ide Menu Bunda"
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun setupCategoryButtons() {
        updateCategoryUI(Constants.CATEGORY_1_2)
        binding.btnCategory1.setOnClickListener { switchCategory(Constants.CATEGORY_1_2) }
        binding.btnCategory2.setOnClickListener { switchCategory(Constants.CATEGORY_3_5) }
    }

    private fun switchCategory(category: String) {
        currentCategory = category
        updateCategoryUI(category)
        loadMenus(category)
    }

    private fun updateCategoryUI(active: String) {
        val activeColor   = android.graphics.Color.parseColor("#4CAF50")
        val inactiveColor = android.graphics.Color.WHITE
        val activeText    = android.graphics.Color.WHITE
        val inactiveText  = android.graphics.Color.parseColor("#4CAF50")

        val (c1Bg, c1Text, c2Bg, c2Text) = if (active == Constants.CATEGORY_1_2)
            listOf(activeColor, activeText, inactiveColor, inactiveText)
        else
            listOf(inactiveColor, inactiveText, activeColor, activeText)

        binding.btnCategory1.backgroundTintList =
            android.content.res.ColorStateList.valueOf(c1Bg as Int)
        binding.btnCategory1.setTextColor(c1Text as Int)
        binding.btnCategory2.backgroundTintList =
            android.content.res.ColorStateList.valueOf(c2Bg as Int)
        binding.btnCategory2.setTextColor(c2Text as Int)
    }

    private fun setupRecyclerView() {
        menuAdapter = MenuAdapter { menu -> showInterstitialThenOpen(menu) }
        binding.rvMenus.apply {
            layoutManager = GridLayoutManager(this@MenuActivity, 2)
            adapter        = menuAdapter
        }
    }

    private fun loadMenus(category: String) {
        binding.progressBar.show()
        firestore.collection(Constants.COLLECTION_MENUS)
            .whereEqualTo("category", category)
            .get()
            .addOnSuccessListener { docs ->
                binding.progressBar.hide()
                menuAdapter.submitList(docs.map { doc ->
                    Menu(
                        id          = doc.id,
                        category    = doc.getString("category")    ?: "",
                        title       = doc.getString("title")       ?: "",
                        image       = doc.getString("image")       ?: "",
                        description = doc.getString("description") ?: "",
                        nutrition   = doc.getString("nutrition")   ?: "",
                        recipe      = doc.getString("recipe")      ?: "",
                        steps       = doc.getString("steps")       ?: ""
                    )
                })
            }
            .addOnFailureListener {
                binding.progressBar.hide()
                showToast("Gagal memuat menu")
            }
    }

    private fun loadInterstitialAd() {
        InterstitialAd.load(
            this, Constants.ADMOB_INTERSTITIAL_TEST,
            AdRequest.Builder().build(),
            object : InterstitialAdLoadCallback() {
                override fun onAdLoaded(ad: InterstitialAd) { interstitialAd = ad }
                override fun onAdFailedToLoad(e: LoadAdError) { interstitialAd = null }
            }
        )
    }

    /** Tampilkan iklan interstitial, lalu buka detail menu */
    private fun showInterstitialThenOpen(menu: Menu) {
        if (interstitialAd != null) {
            interstitialAd!!.fullScreenContentCallback = object : FullScreenContentCallback() {
                override fun onAdDismissedFullScreenContent() {
                    interstitialAd = null
                    openDetail(menu)
                    loadInterstitialAd() // Preload untuk berikutnya
                }
            }
            interstitialAd!!.show(this)
        } else {
            openDetail(menu)
        }
    }

    private fun openDetail(menu: Menu) {
        startActivity(
            Intent(this, MenuDetailActivity::class.java).apply {
                putExtra("menuTitle",       menu.title)
                putExtra("menuImage",       menu.image)
                putExtra("menuDescription", menu.description)
                putExtra("menuNutrition",   menu.nutrition)
                putExtra("menuRecipe",      menu.recipe)
                putExtra("menuSteps",       menu.steps)
            }
        )
    }
}