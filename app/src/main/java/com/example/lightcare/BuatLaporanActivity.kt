package com.example.lightcare

import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.example.lightcare.data.CityCareDatabase
import com.example.lightcare.data.entity.LaporanEntity
import com.google.android.material.button.MaterialButton
import kotlinx.coroutines.launch

class BuatLaporanActivity : AppCompatActivity() {

    private var selectedFotoUri: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_buat_laporan)

        val spKategori = findViewById<Spinner>(R.id.spKategori)
        val spKondisi = findViewById<Spinner>(R.id.spKondisi)
        val spTingkat = findViewById<Spinner>(R.id.spTingkat)
        val etIdAset = findViewById<EditText>(R.id.etIdAset)
        val etLokasi = findViewById<EditText>(R.id.etLokasi)
        val etDeskripsi = findViewById<EditText>(R.id.etDeskripsi)
        val imgPreviewFoto = findViewById<ImageView>(R.id.imgPreviewFoto)
        val btnPilihFoto = findViewById<MaterialButton>(R.id.btnPilihFoto)
        val btnSimpan = findViewById<Button>(R.id.btnSimpanLaporan)
        val btnKembali = findViewById<Button>(R.id.btnKembali)

        val selectImageLauncher = registerForActivityResult(
            ActivityResultContracts.GetContent()
        ) { uri: Uri? ->
            if (uri != null) {
                selectedFotoUri = uri.toString()
                imgPreviewFoto.setImageURI(uri)
                imgPreviewFoto.visibility = View.VISIBLE
                btnPilihFoto.text = "✓ Foto Terpilih (Ganti)"
            }
        }

        btnPilihFoto.setOnClickListener {
            selectImageLauncher.launch("image/*")
        }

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

        val adapterKategori = ArrayAdapter(this, R.layout.spinner_item, daftarKategori).apply {
            setDropDownViewResource(R.layout.spinner_dropdown_item)
        }
        spKategori.adapter = adapterKategori

        val adapterKondisi = ArrayAdapter(this, R.layout.spinner_item, daftarKondisi).apply {
            setDropDownViewResource(R.layout.spinner_dropdown_item)
        }
        spKondisi.adapter = adapterKondisi

        val adapterTingkat = ArrayAdapter(this, R.layout.spinner_item, daftarTingkat).apply {
            setDropDownViewResource(R.layout.spinner_dropdown_item)
        }
        spTingkat.adapter = adapterTingkat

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
                status = "Perlu Ditangani",
                fotoUri = selectedFotoUri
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
