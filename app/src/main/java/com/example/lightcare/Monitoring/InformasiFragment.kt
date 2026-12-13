package com.example.lightcare.Home.monitoring

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import com.example.lightcare.R

class InformasiFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {

        // Menampilkan layout Fragment Informasi
        return inflater.inflate(
            R.layout.fragment_informasi,
            container,
            false
        )
    }
}
