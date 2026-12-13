package com.example.lightcare

import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.lightcare.data.CityCareDatabase
import com.example.lightcare.data.entity.LaporanEntity
import kotlinx.coroutines.launch

class BuatLaporanActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buat_laporan)

        val spKategori = findViewById<Spinner>(R.id.spKategori)
        val spKondisi = findViewById<Spinner>(R.id.spKondisi)
        val spTingkat = findViewById<Spinner>(R.id.spTingkat)
        val etIdAset = findViewById<EditText>(R.id.etIdAset)
        val etLokasi = findViewById<EditText>(R.id.etLokasi)
        val etDeskripsi = findViewById<EditText>(R.id.etDeskripsi)
        val btnSimpan = findViewById<Button>(R.id.btnSimpanLaporan)
        val btnKembali = findViewById<Button>(R.id.btnKembali)

        val daftarKategori = listOf(
            "PJU / Lampu Jalan",
            "Jalan Berlubang / Rusak",
            "Rambu Lalu Lintas Padam",
            "Drainase / Cover Selokan",
            "Fasilitas Umum Lainnya"
        )

        val daftarKondisi = listOf(
            "Rusak Berat",
            "Rusak Sedang",
            "Redup / Bermasalah",
            "Hilang / Tidak Tersedia"
        )

        val daftarTingkat = listOf(
            "Tinggi",
            "Sedang",
            "Rendah"
        )

        spKategori.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            daftarKategori
        )

        spKondisi.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            daftarKondisi
        )

        spTingkat.adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_dropdown_item,
            daftarTingkat
        )

        btnKembali.setOnClickListener {
            finish()
        }

        btnSimpan.setOnClickListener {
            val lokasi = etLokasi.text.toString().trim()
            val deskripsi = etDeskripsi.text.toString().trim()
            val idAset = etIdAset.text.toString().trim()

            if (lokasi.isEmpty() || deskripsi.isEmpty()) {
                Toast.makeText(
                    this,
                    "Lokasi dan deskripsi wajib diisi.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            val kategoriTerpilih = spKategori.selectedItem?.toString() ?: "PJU / Lampu Jalan"
            val kondisiTerpilih = spKondisi.selectedItem?.toString() ?: "Rusak Berat"
            val tingkatTerpilih = spTingkat.selectedItem?.toString() ?: "Sedang"

            val idAsetFinal = if (idAset.isNotEmpty()) idAset else "AST-${System.currentTimeMillis() % 10000}"

            val laporan = LaporanEntity(
                namaLaporan = "$kategoriTerpilih di $lokasi",
                kategori = kategoriTerpilih,
                idAset = idAsetFinal,
                lokasi = lokasi,
                kondisi = kondisiTerpilih,
                tingkat = tingkatTerpilih,
                deskripsi = deskripsi,
                status = "Perlu Ditangani"
            )

            val database = CityCareDatabase.getInstance(this)

            lifecycleScope.launch {
                try {
                    database.laporanDao().insert(laporan)

                    Toast.makeText(
                        this@BuatLaporanActivity,
                        "Laporan CityCare berhasil dikirim!",
                        Toast.LENGTH_SHORT
                    ).show()

                    finish()

                } catch (e: Exception) {
                    Toast.makeText(
                        this@BuatLaporanActivity,
                        "Gagal menyimpan laporan: ${e.message}",
                        Toast.LENGTH_LONG
                    ).show()
                }
            }
        }
    }
}
