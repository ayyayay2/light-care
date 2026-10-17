
package com.example.lightcare

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // 1. Hubungkan Toolbar
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        // 2. Hilangkan judul bawaan Toolbar
        supportActionBar?.setDisplayShowTitleEnabled(false)

        // 3. Ambil data username dari SharedPreferences
        val sharedPref = getSharedPreferences(
            "user_pref",
            MODE_PRIVATE
        )

        val username = sharedPref.getString(
            "username",
            "User"
        ) ?: "User"

        // 4. Tampilkan sapaan username
        val txtUsername = findViewById<TextView>(R.id.txtUsername)
        txtUsername.text = "Hello, $username! ✨"

        // 5. Tombol Logout di samping ikon notifikasi
        val btnLogout = findViewById<ImageButton>(R.id.btnLogout)

        btnLogout.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Logout")
                .setMessage("Yakin ingin keluar dari akun?")
                .setNegativeButton("Batal", null)
                .setPositiveButton("Ya, Logout") { _, _ ->

                    // Hapus status login dan username
                    sharedPref.edit()
                        .clear()
                        .apply()

                    // Arahkan pengguna ke LoginActivity
                    val intent = Intent(
                        this,
                        LoginActivity::class.java
                    )

                    // Bersihkan halaman sebelumnya dari back stack
                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TASK

                    startActivity(intent)
                    finish()
                }
                .show()
        }
    }
}
