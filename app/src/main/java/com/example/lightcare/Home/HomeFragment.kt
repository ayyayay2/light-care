package com.example.lightcare.Home

import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.lightcare.BuatLaporanActivity
import com.example.lightcare.Home.monitoring.MonitoringActivity
import com.example.lightcare.LoginActivity
import com.example.lightcare.R
import com.example.lightcare.Reports.ReportsFragment
import com.example.lightcare.Statistics.StatisticsFragment
import com.example.lightcare.data.CityCareDatabase
import kotlinx.coroutines.launch

class HomeFragment : Fragment(R.layout.fragment_home) {

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val txtUsername = view.findViewById<TextView>(R.id.txtUsername)
        val sharedPref = requireActivity().getSharedPreferences("user_pref", Context.MODE_PRIVATE)
        val username = sharedPref.getString("username", "Pengguna CityCare") ?: "Pengguna CityCare"
        txtUsername.text = "Hello, $username! ✨"

        val btnLogout = view.findViewById<ImageButton>(R.id.btnLogout)
        val btnNotification = view.findViewById<ImageButton>(R.id.btnNotification)

        val txtLampuRusak = view.findViewById<TextView>(R.id.txtLampuRusak)
        val txtJalanBerlubang = view.findViewById<TextView>(R.id.txtJalanBerlubang)
        val txtRambuDrainase = view.findViewById<TextView>(R.id.txtRambuDrainase)
        val txtSelesai = view.findViewById<TextView>(R.id.txtSelesai)

        val btnBuatLaporan = view.findViewById<View>(R.id.btnBuatLaporan)
        val btnGridBuatLaporan = view.findViewById<View>(R.id.btnGridBuatLaporan)
        val btnGridRiwayat = view.findViewById<View>(R.id.btnGridRiwayat)
        val btnGridStatistik = view.findViewById<View>(R.id.btnGridStatistik)
        val btnGridLokasi = view.findViewById<View>(R.id.btnGridLokasi)
        val btnGridInformasi = view.findViewById<View>(R.id.btnGridInformasi)
        val btnGridBantuan = view.findViewById<View>(R.id.btnGridBantuan)
        val btnMonitoring = view.findViewById<View>(R.id.btnMonitoring)
        val txtLihatSemua = view.findViewById<View>(R.id.txtLihatSemua)

        // Count report statistics dynamically from Room DB
        val database = CityCareDatabase.getInstance(requireContext())
        lifecycleScope.launch {
            try {
                val allLaporan = database.laporanDao().getAll()
                var pjuCount = 8
                var jalanCount = 12
                var rambuDrainaseCount = 5
                var selesaiCount = 14

                for (laporan in allLaporan) {
                    if (laporan.status.equals("Selesai", ignoreCase = true)) {
                        selesaiCount++
                    } else {
                        when {
                            laporan.kategori.contains("Jalan", ignoreCase = true) -> jalanCount++
                            laporan.kategori.contains("PJU", ignoreCase = true) || laporan.kategori.contains("Lampu", ignoreCase = true) -> pjuCount++
                            else -> rambuDrainaseCount++
                        }
                    }
                }

                txtLampuRusak.text = pjuCount.toString()
                txtJalanBerlubang.text = jalanCount.toString()
                txtRambuDrainase.text = rambuDrainaseCount.toString()
                txtSelesai.text = selesaiCount.toString()

            } catch (_: Exception) {
            }
        }

        val openBuatLaporan = View.OnClickListener {
            startActivity(Intent(requireContext(), BuatLaporanActivity::class.java))
        }
        btnBuatLaporan.setOnClickListener(openBuatLaporan)
        btnGridBuatLaporan?.setOnClickListener(openBuatLaporan)

        val openRiwayat = View.OnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, ReportsFragment())
                .addToBackStack(null)
                .commit()
        }
        btnGridRiwayat?.setOnClickListener(openRiwayat)
        txtLihatSemua?.setOnClickListener(openRiwayat)

        btnGridStatistik?.setOnClickListener {
            parentFragmentManager.beginTransaction()
                .replace(R.id.fragment_container, StatisticsFragment())
                .addToBackStack(null)
                .commit()
        }

        btnGridLokasi?.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Peta Lokasi CityCare")
                .setMessage("Peta lokasi pemantauan fasilitas umum kota Pekanbaru (PJU, Jalan Berlubang, Rambu, Drainase).")
                .setPositiveButton("OK", null)
                .show()
        }

        btnGridInformasi?.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Informasi Layanan CityCare")
                .setMessage("CityCare adalah platform civic utility modern untuk pengaduan & pemantauan fasilitas infrastruktur kota.")
                .setPositiveButton("Tutup", null)
                .show()
        }

        btnGridBantuan?.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Pusat Bantuan")
                .setMessage("Jika melihat kerusakan fasilitas jalan di Pekanbaru, gunakan menu '+ Buat Laporan' untuk melaporkan secara langsung.")
                .setPositiveButton("OK", null)
                .show()
        }

        btnMonitoring.setOnClickListener {
            startActivity(Intent(requireContext(), MonitoringActivity::class.java))
        }

        btnLogout.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Logout CityCare")
                .setMessage("Apakah Anda yakin ingin keluar dari akun?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Ya, Logout") { _, _ ->
                    sharedPref.edit().clear().apply()
                    val intent = Intent(requireContext(), LoginActivity::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                }
                .show()
        }

        btnNotification.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Notifikasi CityCare")
                .setMessage("Belum ada notifikasi pembaruan penanganan baru.")
                .setPositiveButton("OK", null)
                .show()
        }
    }
}
