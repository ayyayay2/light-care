package com.example.lightcare

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class SplashScreenActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_splash_screen)

        // Cek status login
        val sharedPref = getSharedPreferences("user_pref", MODE_PRIVATE)
        val isLogin = sharedPref.getBoolean("isLogin", false)

        if (isLogin) {
            // Jika sudah login, langsung ke dashboard
            startActivity(Intent(this, BaseActivity::class.java))
            finish()
            return
        }

        // Jika belum login, tampilkan splash selama 2 detik
        lifecycleScope.launch {
            delay(2000)

            val intent = Intent(
                this@SplashScreenActivity,
                TutorialScreenActivity::class.java
            )

            startActivity(intent)
            finish()
        }
    }
}