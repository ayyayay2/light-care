package com.example.lightcare.Home.monitoring

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.recyclerview.widget.GridLayoutManager
import com.example.lightcare.Home.Monitoring.LaporanAdapter
import com.example.lightcare.Home.Monitoring.LaporanModel
import com.example.lightcare.databinding.FragmentStatistikBinding

class StatistikFragment : Fragment() {

    private var _binding: FragmentStatistikBinding? = null
    private val binding get() = _binding!!

    private val laporanList = listOf(
        LaporanModel(
            "Lampu Jalan Mati",
            "Jl. Sudirman",
            "https://picsum.photos/seed/lamp1/400/300"
        ),
        LaporanModel(
            "Lampu Berkedip",
            "Jl. Ahmad Yani",
            "https://picsum.photos/seed/lamp2/400/300"
        ),
        LaporanModel(
            "Lampu Rusak",
            "Jl. Diponegoro",
            "https://picsum.photos/seed/lamp3/400/300"
        ),
        LaporanModel(
            "Lampu Kurang Terang",
            "Jl. Soekarno Hatta",
            "https://picsum.photos/seed/lamp4/400/300"
        )
    )

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentStatistikBinding.inflate(
            inflater, container, false
        )
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        val laporanAdapter = LaporanAdapter(laporanList) { selectedItem ->
            Toast.makeText(
                requireContext(),
                "Anda memilih ${selectedItem.name}",
                Toast.LENGTH_SHORT
            ).show()
        }

        binding.rvProducts.apply {
            layoutManager = GridLayoutManager(requireContext(), 2)
            adapter = laporanAdapter
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
