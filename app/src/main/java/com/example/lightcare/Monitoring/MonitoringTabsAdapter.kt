package com.example.lightcare.Home.monitoring

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentActivity
import androidx.viewpager2.adapter.FragmentStateAdapter

class MonitoringTabsAdapter(activity: FragmentActivity) :
    FragmentStateAdapter(activity) {

    // Jumlah total tab
    override fun getItemCount(): Int = 3

    // Menentukan Fragment berdasarkan posisi tab
    override fun createFragment(position: Int): Fragment {
        return when (position) {
            0 -> LaporanFragment()
            1 -> InformasiFragment()
            2 -> StatistikFragment()
            else -> throw IllegalStateException("Posisi tidak valid")
        }
    }
}
