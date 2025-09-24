package com.example.foodify

import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import com.bumptech.glide.Glide
import com.example.foodify.R
import com.example.foodify.databinding.ActivityDetailsBinding
import com.example.foodify.model.MenuItem
import com.example.foodify.utils.addToCart

class DetailsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityDetailsBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityDetailsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val name = intent.getStringExtra("menuItemName") ?: "Unknown"
        val imageUrl = intent.getStringExtra("menuItemImage") ?: ""
        val price = intent.getStringExtra("menuItemPrice") ?: "₹0"

        binding.detailsFoodname.text = name

        Glide.with(this)
            .load(imageUrl)
            .placeholder(R.drawable.ic_placeholder)
            .error(R.drawable.ic_error)
            .into(binding.detailsFoodimage)

        binding.detailsBackBtn.setOnClickListener { finish() }

        binding.detailsDescription.text = "Lorem ipsum dolor sit amet..."
        binding.detailsIngredients.text = "• Strawberry\n• Cream\n• Wheat"

        binding.detailsAddtocart.setOnClickListener {
            val item = MenuItem(name = name, price = price, imageUrl = imageUrl, quantity = 1)
            addToCart(item, this)
        }
    }
}