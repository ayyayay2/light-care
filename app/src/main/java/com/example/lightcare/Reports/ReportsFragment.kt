package com.example.lightcare.Reports

import android.content.Intent
import android.graphics.Color
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.lightcare.DetailActivity
import com.example.lightcare.R
import com.example.lightcare.data.CityCareDatabase
import com.example.lightcare.databinding.FragmentReportsBinding
import kotlinx.coroutines.launch

class ReportsFragment : Fragment() {

    private var _binding: FragmentReportsBinding? = null
    private val binding get() = _binding!!

    private data class Report(
        val id: Int? = null,
        val title: String,
        val category: String,
        val assetId: String,
        val location: String,
        val condition: String,
        val urgency: String,
        val description: String,
        val status: String,
        val officerNote: String? = null
    )

    private val sampleReports = listOf(
        Report(
            title = "Jalan Berlubang Parah",
            category = "Jalan Berlubang / Rusak",
            assetId = "JL-PANAM-01",
            location = "Jl. HR Soebrantas, Panam",
            condition = "Rusak Berat",
            urgency = "Tinggi",
            description = "Lubang menganga di lajur kiri membahayakan pengendara motor.",
            status = "Perlu Ditangani"
        ),
        Report(
            title = "Lampu PJU Padam 3 Titik",
            category = "PJU / Lampu Jalan",
            assetId = "PJU-UMB-12",
            location = "Jl. Umban Sari, Rumbai",
            condition = "Redup / Bermasalah",
            urgency = "Sedang",
            description = "Lampu penerangan mati total dari persimpangan hingga kampus.",
            status = "Dalam Pengerjaan"
        ),
        Report(
            title = "Traffic Light Matilampu",
            category = "Rambu Lalu Lintas Padam",
            assetId = "TL-SKA-04",
            location = "Jl. Soekarno Hatta",
            condition = "Rusak Berat",
            urgency = "Tinggi",
            description = "Lampu merah padam menyebabkan kemacetan dan bahaya tabrakan.",
            status = "Perlu Ditangani"
        ),
        Report(
            title = "Cover Drainase Hilang",
            category = "Drainase / Cover Selokan",
            assetId = "DRN-ARF-09",
            location = "Jl. Arifin Ahmad",
            condition = "Hilang / Tidak Tersedia",
            urgency = "Tinggi",
            description = "Penutup drainase terbuka di trotoar pejalan kaki.",
            status = "Selesai",
            officerNote = "Sudah dipasang plat penutup baja baru oleh petugas teknis."
        ),
        Report(
            title = "Perbaikan Penerangan Jalan",
            category = "PJU / Lampu Jalan",
            assetId = "PJU-TBS-08",
            location = "Jl. Tuanku Tambusai",
            condition = "Selesai Diperbaiki",
            urgency = "Rendah",
            description = "Penggantian bohlam dan trafo PJU yang rusak.",
            status = "Selesai",
            officerNote = "Lampu PJU sudah diganti dengan LED 100W terang."
        )
    )

    private var allReports: List<Report> = emptyList()
    private var currentKategori = "Semua"
    private var currentStatus = "Semua"
    private var searchQuery = ""
    private lateinit var reportAdapter: ReportAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentReportsBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        reportAdapter = ReportAdapter(emptyList()) { report ->
            openDetailActivity(report)
        }

        binding.recyclerReports.layoutManager = LinearLayoutManager(requireContext())
        binding.recyclerReports.adapter = reportAdapter

