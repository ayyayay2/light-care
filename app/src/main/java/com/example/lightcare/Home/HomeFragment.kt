package com.example.lightcare.Home

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import com.example.lightcare.LoginActivity
import com.example.lightcare.R

class HomeFragment : Fragment(R.layout.fragment_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Tombol Logout
        val btnLogout = view.findViewById<ImageButton>(R.id.btnLogout)

        btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Logout")
                .setMessage("Yakin ingin keluar dari akun?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Ya, Logout") { _, _ ->

                    val sharedPref = requireActivity()
                        .getSharedPreferences("user_pref", android.content.Context.MODE_PRIVATE)

                    sharedPref.edit().clear().apply()

                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)
                }
                .show()
        }

        // Tombol Notifikasi
        val btnNotification =
            view.findViewById<ImageButton>(R.id.btnNotification)

        btnNotification.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Notifikasi")
                .setMessage("Belum ada notifikasi baru.")
                .setPositiveButton("OK", null)
                .show()
        }
    }
}
