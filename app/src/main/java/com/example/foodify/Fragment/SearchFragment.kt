package com.example.foodify.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.widget.SearchView
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.foodify.adapter.MenuAdapter
import com.example.foodify.databinding.FragmentSearchBinding
import com.example.foodify.model.MenuItem
import com.google.firebase.database.*

class SearchFragment : Fragment() {

    private lateinit var binding: FragmentSearchBinding
    private val allMenuItems = mutableListOf<MenuItem>()
    private val filteredMenuItems = mutableListOf<MenuItem>()
    private lateinit var adapter: MenuAdapter

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentSearchBinding.inflate(inflater, container, false)

        adapter = MenuAdapter(filteredMenuItems, requireContext())
        binding.menuRecyclerView.layoutManager = LinearLayoutManager(requireContext())
        binding.menuRecyclerView.adapter = adapter

        loadMenuFromFirebase()
        setupSearchView()

        return binding.root
    }

    private fun loadMenuFromFirebase() {
        val menuRef = FirebaseDatabase.getInstance().getReference("menu")

        menuRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                allMenuItems.clear()
                filteredMenuItems.clear()

                for (itemSnap in snapshot.children) {
                    val item = itemSnap.getValue(MenuItem::class.java)
                    if (item != null) {
                        allMenuItems.add(item)
                    }
                }

                filteredMenuItems.addAll(allMenuItems)
                adapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Failed to load menu", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                val searchText = newText?.lowercase()?.trim() ?: ""
                filteredMenuItems.clear()

                if (searchText.isEmpty()) {
                    filteredMenuItems.addAll(allMenuItems)
                } else {
                    for (item in allMenuItems) {
                        if (item.name.lowercase().contains(searchText)) {
                            filteredMenuItems.add(item)
                        }
                    }
                }

                adapter.notifyDataSetChanged()
                return true
            }
        })
    }
}