package com.example.foodify

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.foodify.databinding.ActivitySignupBinding
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class SignupActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySignupBinding
    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()

        binding.signAlreadyBtnn.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }

        binding.signupCreateAccBtn.setOnClickListener {
            val name = binding.signupNameEdit.text.toString().trim()
            val contact = binding.signupEmailEdit.text.toString().trim() // email or phone
            val password = binding.signupPassEdit.text.toString().trim()

            if (name.isEmpty() || contact.isEmpty() || password.isEmpty()) {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val isEmail = isValidEmail(contact)
            val isPhone = isValidPhone(contact)

            if (!isEmail && !isPhone) {
                Toast.makeText(this, "Enter a valid email or 10-digit phone number", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (!isStrongPassword(password)) {
                Toast.makeText(this, "Password must be 8+ chars with uppercase, lowercase, digit & special char", Toast.LENGTH_LONG).show()
                return@setOnClickListener
            }

            val firebaseEmail = if (isEmail) contact else "$contact@foodify.com"

            auth.createUserWithEmailAndPassword(firebaseEmail, password)
                .addOnCompleteListener { task ->
                    if (task.isSuccessful) {
                        val userId = auth.currentUser?.uid ?: return@addOnCompleteListener
                        val userRef = FirebaseDatabase.getInstance().getReference("users").child(userId)
                        val userData = mapOf(
                            "name" to name,
                            "email" to contact // original contact: email or phone
                        )
                        userRef.setValue(userData)
                            .addOnSuccessListener {
                                Toast.makeText(this, "Account Created", Toast.LENGTH_SHORT).show()
                                startActivity(Intent(this, ChooseLocation::class.java))
                                finish()
                            }
                            .addOnFailureListener {
                                Toast.makeText(this, "Data save failed: ${it.message}", Toast.LENGTH_SHORT).show()
                            }
                    } else {
                        Toast.makeText(this, "Error: ${task.exception?.message}", Toast.LENGTH_SHORT).show()
                    }
                }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }
    }

    private fun isValidEmail(email: String): Boolean {
        return android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()
    }

    private fun isValidPhone(phone: String): Boolean {
        return phone.length == 10 && phone.all { it.isDigit() }
    }

    private fun isStrongPassword(password: String): Boolean {
        val hasUppercase = password.any { it.isUpperCase() }
        val hasLowercase = password.any { it.isLowerCase() }
        val hasDigit = password.any { it.isDigit() }
        val hasSpecial = password.any { "!@#\$%^&*()-_=+[{]}|;:'\",<.>/?".contains(it) }
        return password.length >= 8 && hasUppercase && hasLowercase && hasDigit && hasSpecial
    }
}