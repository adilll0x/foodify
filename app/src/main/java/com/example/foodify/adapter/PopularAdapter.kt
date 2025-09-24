package com.example.foodify.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.foodify.DetailsActivity
import com.example.foodify.R
import com.example.foodify.databinding.PopulerListBinding
import com.example.foodify.model.MenuItem
import com.example.foodify.model.Popular
import com.example.foodify.utils.addToCart

class PopularAdapter(
    private val items: List<Popular>,
    private val context: Context
) : RecyclerView.Adapter<PopularAdapter.PopularViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): PopularViewHolder {
        val binding = PopulerListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return PopularViewHolder(binding)
    }

    override fun onBindViewHolder(holder: PopularViewHolder, position: Int) {
        val item = items[position]
        holder.bind(item)

        // Open details with name, image, price
        holder.itemView.setOnClickListener {
            val intent = Intent(context, DetailsActivity::class.java).apply {
                putExtra("menuItemName", item.name)
                putExtra("menuItemImage", item.imageUrl)
                putExtra("menuItemPrice", item.price)
            }
            context.startActivity(intent)
        }

        // Add to cart button
        holder.binding.populerAddtocartBtn.setOnClickListener {
            val cartItem = MenuItem(
                name = item.name,
                price = item.price,
                imageUrl = item.imageUrl ?: "",
                quantity = 1
            )
            addToCart(cartItem, context)
        }
    }

    override fun getItemCount(): Int = items.size

    class PopularViewHolder(val binding: PopulerListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: Popular) {
            binding.popularItemName.text = item.name
            binding.populerItemAmount.text = item.price

            Glide.with(binding.populerImage.context)
                .load(item.imageUrl ?: "")
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_error)
                .into(binding.populerImage)
        }
    }
}