        binding.etSearchLocation.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                searchQuery = s.toString().trim()
                applyFilters()
            }
            override fun afterTextChanged(s: Editable?) {}
        })

        binding.chipGroupKategori.setOnCheckedStateChangeListener { _, checkedIds ->
            currentKategori = when (checkedIds.firstOrNull()) {
                R.id.chipKatPJU -> "PJU / Lampu Jalan"
                R.id.chipKatJalan -> "Jalan Berlubang / Rusak"
                R.id.chipKatRambu -> "Rambu Lalu Lintas Padam"
                R.id.chipKatDrainase -> "Drainase / Cover Selokan"
                else -> "Semua"
            }
            applyFilters()
        }

        binding.chipGroupStatus.setOnCheckedStateChangeListener { _, checkedIds ->
            currentStatus = when (checkedIds.firstOrNull()) {
                R.id.chipStatusPerlu -> "Perlu Ditangani"
                R.id.chipStatusProses -> "Dalam Pengerjaan"
                R.id.chipStatusSelesai -> "Selesai"
                else -> "Semua"
            }
            applyFilters()
        }

        binding.btnBack.setOnClickListener {
            parentFragmentManager.popBackStack()
        }

        binding.btnNotification.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Notifikasi CityCare")
                .setMessage("Belum ada notifikasi baru dari petugas.")
                .setPositiveButton("OK", null)
                .show()
        }

        loadReports()
    }

    override fun onResume() {
        super.onResume()
        if (::reportAdapter.isInitialized) {
            loadReports()
        }
    }

    private fun loadReports() {
        val database = CityCareDatabase.getInstance(requireContext())

        viewLifecycleOwner.lifecycleScope.launch {
            try {
                val dbList = database.laporanDao().getAll()

                val mappedDbReports = dbList.map { item ->
                    Report(
                        id = item.id,
                        title = item.namaLaporan,
                        category = item.kategori,
                        assetId = if (item.idAset.isNotEmpty()) item.idAset else "AST-${item.id}",
                        location = item.lokasi,
                        condition = item.kondisi,
                        urgency = item.tingkat,
                        description = item.deskripsi,
                        status = item.status,
                        officerNote = item.catatanPetugas
                    )
                }

                allReports = mappedDbReports + sampleReports
                applyFilters()

            } catch (e: Exception) {
                Toast.makeText(
                    requireContext(),
                    "Gagal memuat laporan: ${e.message}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    private fun applyFilters() {
        var filtered = allReports

        if (currentKategori != "Semua") {
            filtered = filtered.filter { 
                it.category.contains(currentKategori, ignoreCase = true) ||
                it.title.contains(currentKategori, ignoreCase = true)
            }
        }

        if (currentStatus != "Semua") {
            filtered = filtered.filter { it.status.equals(currentStatus, ignoreCase = true) }
        }

        if (searchQuery.isNotEmpty()) {
            filtered = filtered.filter {
                it.location.contains(searchQuery, ignoreCase = true) ||
                it.title.contains(searchQuery, ignoreCase = true) ||
                it.description.contains(searchQuery, ignoreCase = true) ||
                it.assetId.contains(searchQuery, ignoreCase = true)
            }
        }

        reportAdapter.updateData(filtered)
    }

    private fun openDetailActivity(report: Report) {
        val intent = Intent(requireContext(), DetailActivity::class.java).apply {
            putExtra("EXTRA_REPORT_ID", report.id ?: -1)
            putExtra("EXTRA_TITLE", report.title)
            putExtra("EXTRA_CATEGORY", report.category)
            putExtra("EXTRA_ASSET_ID", report.assetId)
            putExtra("EXTRA_LOCATION", report.location)
            putExtra("EXTRA_CONDITION", report.condition)
            putExtra("EXTRA_URGENCY", report.urgency)
            putExtra("EXTRA_DESCRIPTION", report.description)
            putExtra("EXTRA_STATUS", report.status)
            putExtra("EXTRA_OFFICER_NOTE", report.officerNote)
        }
        startActivity(intent)
    }

    private class ReportAdapter(
        private var items: List<Report>,
        private val onItemClick: (Report) -> Unit
    ) : RecyclerView.Adapter<ReportAdapter.ReportViewHolder>() {

        class ReportViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            val location: TextView = itemView.findViewById(R.id.txtLocation)
            val description: TextView = itemView.findViewById(R.id.txtDescription)
            val priority: TextView = itemView.findViewById(R.id.txtPriority)
            val status: TextView = itemView.findViewById(R.id.txtStatus)
            val image: ImageView = itemView.findViewById(R.id.imgReport)
        }

        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ReportViewHolder {
            val view = LayoutInflater.from(parent.context).inflate(R.layout.item_report, parent, false)
            return ReportViewHolder(view)
        }

        override fun onBindViewHolder(holder: ReportViewHolder, position: Int) {
            val report = items[position]

            Glide.with(holder.itemView.context)
                .load(R.drawable.night)
                .placeholder(R.drawable.night)
                .error(R.drawable.night)
                .centerCrop()
                .into(holder.image)

            holder.location.text = report.location
            holder.description.text = "[${report.category}] ${report.description}"
            holder.priority.text = "${report.title} (${report.urgency})"
            holder.status.text = report.status

            when {
                report.status.equals("Selesai", ignoreCase = true) -> {
                    holder.status.setBackgroundColor(Color.parseColor("#DDF5E5"))
                    holder.status.setTextColor(Color.parseColor("#23834B"))
                }
                report.status.equals("Dalam Pengerjaan", ignoreCase = true) -> {
                    holder.status.setBackgroundColor(Color.parseColor("#FFF6E8"))
                    holder.status.setTextColor(Color.parseColor("#D99522"))
                }
                else -> {
                    holder.status.setBackgroundColor(Color.parseColor("#FFF0F0"))
                    holder.status.setTextColor(Color.parseColor("#D94C4C"))
                }
            }

            holder.itemView.setOnClickListener {
                onItemClick(report)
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
