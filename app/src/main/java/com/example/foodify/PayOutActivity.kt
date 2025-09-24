package com.example.foodify

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.foodify.databinding.ActivityPayOutBinding
import com.example.foodify.model.MenuItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class PayOutActivity : AppCompatActivity() {

    private lateinit var binding: ActivityPayOutBinding
    private var totalAmount = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityPayOutBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        binding.payoutBackButton.setOnClickListener { finish() }

        fetchCartTotal()

        binding.placeOrderBtn.setOnClickListener { placeOrder() }
    }

    private fun fetchCartTotal() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val cartRef = FirebaseDatabase.getInstance().getReference("cart").child(userId)

        cartRef.get().addOnSuccessListener { snapshot ->
            totalAmount = 0
            for (itemSnap in snapshot.children) {
                val item = itemSnap.getValue(MenuItem::class.java)
                if (item != null) {
                    val p = item.price.replace("₹", "").replace(" ", "").toIntOrNull() ?: 0
                    totalAmount += p * item.quantity
                }
            }
            binding.totalFinalAmount.text = "₹$totalAmount"
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to fetch total", Toast.LENGTH_SHORT).show()
        }
    }

    private fun placeOrder() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val name = binding.payoutName.text.toString().trim()
        val address = binding.payoutAddress.text.toString().trim()
        val phone = binding.payoutPhone.text.toString().trim()

        if (name.isEmpty() || address.isEmpty() || phone.isEmpty()) {
            Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val cartRef = FirebaseDatabase.getInstance().getReference("cart").child(userId)
        cartRef.get().addOnSuccessListener { snapshot ->
            val itemsList = mutableListOf<Map<String, Any>>()
            totalAmount = 0

            for (itemSnap in snapshot.children) {
                val item = itemSnap.getValue(MenuItem::class.java)
                if (item != null) {
                    val priceInt = item.price.replace("₹", "").replace(" ", "").toIntOrNull() ?: 0
                    totalAmount += priceInt * item.quantity

                    val itemMap = mapOf(
                        "name" to item.name,
                        "price" to item.price,
                        "imageUrl" to item.imageUrl,
                        "quantity" to item.quantity
                    )
                    itemsList.add(itemMap)
                }
            }

            val orderRef = FirebaseDatabase.getInstance().getReference("orders").child(userId)
            val orderId = orderRef.push().key ?: return@addOnSuccessListener

            val orderData = mapOf(
                "orderId" to orderId,
                "name" to name,
                "address" to address,
                "phone" to phone,
                "amount" to "₹$totalAmount",
                "status" to "Pending",
                "timestamp" to System.currentTimeMillis(),
                "items" to itemsList
            )

            orderRef.child(orderId).setValue(orderData).addOnSuccessListener {
                cartRef.removeValue().addOnCompleteListener {
                    val intent = Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                        putExtra("showCongrats", true)
                    }
                    startActivity(intent)
                    finishAffinity()
                }
            }.addOnFailureListener {
                Toast.makeText(this, "Order failed", Toast.LENGTH_SHORT).show()
            }
        }.addOnFailureListener {
            Toast.makeText(this, "Failed to fetch cart", Toast.LENGTH_SHORT).show()
        }
    }
}