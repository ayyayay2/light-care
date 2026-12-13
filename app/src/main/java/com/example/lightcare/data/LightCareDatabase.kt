package com.example.lightcare.data

import android.content.Context

object LightCareDatabase {
    fun getInstance(context: Context): CityCareDatabase {
        return CityCareDatabase.getInstance(context)
    }
}
