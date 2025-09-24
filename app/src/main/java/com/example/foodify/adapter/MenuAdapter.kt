package com.example.foodify.adapter

import android.content.Context
import android.content.Intent
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.foodify.DetailsActivity
import com.example.foodify.R
import com.example.foodify.databinding.MenuListBinding
import com.example.foodify.model.MenuItem
import com.example.foodify.utils.addToCart

class MenuAdapter(
    private val menuItems: List<MenuItem>,
    private val context: Context
) : RecyclerView.Adapter<MenuAdapter.MenuViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MenuViewHolder {
        val binding = MenuListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return MenuViewHolder(binding)
    }

    override fun onBindViewHolder(holder: MenuViewHolder, position: Int) {
        holder.bind(menuItems[position])
    }

    override fun getItemCount(): Int = menuItems.size

    inner class MenuViewHolder(private val binding: MenuListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: MenuItem) {
            binding.menuItemName.text = item.name
            binding.menuItemAmount.text = item.price

            // ✅ Glide context fix: use binding.root.context instead of global context
            Glide.with(binding.root.context)
                .load(item.imageUrl)
                .placeholder(R.drawable.ic_placeholder)
                .error(R.drawable.ic_error)
                .into(binding.menuItemImage)

            // Open Details screen
            binding.root.setOnClickListener {
                val intent = Intent(context, DetailsActivity::class.java).apply {
                    putExtra("menuItemName", item.name)
                    putExtra("menuItemImage", item.imageUrl)
                    putExtra("menuItemPrice", item.price)
                }
                context.startActivity(intent)
            }

            // Add to Cart
            binding.menuAddtocartBtn.isClickable = true
            binding.menuAddtocartBtn.isFocusable = true
            binding.menuAddtocartBtn.setOnClickListener {
                addToCart(item.copy(quantity = 1), context)
            }
        }
    }
}