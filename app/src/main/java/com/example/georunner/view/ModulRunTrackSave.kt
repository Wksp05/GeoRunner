package com.example.georunner.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.georunner.R
import com.example.georunner.databinding.ModulRunTrackSaveBinding

class ModulRunTrackSave : Fragment() {

    private var _binding: ModulRunTrackSaveBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = ModulRunTrackSaveBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonRunTrackSave.setOnClickListener {
            findNavController().navigate(R.id.action_modulRunTrackSave_to_mainView)
        }
        binding.buttonShowResult.setOnClickListener {
            findNavController().navigate(R.id.action_modulRunTrackSave_to_showMapFragment)

        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}