package com.example.lightcare

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import org.json.JSONArray
import org.json.JSONObject

class BuatLaporanActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buat_laporan)

        val lvKategori = findViewById<ListView>(R.id.lvKategori)
        val etLokasi = findViewById<EditText>(R.id.etLokasi)
        val etDeskripsi = findViewById<EditText>(R.id.etDeskripsi)
        val btnSimpan = findViewById<Button>(R.id.btnSimpanLaporan)
        val btnKembali = findViewById<Button>(R.id.btnKembali)

        // ListView + ArrayAdapter untuk memilih kategori laporan
        val kategori = listOf(
            "Lampu Tidak Tersedia",
            "Lampu Jalan Rusak",
            "Penerangan Kurang"
        )

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_list_item_single_choice,
            kategori
        )

        lvKategori.adapter = adapter
        lvKategori.setItemChecked(0, true)

        // Kembali ke halaman sebelumnya
        btnKembali.setOnClickListener {
            finish()
        }

        // Simpan laporan
        btnSimpan.setOnClickListener {
            val lokasi = etLokasi.text.toString().trim()
            val deskripsi = etDeskripsi.text.toString().trim()

            if (lokasi.isEmpty() || deskripsi.isEmpty()) {
                Toast.makeText(
                    this,
                    "Lokasi dan deskripsi wajib diisi.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val selectedPosition = lvKategori.checkedItemPosition

            if (selectedPosition == ListView.INVALID_POSITION) {
                Toast.makeText(
                    this,
                    "Pilih kategori laporan terlebih dahulu.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val kategoriTerpilih = kategori[selectedPosition]

            val prefs = getSharedPreferences(
                "lightcare_reports",
                MODE_PRIVATE
            )

            val reports = try {
                JSONArray(prefs.getString("reports", "[]"))
            } catch (_: Exception) {
                JSONArray()
            }

            val report = JSONObject().apply {
                put("title", kategoriTerpilih)
                put("location", lokasi)
                put("description", deskripsi)
                put("status", "Diproses")
                put("timestamp", System.currentTimeMillis())
            }

            reports.put(report)

            prefs.edit()
                .putString("reports", reports.toString())
                .apply()

            Toast.makeText(
                this,
                "Laporan berhasil disimpan!",
                Toast.LENGTH_SHORT
            ).show()

            finish()
        }
    }
}
