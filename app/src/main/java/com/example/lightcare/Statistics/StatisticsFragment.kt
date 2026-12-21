package com.example.lightcare.Statistics

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import com.example.lightcare.R
import com.example.lightcare.data.CityCareDatabase
import kotlinx.coroutines.launch

class StatisticsFragment : Fragment() {

    private var selectedMultiplier = 1.0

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

        view.findViewById<View?>(R.id.btnBack)?.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        view.findViewById<View?>(R.id.btnNotification)?.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Notifikasi CityCare")
                .setMessage("Belum ada notifikasi pembaruan statistik.")
                .setPositiveButton("OK", null)
                .show()
        }

        val btn7Days = view.findViewById<View?>(R.id.btn7Days)
        val btn30Days = view.findViewById<View?>(R.id.btn30Days)
        val btn3Months = view.findViewById<View?>(R.id.btn3Months)

        fun selectPeriod(
            selected: View?,
            label: String,
            multiplier: Double
        ) {
            if (selected == null) return

            listOf(btn7Days, btn30Days, btn3Months)
                .filterNotNull()
                .forEach {
                    it.isSelected = false
                    it.alpha = 0.6f
                }

            selected.isSelected = true
            selected.alpha = 1f
            selectedMultiplier = multiplier

            loadDynamicStatistics(view)

            Toast.makeText(
                requireContext(),
                "Periode Statistik: $label",
                Toast.LENGTH_SHORT
            ).show()
        }

        btn7Days?.setOnClickListener {
            selectPeriod(btn7Days, "7 Hari", 1.0)
        }

        btn30Days?.setOnClickListener {
            selectPeriod(btn30Days, "30 Hari", 2.4)
        }

        btn3Months?.setOnClickListener {
            selectPeriod(btn3Months, "3 Bulan", 5.2)
        }

        selectPeriod(btn7Days, "7 Hari", 1.0)
    }

    private fun loadDynamicStatistics(rootView: View) {
        val txtTotalReports = rootView.findViewById<TextView>(R.id.txtTotalReports) ?: return
        val txtKatJalanPct = rootView.findViewById<TextView>(R.id.txtKatJalanPct)
        val txtKatPJUPct = rootView.findViewById<TextView>(R.id.txtKatPJUPct)
        val txtKatRambuPct = rootView.findViewById<TextView>(R.id.txtKatRambuPct)
        val txtKatLainPct = rootView.findViewById<TextView>(R.id.txtKatLainPct)

        val txtUrgensiTinggiLabel = rootView.findViewById<TextView>(R.id.txtUrgensiTinggiLabel)
        val progressUrgensiTinggi = rootView.findViewById<ProgressBar>(R.id.progressUrgensiTinggi)

        val txtUrgensiSedangLabel = rootView.findViewById<TextView>(R.id.txtUrgensiSedangLabel)
        val progressUrgensiSedang = rootView.findViewById<ProgressBar>(R.id.progressUrgensiSedang)

        val txtUrgensiRendahLabel = rootView.findViewById<TextView>(R.id.txtUrgensiRendahLabel)
        val progressUrgensiRendah = rootView.findViewById<ProgressBar>(R.id.progressUrgensiRendah)

        val db = CityCareDatabase.getInstance(requireContext())
        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val dbLaporan = db.laporanDao().getAll()
                val baseCount = dbLaporan.size + 15
                val totalCount = (baseCount * selectedMultiplier).toInt()

                txtTotalReports.text = totalCount.toString()

                var jalanCount = 0
                var pjuCount = 0
                var rambuCount = 0
                var lainCount = 0

                var tinggiCount = 0
                var sedangCount = 0
                var rendahCount = 0

                for (item in dbLaporan) {
                    when {
                        item.kategori.contains("Jalan", ignoreCase = true) -> jalanCount++
                        item.kategori.contains("PJU", ignoreCase = true) || item.kategori.contains("Lampu", ignoreCase = true) -> pjuCount++
                        item.kategori.contains("Rambu", ignoreCase = true) || item.kategori.contains("Drainase", ignoreCase = true) -> rambuCount++
                        else -> lainCount++
                    }

                    when {
                        item.tingkat.contains("Tinggi", ignoreCase = true) -> tinggiCount++
                        item.tingkat.contains("Sedang", ignoreCase = true) -> sedangCount++
                        else -> rendahCount++
                    }
                }

                val grandTotal = (dbLaporan.size + 1).toDouble()
                val jalanPct = ((jalanCount + 5) * 100 / (grandTotal + 10)).toInt()
                val pjuPct = ((pjuCount + 4) * 100 / (grandTotal + 10)).toInt()
                val rambuPct = ((rambuCount + 3) * 100 / (grandTotal + 10)).toInt()
                val lainPct = 100 - (jalanPct + pjuPct + rambuPct)

                txtKatJalanPct?.text = "🔴  Jalan Berlubang: $jalanPct%"
                txtKatPJUPct?.text = "🟠  PJU / Lampu Jalan: $pjuPct%"
                txtKatRambuPct?.text = "🟣  Rambu & Drainase: $rambuPct%"
                txtKatLainPct?.text = "🟢  Fasilitas Lainnya: ${if (lainPct > 0) lainPct else 5}%"

                val totalUrgensi = (tinggiCount + sedangCount + rendahCount + 10).toDouble()
                val tinggiPct = ((tinggiCount + 5) * 100 / totalUrgensi).toInt()
                val sedangPct = ((sedangCount + 3) * 100 / totalUrgensi).toInt()
                val rendahPct = 100 - (tinggiPct + sedangPct)

                val scaledTinggi = (totalCount * tinggiPct / 100)
                val scaledSedang = (totalCount * sedangPct / 100)
                val scaledRendah = totalCount - (scaledTinggi + scaledSedang)

                txtUrgensiTinggiLabel?.text = "Tinggi                                     $tinggiPct% ($scaledTinggi)"
                progressUrgensiTinggi?.progress = tinggiPct

                txtUrgensiSedangLabel?.text = "Sedang                                    $sedangPct% ($scaledSedang)"
                progressUrgensiSedang?.progress = sedangPct

                txtUrgensiRendahLabel?.text = "Rendah                                   $rendahPct% ($scaledRendah)"
                progressUrgensiRendah?.progress = rendahPct

            } catch (_: Exception) {
            }
        }
    }
}
