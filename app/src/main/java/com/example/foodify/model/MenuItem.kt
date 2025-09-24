package com.example.foodify.model

data class MenuItem(
    val name: String = "",
    val price: String = "",
    val imageUrl: String = "",
    var quantity: Int = 1
)