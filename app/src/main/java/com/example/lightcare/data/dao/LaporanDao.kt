package com.example.lightcare.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.lightcare.data.entity.LaporanEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface LaporanDao {

    @Query("SELECT * FROM laporan ORDER BY createdAt DESC")
    suspend fun getAll(): List<LaporanEntity>

    @Query("SELECT * FROM laporan ORDER BY createdAt DESC")
    fun getAllFlow(): Flow<List<LaporanEntity>>

    @Query("SELECT * FROM laporan WHERE id = :id LIMIT 1")
    suspend fun getById(id: Int): LaporanEntity?

    @Query("""
        SELECT * FROM laporan 
        WHERE (:kategori = 'Semua' OR kategori = :kategori OR namaLaporan LIKE '%' || :kategori || '%')
        AND (:status = 'Semua' OR status = :status)
        AND (:query = '' OR lokasi LIKE '%' || :query || '%' OR deskripsi LIKE '%' || :query || '%' OR namaLaporan LIKE '%' || :query || '%')
        ORDER BY createdAt DESC
    """)
    suspend fun getFiltered(kategori: String, status: String, query: String): List<LaporanEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(laporan: LaporanEntity)

    @Update
    suspend fun update(laporan: LaporanEntity)

    @Delete
    suspend fun delete(laporan: LaporanEntity)
}
