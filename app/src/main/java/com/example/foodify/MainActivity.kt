package com.example.foodify

import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.updatePadding
import com.example.foodify.Fragment.*
import com.example.foodify.databinding.ActivityMainBinding
import com.google.android.material.bottomnavigation.BottomNavigationView

class MainActivity : AppCompatActivity() {
    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.notificationBtn.setOnClickListener {
            val bottomSheet = Notification_Bottom_Fragment()
            bottomSheet.show(supportFragmentManager, "TAG")
        }

        supportFragmentManager.beginTransaction()
            .replace(R.id.fragmentContainerView, HomeFragment())
            .commit()

        val bottomNav = findViewById<BottomNavigationView>(R.id.bottomNavigationView)
        bottomNav.setOnItemSelectedListener { item ->
            val fragment = when (item.itemId) {
                R.id.homeFragment -> HomeFragment()
                R.id.cartFragment -> CartFragment()
                R.id.searchFragment -> SearchFragment()
                R.id.historyFragment -> HistoryFragment()
                R.id.profileFragment -> ProfileFragment()
                else -> null
            }
            fragment?.let {
                supportFragmentManager.beginTransaction()
                    .replace(R.id.fragmentContainerView, it)
                    .commit()
            }
            true
        }

        ViewCompat.setOnApplyWindowInsetsListener(bottomNav) { view, insets ->
            val navBarHeight = insets.getInsets(WindowInsetsCompat.Type.systemBars()).bottom
            view.updatePadding(bottom = navBarHeight)
            insets
        }

        // ✅ Show Congrats fragment if coming from PayOutActivity
        if (intent.getBooleanExtra("showCongrats", false)) {
            Handler(Looper.getMainLooper()).post {
                val fragment = CongratsBottomFragment()
                fragment.show(supportFragmentManager, "CongratsBottom")
            }
        }
    }
}