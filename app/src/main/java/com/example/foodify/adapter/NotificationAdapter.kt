package com.example.foodify.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.foodify.R
import com.example.foodify.databinding.NotificationListBinding
import com.example.foodify.model.NotificationModel

class NotificationAdapter(private val list: List<NotificationModel>) :
    RecyclerView.Adapter<NotificationAdapter.NotificationViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): NotificationViewHolder {
        val binding = NotificationListBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return NotificationViewHolder(binding)
    }

    override fun onBindViewHolder(holder: NotificationViewHolder, position: Int) {
        holder.bind(list[position])
    }

    override fun getItemCount(): Int = list.size

    inner class NotificationViewHolder(private val binding: NotificationListBinding) :
        RecyclerView.ViewHolder(binding.root) {

        fun bind(item: NotificationModel) {
            binding.notificationListTextview.text = item.message
            Glide.with(binding.root.context)
                .load(item.iconUrl)
                .placeholder(R.drawable.ic_error) // fallback icon
                .into(binding.notificationListImage)
        }
    }
}