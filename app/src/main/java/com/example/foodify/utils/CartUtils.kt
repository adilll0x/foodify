package com.example.foodify.utils

import android.content.Context
import android.widget.Toast
import com.example.foodify.model.MenuItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

// 🔹 Helper to get current user UID
private fun uid(): String? = FirebaseAuth.getInstance().currentUser?.uid

// 🔹 Add to Cart (normal flow — increments if already exists)
fun addToCart(item: MenuItem, context: Context) {
    val userId = uid() ?: run {
        Toast.makeText(context, "Please login first", Toast.LENGTH_SHORT).show()
        return
    }
    val cartRef = FirebaseDatabase.getInstance().getReference("cart").child(userId)

    cartRef.child(item.name).get().addOnSuccessListener { snap ->
        val currentQty = snap.child("quantity").getValue(Int::class.java) ?: 0
        val newQty = if (currentQty > 0) currentQty + 1 else (if (item.quantity > 0) item.quantity else 1)

        val cartItem = mapOf(
            "name" to item.name,
            "price" to item.price,
            "imageUrl" to item.imageUrl,
            "quantity" to newQty
        )

        cartRef.child(item.name).setValue(cartItem)
            .addOnSuccessListener {
                Toast.makeText(context, "${item.name} added to cart", Toast.LENGTH_SHORT).show()
            }
            .addOnFailureListener { e ->
                Toast.makeText(context, "Add failed: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }
}

// 🔹 Add to Cart (Buy Again flow — always quantity = 1)
fun addToCartFromHistory(item: MenuItem, context: Context) {
    val userId = uid() ?: run {
        Toast.makeText(context, "Please login first", Toast.LENGTH_SHORT).show()
        return
    }
    val cartRef = FirebaseDatabase.getInstance().getReference("cart").child(userId)

    val newItem = item.copy(quantity = 1)

    cartRef.child(item.name).setValue(newItem)
        .addOnSuccessListener {
            Toast.makeText(context, "${item.name} added to cart", Toast.LENGTH_SHORT).show()
        }
        .addOnFailureListener {
            Toast.makeText(context, "Failed to add to cart", Toast.LENGTH_SHORT).show()
        }
}

// 🔹 Update quantity manually
fun updateCartQuantity(itemName: String, newQty: Int, context: Context) {
    val userId = uid() ?: return
    val cartRef = FirebaseDatabase.getInstance().getReference("cart").child(userId)

    if (newQty <= 0) {
        removeFromCart(itemName, context)
        return
    }

    cartRef.child(itemName).child("quantity").setValue(newQty)
        .addOnFailureListener {
            Toast.makeText(context, "Failed to update qty", Toast.LENGTH_SHORT).show()
        }
}

// 🔹 Remove item from cart
fun removeFromCart(itemName: String, context: Context) {
    val userId = uid() ?: return
    val cartRef = FirebaseDatabase.getInstance().getReference("cart").child(userId)

    cartRef.child(itemName).removeValue()
        .addOnFailureListener {
            Toast.makeText(context, "Failed to remove item", Toast.LENGTH_SHORT).show()
        }
}