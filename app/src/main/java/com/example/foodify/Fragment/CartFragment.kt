package com.example.foodify.Fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.foodify.PayOutActivity
import com.example.foodify.adapter.CartAdapter
import com.example.foodify.databinding.FragmentCartBinding
import com.example.foodify.model.MenuItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class CartFragment : Fragment() {

    private lateinit var binding: FragmentCartBinding
    private val cartItems = mutableListOf<MenuItem>()
    private lateinit var adapter: CartAdapter
    private var total = 0

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentCartBinding.inflate(inflater, container, false)

        adapter = CartAdapter(cartItems)

        binding.cartRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.cartRecyclerView.adapter = adapter

        binding.cartProceedBtn.setOnClickListener {
            val intent = Intent(requireContext(), PayOutActivity::class.java)
            startActivity(intent)
        }

        subscribeCart()
        return binding.root
    }

    private fun subscribeCart() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val cartRef = FirebaseDatabase.getInstance().getReference("cart").child(userId)

        cartRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                cartItems.clear()
                total = 0

                for (itemSnap in snapshot.children) {
                    val item = itemSnap.getValue(MenuItem::class.java)
                    if (item != null) {
                        cartItems.add(item)
                        val p = item.price.replace("₹", "").replace(" ", "").toIntOrNull() ?: 0
                        total += p * item.quantity
                    }
                }

                adapter.notifyDataSetChanged()
                binding.totalamount.text = "₹$total"
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Failed to load cart", Toast.LENGTH_SHORT).show()
            }
        })
    }
}