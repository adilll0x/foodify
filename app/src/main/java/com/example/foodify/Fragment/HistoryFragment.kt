package com.example.foodify.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.bumptech.glide.Glide
import com.example.foodify.adapter.BuyAgainAdapter
import com.example.foodify.databinding.FragmentHistoryBinding
import com.example.foodify.model.OrderItem
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class HistoryFragment : Fragment() {

    private lateinit var binding: FragmentHistoryBinding
    private lateinit var buyAgainAdapter: BuyAgainAdapter
    private val previousItems = mutableListOf<OrderItem>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHistoryBinding.inflate(inflater, container, false)
        setupRecyclerView()
        loadOrderHistory()
        return binding.root
    }

    private fun setupRecyclerView() {
        buyAgainAdapter = BuyAgainAdapter(previousItems, requireContext())
        binding.HistoryRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.HistoryRecyclerView.adapter = buyAgainAdapter
    }

    private fun loadOrderHistory() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val ordersRef = FirebaseDatabase.getInstance().getReference("orders").child(userId)

        ordersRef.orderByChild("timestamp").addListenerForSingleValueEvent(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                previousItems.clear()

                val allOrders = snapshot.children.toList()
                if (allOrders.isNotEmpty()) {
                    val latestOrder = allOrders.last()
                    val itemsSnap = latestOrder.child("items")

                    val recentItem = itemsSnap.children.firstOrNull()?.getValue(OrderItem::class.java)
                    if (recentItem != null) {
                        binding.historyItemName.text = recentItem.name
                        Glide.with(requireContext())
                            .load(recentItem.imageUrl)
                            .into(binding.historyItemImage)
                    }

                    for (orderSnap in allOrders.reversed()) {
                        val items = orderSnap.child("items")
                        for (itemSnap in items.children) {
                            val item = itemSnap.getValue(OrderItem::class.java)
                            if (item != null) {
                                previousItems.add(item)
                            }
                        }
                    }

                    buyAgainAdapter.notifyDataSetChanged()
                }
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Failed to load history", Toast.LENGTH_SHORT).show()
            }
        })
    }
}