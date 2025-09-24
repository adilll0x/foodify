package com.example.foodify.model

data class OrderItem(
    val name: String = "",
    val price: String = "",
    val imageUrl: String = "",
    val quantity: Int = 1
)