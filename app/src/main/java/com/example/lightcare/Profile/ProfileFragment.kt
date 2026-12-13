package com.example.lightcare.Profile

import android.app.AlertDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.lightcare.LoginActivity
import com.example.lightcare.R

class ProfileFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_profile,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val sharedPref = requireContext()
            .getSharedPreferences("user_pref", Context.MODE_PRIVATE)

        val username = sharedPref.getString(
            "username",
            "Pengguna CityCare"
        )

        view.findViewById<TextView?>(R.id.txtProfileName)
            ?.text = username

        view.findViewById<View?>(R.id.btnNotification)
            ?.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Notifikasi CityCare")
                    .setMessage("Belum ada notifikasi baru.")
                    .setPositiveButton("OK", null)
                    .show()
            }

        view.findViewById<View?>(R.id.menuAccount)
            ?.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Informasi Akun")
                    .setMessage("Nama pengguna: ${username ?: "Pengguna CityCare"}")
                    .setPositiveButton("OK", null)
                    .show()
            }

        view.findViewById<View?>(R.id.menuGuide)
            ?.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Panduan CityCare")
                    .setMessage(
                        "Gunakan menu Laporan untuk melihat laporan fasilitas umum (PJU, Jalan Berlubang, Rambu, Drainase), " +
                                "dan menu Statistik untuk melihat ringkasan pengaduan kota."
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }

        view.findViewById<View?>(R.id.menuHelp)
            ?.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Bantuan CityCare")
                    .setMessage(
                        "Jika menemukan kerusakan fasilitas umum bermasalah, " +
                                "gunakan fitur pelaporan pada halaman utama."
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }

        view.findViewById<View?>(R.id.menuAbout)
            ?.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Tentang CityCare")
                    .setMessage(
                        "CityCare adalah aplikasi civic utility modern berbasis Android " +
                                "untuk melapor, memantau, dan mengelola perbaikan fasilitas publik di Kota Pekanbaru."
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }

        view.findViewById<View?>(R.id.btnLogout)
            ?.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Logout CityCare")
                    .setMessage("Yakin ingin keluar dari akun?")
                    .setNegativeButton("Batal", null)
                    .setPositiveButton("Logout") { _, _ ->
                        sharedPref.edit()
                            .clear()
                            .apply()

                        val intent = Intent(
                            requireContext(),
                            LoginActivity::class.java
                        ).apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK or
                                    Intent.FLAG_ACTIVITY_CLEAR_TASK
                        }

                        startActivity(intent)
                    }
                    .show()
            }
    }
}
