package com.example.georunner.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.example.georunner.R
import com.example.georunner.databinding.ModulCreateTrackSaveBinding
import com.example.georunner.viewModel.viewModel

class ModulCreateTrackSave : Fragment() {
    private val vm: viewModel by activityViewModels()
    private var _binding: ModulCreateTrackSaveBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = ModulCreateTrackSaveBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        binding.buttonCreateTrackSave.setOnClickListener {
            vm.saveRun(binding.editTextName.text.toString())
            findNavController().navigate(R.id.action_modulCreateTrackSave_to_mainView)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}