package com.example.foodify.adapter

import android.content.Context
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.foodify.databinding.BuyAgainItemBinding
import com.example.foodify.model.MenuItem
import com.example.foodify.model.OrderItem
import com.example.foodify.utils.addToCart

class BuyAgainAdapter(
    private val items: List<OrderItem>,
    private val context: Context
) : RecyclerView.Adapter<BuyAgainAdapter.BuyAgainViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): BuyAgainViewHolder {
        val binding = BuyAgainItemBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return BuyAgainViewHolder(binding)
    }

    override fun onBindViewHolder(holder: BuyAgainViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class BuyAgainViewHolder(private val binding: BuyAgainItemBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: OrderItem) {
            binding.buyAgainName.text = item.name
            binding.buyAgainPrice.text = item.price
            Glide.with(binding.root.context)
                .load(item.imageUrl)
                .into(binding.buyAgainImage)

            binding.buyAgainBtn.setOnClickListener {
                val cartItem = MenuItem(
                    name = item.name,
                    price = item.price,
                    imageUrl = item.imageUrl,
                    quantity = 1
                )
                addToCart(cartItem, context)
            }
        }
    }
}