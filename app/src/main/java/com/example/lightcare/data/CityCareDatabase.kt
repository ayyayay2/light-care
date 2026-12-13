package com.example.lightcare.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.lightcare.data.dao.LaporanDao
import com.example.lightcare.data.entity.LaporanEntity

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
                .build().also {
                    INSTANCE = it
                }
            }
    }
}
