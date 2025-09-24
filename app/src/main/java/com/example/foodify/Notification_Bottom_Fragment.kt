package com.example.foodify

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.foodify.adapter.NotificationAdapter
import com.example.foodify.databinding.FragmentNotificationBottomBinding
import com.example.foodify.model.NotificationModel
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.firebase.database.FirebaseDatabase

class Notification_Bottom_Fragment : BottomSheetDialogFragment() {
    private lateinit var binding: FragmentNotificationBottomBinding

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        binding = FragmentNotificationBottomBinding.inflate(inflater, container, false)

        binding.notificationBackBtn.setOnClickListener {
            dismiss()
        }

        val ref = FirebaseDatabase.getInstance().getReference("globalNotifications")

        ref.get().addOnSuccessListener { snapshot ->
            val list = mutableListOf<NotificationModel>()
            for (child in snapshot.children) {
                val item = child.getValue(NotificationModel::class.java)
                if (item != null) list.add(item)
            }

            if (isAdded) { // ✅ Prevent crash if fragment is detached
                val adapter = NotificationAdapter(list)
                binding.NotificationRecyclerView.layoutManager = LinearLayoutManager(requireContext())
                binding.NotificationRecyclerView.adapter = adapter
            }
        }

        return binding.root
    }
}