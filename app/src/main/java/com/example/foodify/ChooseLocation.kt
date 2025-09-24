package com.example.foodify

import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.foodify.databinding.ActivityChooseLocationBinding

class ChooseLocation : AppCompatActivity() {

    private lateinit var binding: ActivityChooseLocationBinding
    private var isLocationSelected = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityChooseLocationBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val locationList = arrayOf("jaipur", "ajmer", "delhi", "Mumbai", "Banglore", "Hydrabad","chandigarh","kolkata","pune","surat")
        val adapter = ArrayAdapter(this, android.R.layout.simple_list_item_1, locationList)
        val autoCompleteTextView = binding.listoflocation
        autoCompleteTextView.setAdapter(adapter)

        // ✅ Start with empty field (no default value)
        autoCompleteTextView.setText("", false)

        // ✅ Mark as selected only when user picks from dropdown
        autoCompleteTextView.setOnItemClickListener { _, _, _, _ ->
            isLocationSelected = true
        }

        // 👇 click karte hi list khule
        binding.listoflocation.setOnClickListener {
            binding.listoflocation.showDropDown()
        }

        // 👇 arrow icon pe click karte hi bhi list khule
        binding.TextinputLayout.setEndIconOnClickListener {
            binding.listoflocation.showDropDown()
        }

        // ✅ Next button click
        binding.locationNextbtn.setOnClickListener {
            val selectedLocation = binding.listoflocation.text.toString().trim()

            if (!isLocationSelected || selectedLocation.isEmpty()) {
                Toast.makeText(this, "Please select a location", Toast.LENGTH_SHORT).show()
            } else {
                startActivity(Intent(this, MainActivity::class.java))
                finish()
            }
        }

        // Insets
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }
}