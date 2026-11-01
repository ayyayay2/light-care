package com.example.lightcare.Reports

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.ImageView
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.lightcare.R
import com.example.lightcare.databinding.FragmentReportsBinding
import org.json.JSONArray

class ReportsFragment : Fragment() {
    private var _binding: FragmentReportsBinding? = null
    private val binding get() = _binding!!

    private data class Report(
        val title: String,
        val location: String,
        val status: String,
        val description: String
    )

    // Lima laporan contoh tetap dipertahankan.
    private val sampleReports = listOf(
        Report(
            "Lampu Jalan Rusak",
            "Jl. Umban Sari",
            "Diproses",
            "Lampu jalan mati dan perlu diperbaiki."
        ),
        Report(
            "Lampu Kurang Terang",
            "Jl. Soekarno Hatta",
            "Diproses",
            "Pencahayaan jalan mulai redup."
        ),
        Report(
            "Lampu Jalan Tidak Tersedia",
            "Jl. HR Soebrantas",
            "Selesai",
            "Lampu jalan sudah diperbaiki."
        ),
        Report(
            "Lampu Jalan Rusak",
            "Jl. Arifin Ahmad",
            "Diproses",
            "Lampu tidak menyala pada malam hari."
        ),
        Report(
            "Lampu Kurang Terang",
            "Jl. Tuanku Tambusai",
            "Selesai",
            "Lampu telah diganti dan kembali terang."
        )
    )

    private var allReports: List<Report> = emptyList()
    private var currentFilter = "Semua"
    private lateinit var reportAdapter: ReportAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(
        view: View,
        savedInstanceState: Bundle?
    ) {
        super.onViewCreated(view, savedInstanceState)

        val recyclerReports =
            view.findViewById<RecyclerView>(R.id.recyclerReports)

        reportAdapter = ReportAdapter(emptyList())

        recyclerReports.layoutManager =
            LinearLayoutManager(requireContext())

        recyclerReports.adapter = reportAdapter

        binding.chipGroupFilter.setOnCheckedStateChangeListener { _, checkedIds ->
            when (checkedIds.firstOrNull()) {
                R.id.chipAll -> filterReports("Semua")
                R.id.chipProcessing -> filterReports("Diproses")
                R.id.chipCompleted -> filterReports("Selesai")
            }
        }

        view.findViewById<ImageView>(R.id.btnBack)
            .setOnClickListener {
                parentFragmentManager.popBackStack()
            }

        view.findViewById<ImageView>(R.id.btnNotification)
            .setOnClickListener {
                AlertDialog.Builder(requireContext())
                    .setTitle("Notifikasi")
                    .setMessage("Belum ada notifikasi baru.")
                    .setPositiveButton("OK", null)
                    .show()
            }

        loadReports()
    }

    // Dipanggil lagi ketika kembali dari halaman Buat Laporan.
    override fun onResume() {
        super.onResume()

        if (::reportAdapter.isInitialized) {
            loadReports()
        }
    }

    private fun loadReports() {
        val prefs = requireContext().getSharedPreferences(
            "lightcare_reports",
            android.content.Context.MODE_PRIVATE
        )

        val savedReports = try {
            JSONArray(prefs.getString("reports", "[]") ?: "[]")
        } catch (_: Exception) {
            JSONArray()
        }

        val newReports = mutableListOf<Report>()

        for (i in 0 until savedReports.length()) {
            val item = savedReports.optJSONObject(i) ?: continue

            newReports.add(
                Report(
                    title = item.optString("title", "Laporan Lampu"),
                    location = item.optString("location", "-"),
                    status = item.optString("status", "Diproses"),
                    description = item.optString("description", "-")
                )
            )
        }

        // Laporan baru ditampilkan di atas laporan contoh.
        allReports = newReports + sampleReports

        filterReports(currentFilter)
    }

    private fun filterReports(status: String) {
        val filteredReports = if (status == "Semua") {
            allReports
        } else {
            allReports.filter { it.status == status }
        }

        reportAdapter.updateData(filteredReports)
    }

    private class ReportAdapter(
        private var items: List<Report>
    ) : RecyclerView.Adapter<ReportAdapter.ReportViewHolder>() {

        class ReportViewHolder(itemView: View) :
            RecyclerView.ViewHolder(itemView) {

            val location: TextView =
                itemView.findViewById(R.id.txtLocation)

            val description: TextView =
                itemView.findViewById(R.id.txtDescription)

            val priority: TextView =
                itemView.findViewById(R.id.txtPriority)

            val status: TextView =
                itemView.findViewById(R.id.txtStatus)

            val image: ImageView =
                itemView.findViewById(R.id.imgReport)
        }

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

            Glide.with(holder.itemView.context)
                .load(R.drawable.night)
                .placeholder(R.drawable.night)
                .error(R.drawable.night)
                .centerCrop()
                .into(holder.image)

            holder.location.text = report.location
            holder.description.text =
                "${report.title} · ${report.description}"
            holder.priority.text = report.title
            holder.status.text = report.status

            if (report.status == "Selesai") {
                holder.status.setBackgroundColor(
                    Color.parseColor("#DDF5E5")
                )
                holder.status.setTextColor(
                    Color.parseColor("#23834B")
                )
            } else {
                holder.status.setBackgroundColor(
                    Color.parseColor("#E8EDFF")
                )
                holder.status.setTextColor(
                    Color.parseColor("#5262B3")
                )
            }

            holder.itemView.setOnClickListener {
                AlertDialog.Builder(holder.itemView.context)
                    .setTitle(report.title)
                    .setMessage(
                        "Lokasi: ${report.location}\n\n" +
                                "Status: ${report.status}\n\n" +
                                report.description
                    )
                    .setPositiveButton("Tutup", null)
                    .show()
            }
        }

        override fun getItemCount(): Int = items.size

        fun updateData(newItems: List<Report>) {
            items = newItems
            notifyDataSetChanged()
        }

    }
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
