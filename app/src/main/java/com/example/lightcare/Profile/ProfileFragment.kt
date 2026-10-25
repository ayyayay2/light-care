package com.example.lightcare.Profile

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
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

        // Tampilkan nama pengguna yang tersimpan
        val sharedPref = requireContext()
            .getSharedPreferences("user_pref", android.content.Context.MODE_PRIVATE)

        val username = sharedPref.getString(
            "username",
            "Pengguna LightCare"
        )

        view.findViewById<TextView?>(R.id.txtProfileName)
            ?.text = username

        // Notifikasi
        view.findViewById<View?>(R.id.btnNotification)
            ?.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Notifikasi")
                    .setMessage("Belum ada notifikasi baru.")
                    .setPositiveButton("OK", null)
                    .show()
            }

        // Informasi akun
        view.findViewById<View?>(R.id.menuAccount)
            ?.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Informasi Akun")
                    .setMessage("Nama pengguna: ${username ?: "Pengguna LightCare"}")
                    .setPositiveButton("OK", null)
                    .show()
            }

        // Panduan penggunaan
        view.findViewById<View?>(R.id.menuGuide)
            ?.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Panduan LightCare")
                    .setMessage(
                        "Gunakan menu Laporan untuk melihat laporan lampu jalan, " +
                                "dan menu Statistik untuk melihat ringkasan laporan."
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }

        // Bantuan
        view.findViewById<View?>(R.id.menuHelp)
            ?.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Bantuan")
                    .setMessage(
                        "Jika menemukan lampu jalan bermasalah, " +
                                "gunakan fitur laporan pada halaman Home."
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }

        // Tentang aplikasi
        view.findViewById<View?>(R.id.menuAbout)
            ?.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Tentang LightCare")
                    .setMessage(
                        "LightCare membantu pengguna memantau " +
                                "dan melaporkan kondisi lampu jalan."
                    )
                    .setPositiveButton("OK", null)
                    .show()
            }

        // Logout
        view.findViewById<View?>(R.id.btnLogout)
            ?.setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Logout")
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
