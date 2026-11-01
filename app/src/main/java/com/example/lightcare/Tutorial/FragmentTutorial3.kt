package com.example.lightcare.Tutorial

import android.content.Intent
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import com.example.lightcare.BaseActivity
import com.example.lightcare.LoginActivity
import com.example.lightcare.R
import com.example.lightcare.databinding.FragmentHomeBinding
import com.example.lightcare.databinding.FragmentTutorial3Binding

class FragmentTutorial3 : Fragment() {
    private var _binding: FragmentTutorial3Binding?= null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflate the layout for this fragment
        _binding = FragmentTutorial3Binding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {

        binding.btnLogin.setOnClickListener {
            startActivity(Intent(requireContext(), LoginActivity::class.java))
        }
    }
}