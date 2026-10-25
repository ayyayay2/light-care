package com.example.lightcare.Statistics

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import com.example.lightcare.R

class StatisticsFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_statistics,
            container,
            false
        )
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        // Tombol kembali
        view.findViewById<View?>(R.id.btnBack)?.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        // Tombol notifikasi
        view.findViewById<View?>(R.id.btnNotification)?.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Notifikasi")
                .setMessage("Belum ada notifikasi baru.")
                .setPositiveButton("OK", null)
                .show()
        }

        // Filter periode statistik
        val btn7Days = view.findViewById<View?>(R.id.btn7Days)
        val btn30Days = view.findViewById<View?>(R.id.btn30Days)
        val btn3Months = view.findViewById<View?>(R.id.btn3Months)

        fun selectPeriod(
            selected: View?,
            label: String
        ) {
            if (selected == null) {
                Toast.makeText(
                    requireContext(),
                    "Tombol periode belum ditemukan di XML.",
                    Toast.LENGTH_SHORT
                ).show()
                return
            }

            listOf(btn7Days, btn30Days, btn3Months)
                .filterNotNull()
                .forEach {
                    it.isSelected = false
                    it.alpha = 0.6f
                }

            selected.isSelected = true
            selected.alpha = 1f

            Toast.makeText(
                requireContext(),
                "Periode: $label",
                Toast.LENGTH_SHORT
            ).show()
        }

        btn7Days?.setOnClickListener {
            selectPeriod(btn7Days, "7 Hari")
        }

        btn30Days?.setOnClickListener {
            selectPeriod(btn30Days, "30 Hari")
        }

        btn3Months?.setOnClickListener {
            selectPeriod(btn3Months, "3 Bulan")
        }

        // Pilihan awal
        selectPeriod(btn7Days, "7 Hari")
    }
}
