package com.example.foodify.Fragment

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import com.denzcoskun.imageslider.constants.ScaleTypes
import com.denzcoskun.imageslider.models.SlideModel
import com.example.foodify.MenuBottomSheetFragment
import com.example.foodify.R
import com.example.foodify.adapter.PopularAdapter
import com.example.foodify.databinding.FragmentHomeBinding
import com.example.foodify.model.Popular
import com.google.firebase.database.*

class HomeFragment : Fragment() {
    private lateinit var binding: FragmentHomeBinding
    private lateinit var popularAdapter: PopularAdapter
    private val popularList = ArrayList<Popular>()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentHomeBinding.inflate(inflater, container, false)

        binding.homeMenuBtn.setOnClickListener {
            val bottomSheetDialog = MenuBottomSheetFragment()
            bottomSheetDialog.show(parentFragmentManager, "Test")
        }

        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 🔹 Image Slider Setup
        val imageList = ArrayList<SlideModel>()
        imageList.add(SlideModel(R.drawable.banner1, ScaleTypes.FIT))
        imageList.add(SlideModel(R.drawable.banner2, ScaleTypes.FIT))
        imageList.add(SlideModel(R.drawable.banner3, ScaleTypes.FIT))
        binding.imageSlider.setImageList(imageList, ScaleTypes.FIT)

        // 🔹 RecyclerView Setup
        binding.PopularRecycle.layoutManager = LinearLayoutManager(requireContext())
        popularAdapter = PopularAdapter(popularList, requireContext())
        binding.PopularRecycle.adapter = popularAdapter

        // 🔹 Realtime Database Reference
        val databaseRef = FirebaseDatabase.getInstance().getReference("popular")

        databaseRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                popularList.clear()
                for (data in snapshot.children) {
                    val item = data.getValue(Popular::class.java)
                    if (item != null) {
                        popularList.add(item)
                    }
                }
                popularAdapter.notifyDataSetChanged()
            }

            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(requireContext(), "Failed: ${error.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }
}