package com.example.lightcare.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "laporan")
data class LaporanEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val namaLaporan: String,

    val kategori: String = "PJU / Lampu Jalan",

    val idAset: String = "",

    val lokasi: String,

    val kondisi: String = "Rusak Berat",

    val tingkat: String = "Sedang",

    val deskripsi: String,

    val status: String = "Perlu Ditangani",

    val fotoUri: String? = null,

    val fotoBuktiUri: String? = null,

    val catatanPetugas: String? = null,

    val createdAt: Long = System.currentTimeMillis()
)
