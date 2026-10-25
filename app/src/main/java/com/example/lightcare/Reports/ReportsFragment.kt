
package com.example.lightcare.Reports

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.lightcare.R

class ReportsFragment : Fragment() {

    private data class Report(
        val title: String,
        val location: String,
        val status: String,
        val description: String
    )

    private val reports = listOf(
        Report("Lampu Jalan Rusak", "Jl. Umban Sari", "Diproses",
            "Lampu jalan mati dan perlu diperbaiki."),
        Report("Lampu Kurang Terang", "Jl. Soekarno Hatta", "Diproses",
            "Pencahayaan jalan mulai redup."),
        Report("Lampu Jalan Tidak Tersedia", "Jl. HR Soebrantas", "Selesai",
            "Lampu jalan sudah diperbaiki."),
        Report("Lampu Jalan Rusak", "Jl. Arifin Ahmad", "Diproses",
            "Lampu tidak menyala pada malam hari."),
        Report("Lampu Kurang Terang", "Jl. Tuanku Tambusai", "Selesai",
            "Lampu telah diganti dan kembali terang.")
    )

    private lateinit var reportAdapter: ReportAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        return inflater.inflate(
            R.layout.fragment_reports,
            container,
            false
        )
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerReports =
            view.findViewById<RecyclerView>(R.id.recyclerReports)

        reportAdapter = ReportAdapter(reports)

        recyclerReports.layoutManager = LinearLayoutManager(requireContext())
        recyclerReports.adapter = reportAdapter

        view.findViewById<Button>(R.id.btnAll).setOnClickListener {
            filterReports("Semua")
        }

        view.findViewById<Button>(R.id.btnProcessing).setOnClickListener {
            filterReports("Diproses")
        }

        view.findViewById<Button>(R.id.btnCompleted).setOnClickListener {
            filterReports("Selesai")
        }

        view.findViewById<ImageView>(R.id.btnBack).setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        view.findViewById<ImageView>(R.id.btnNotification).setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Notifikasi")
                .setMessage("Belum ada notifikasi baru.")
                .setPositiveButton("OK", null)
                .show()
        }
    }

    private fun filterReports(status: String) {
        val filtered = if (status == "Semua") {
            reports
        } else {
            reports.filter { it.status == status }
        }

        reportAdapter.updateData(filtered)
    }

    private class ReportAdapter(
        private var items: List<Report>
    ) : RecyclerView.Adapter<ReportAdapter.ReportViewHolder>() {

        class ReportViewHolder(itemView: View) :
            RecyclerView.ViewHolder(itemView)

        override fun onCreateViewHolder(
            parent: ViewGroup,
            viewType: Int
        ): ReportViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_report, parent, false)

            return ReportViewHolder(view)
        }

        override fun onBindViewHolder(
            holder: ReportViewHolder,
            position: Int
        ) {
            val report = items[position]

            // ID diisi setelah kita melihat item_report.xml.
            // Data laporan sudah disiapkan di atas.
        }

        override fun getItemCount(): Int = items.size

        fun updateData(newItems: List<Report>) {
            items = newItems
            notifyDataSetChanged()
        }
    }
}
