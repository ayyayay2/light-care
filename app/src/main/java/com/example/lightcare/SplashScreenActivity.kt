package com.example.lightcare

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity

class SplashScreenActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)

        // Cek status login yang tersimpan
        val sharedPref = getSharedPreferences(
            "user_pref",
            MODE_PRIVATE
        )

        val isLogin = sharedPref.getBoolean("isLogin", false)

        // Jika sudah login, langsung ke halaman utama
        if (isLogin) {
            startActivity(Intent(this, MainActivity::class.java))
            finish()
            return
        }

        // Jika belum login, tunggu tombol Mulai ditekan
        val btnMulai = findViewById<Button>(R.id.btnMulai)

        btnMulai.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
        }
    }
}
