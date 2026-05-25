package com.tumbuhkita.app.ui.menu

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.tumbuhkita.app.R
import com.tumbuhkita.app.databinding.ActivityMenuDetailBinding

class MenuDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMenuDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMenuDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val title       = intent.getStringExtra("menuTitle")       ?: ""
        val image       = intent.getStringExtra("menuImage")       ?: ""
        val description = intent.getStringExtra("menuDescription") ?: ""
        val nutrition   = intent.getStringExtra("menuNutrition")   ?: ""
        val recipe      = intent.getStringExtra("menuRecipe")      ?: ""
        val steps       = intent.getStringExtra("menuSteps")       ?: ""

        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = title
        supportActionBar?.setDisplayHomeAsUpEnabled(true)
        binding.toolbar.setNavigationOnClickListener { finish() }

        Glide.with(this).load(image)
            .placeholder(R.drawable.placeholder_food)
            .centerCrop()
            .into(binding.ivMenuImage)

        binding.tvDescription.text = description
        binding.tvNutrition.text   = nutrition
        binding.tvRecipe.text      = recipe
        binding.tvSteps.text       = steps
    }
}