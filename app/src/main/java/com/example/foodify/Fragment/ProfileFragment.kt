package com.example.foodify.Fragment

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.widget.AppCompatButton
import androidx.fragment.app.Fragment
import com.example.foodify.LoginActivity
import com.example.foodify.R
import com.google.android.gms.auth.api.signin.GoogleSignInOptions
import com.google.android.gms.auth.api.signin.GoogleSignIn
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.FirebaseDatabase

class ProfileFragment : Fragment() {

    private lateinit var nameEdit: EditText
    private lateinit var addressEdit: EditText
    private lateinit var emailEdit: EditText
    private lateinit var phoneEdit: EditText
    private lateinit var saveBtn: TextView
    private lateinit var logoutBtn: AppCompatButton

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        val view = inflater.inflate(R.layout.fragment_profile, container, false)

        nameEdit = view.findViewById(R.id.profile_name)
        addressEdit = view.findViewById(R.id.profile_address)
        emailEdit = view.findViewById(R.id.profile_email)
        phoneEdit = view.findViewById(R.id.profile_phone)
        saveBtn = view.findViewById(R.id.profile_save_info)
        logoutBtn = view.findViewById(R.id.logout_btn)

        loadProfileInfo()

        saveBtn.setOnClickListener { saveProfileInfo() }
        logoutBtn.setOnClickListener { logoutUser() }

        return view
    }

    private fun loadProfileInfo() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val profileRef = FirebaseDatabase.getInstance().getReference("users").child(userId)

        profileRef.get().addOnSuccessListener { snapshot ->
            val name = snapshot.child("name").getValue(String::class.java) ?: ""
            val address = snapshot.child("address").getValue(String::class.java) ?: ""
            val email = snapshot.child("email").getValue(String::class.java) ?: ""
            val phone = snapshot.child("phone").getValue(String::class.java) ?: ""

            nameEdit.setText(name)
            addressEdit.setText(address)
            emailEdit.setText(email)
            phoneEdit.setText(phone)
        }.addOnFailureListener {
            Toast.makeText(requireContext(), "Failed to load profile", Toast.LENGTH_SHORT).show()
        }
    }

    private fun saveProfileInfo() {
        val userId = FirebaseAuth.getInstance().currentUser?.uid ?: return
        val profileRef = FirebaseDatabase.getInstance().getReference("users").child(userId)

        val name = nameEdit.text.toString().trim()
        val address = addressEdit.text.toString().trim()
        val email = emailEdit.text.toString().trim()
        val phone = phoneEdit.text.toString().trim()

        if (name.isEmpty() || address.isEmpty() || email.isEmpty() || phone.isEmpty()) {
            Toast.makeText(requireContext(), "Please fill all fields", Toast.LENGTH_SHORT).show()
            return
        }

        val profileData = mapOf(
            "name" to name,
            "email" to email,
            "address" to address,
            "phone" to phone
        )

        profileRef.updateChildren(profileData).addOnSuccessListener {
            Toast.makeText(requireContext(), "Profile updated successfully", Toast.LENGTH_SHORT).show()
        }.addOnFailureListener {
            Toast.makeText(requireContext(), "Failed to update profile", Toast.LENGTH_SHORT).show()
        }
    }

    private fun logoutUser() {
        val context = requireContext()


        FirebaseAuth.getInstance().signOut()


        val gso = GoogleSignInOptions.Builder(GoogleSignInOptions.DEFAULT_SIGN_IN)
            .requestIdToken(getString(R.string.default_web_client_id))
            .requestEmail()
            .build()

        val googleSignInClient = GoogleSignIn.getClient(context, gso)
        googleSignInClient.signOut().addOnCompleteListener {
            val intent = Intent(context, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
        }
    }
}