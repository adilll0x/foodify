package com.example.foodify.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.foodify.databinding.CartListBinding
import com.example.foodify.model.MenuItem
import com.example.foodify.utils.removeFromCart
import com.example.foodify.utils.updateCartQuantity

class CartAdapter(
    private val items: MutableList<MenuItem>
) : RecyclerView.Adapter<CartAdapter.CartViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): CartViewHolder {
        val binding = CartListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return CartViewHolder(binding)
    }

    override fun onBindViewHolder(holder: CartViewHolder, position: Int) {
        holder.bind(items[position])
    }

    override fun getItemCount(): Int = items.size

    inner class CartViewHolder(private val binding: CartListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MenuItem) {
            binding.cartItemName.text = item.name
            binding.cartItemPrice.text = item.price
            binding.cartItemQuantity.text = item.quantity.toString()

            Glide.with(binding.root.context)
                .load(item.imageUrl)
                .into(binding.cartItemImage)

            binding.cartItemPlus.setOnClickListener {
                val newQty = item.quantity + 1
                updateCartQuantity(item.name, newQty, binding.root.context)
            }

            binding.cartItemMinus.setOnClickListener {
                val newQty = item.quantity - 1
                updateCartQuantity(item.name, newQty, binding.root.context)
            }

            binding.cartItemDelete.setOnClickListener {
                removeFromCart(item.name, binding.root.context)
            }
        }
    }
}