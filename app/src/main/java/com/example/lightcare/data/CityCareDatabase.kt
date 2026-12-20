package com.example.lightcare.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.lightcare.data.dao.LaporanDao
import com.example.lightcare.data.entity.LaporanEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(
    entities = [LaporanEntity::class],
    version = 2,
    exportSchema = false
)
abstract class CityCareDatabase : RoomDatabase() {

    abstract fun laporanDao(): LaporanDao

    companion object {
        @Volatile
        private var INSTANCE: CityCareDatabase? = null

        fun getInstance(context: Context): CityCareDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    CityCareDatabase::class.java,
                    "citycare_database"
                )
                .fallbackToDestructiveMigration()
                .addCallback(object : Callback() {
                    override fun onCreate(db: SupportSQLiteDatabase) {
                        super.onCreate(db)
                        INSTANCE?.let { database ->
                            CoroutineScope(Dispatchers.IO).launch {
                                populateInitialData(database.laporanDao())
                            }
                        }
                    }
                })
                .build().also {
                    INSTANCE = it
                }
            }

        private suspend fun populateInitialData(dao: LaporanDao) {
            val sampleData = listOf(
                LaporanEntity(
                    namaLaporan = "Jalan Berlubang Parah",
                    kategori = "Jalan Berlubang / Rusak",
                    idAset = "JL-PANAM-01",
                    lokasi = "Jl. HR Soebrantas, Panam",
                    kondisi = "Rusak Berat",
                    tingkat = "Tinggi",
                    deskripsi = "Lubang menganga di lajur kiri membahayakan pengendara motor.",
                    status = "Perlu Ditangani"
                ),
                LaporanEntity(
                    namaLaporan = "Lampu PJU Padam 3 Titik",
                    kategori = "PJU / Lampu Jalan",
                    idAset = "PJU-UMB-12",
                    lokasi = "Jl. Umban Sari, Rumbai",
                    kondisi = "Redup / Bermasalah",
                    tingkat = "Sedang",
                    deskripsi = "Lampu penerangan mati total dari persimpangan hingga kampus.",
                    status = "Dalam Pengerjaan"
                ),
                LaporanEntity(
                    namaLaporan = "Traffic Light Matilampu",
                    kategori = "Rambu Lalu Lintas Padam",
                    idAset = "TL-SKA-04",
                    lokasi = "Jl. Soekarno Hatta",
                    kondisi = "Rusak Berat",
                    tingkat = "Tinggi",
                    deskripsi = "Lampu merah padam menyebabkan kemacetan dan bahaya tabrakan.",
                    status = "Perlu Ditangani"
                ),
                LaporanEntity(
                    namaLaporan = "Cover Drainase Hilang",
                    kategori = "Drainase / Cover Selokan",
                    idAset = "DRN-ARF-09",
                    lokasi = "Jl. Arifin Ahmad",
                    kondisi = "Hilang / Tidak Tersedia",
                    tingkat = "Tinggi",
                    deskripsi = "Penutup drainase terbuka di trotoar pejalan kaki.",
                    status = "Selesai",
                    catatanPetugas = "Sudah dipasang plat penutup baja baru oleh petugas teknis."
                )
            )

            for (laporan in sampleData) {
                dao.insert(laporan)
            }
        }
    }
}
