package com.example.georunner

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.georunner.databinding.MainViewBinding
import com.example.georunner.viewModel.viewModel
import kotlinx.coroutines.launch
import kotlin.getValue

class MainView : Fragment() {
    private val vm: viewModel by activityViewModels()

    private var _binding: MainViewBinding? = null

    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = MainViewBinding.inflate(inflater, container, false)
        return binding.root

    }

    fun getRunName(){
        lifecycleScope.launch {

            val runs = vm.getRun()
            val names = runs.map { it.name }

            AlertDialog.Builder(requireContext())
                .setTitle("Wybierz bieg")
                .setItems(names.toTypedArray()) { _, which ->

                    val selectedRun = runs[which]
                    vm.selectRun(selectedRun)
                    Toast.makeText(
                        requireContext(),
                        "Wybrano: ${selectedRun.name}",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                .setNegativeButton("Anuluj", null)
                .show()
        }
    }


    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.buttonToCreate.setOnClickListener {
            findNavController().navigate(R.id.action_mainView_to_modulCreateTrack)
        }
        binding.buttonToRun.setOnClickListener {
            getRunName()
            findNavController().navigate(R.id.action_mainView_to_modulRunTrack)
        }
        binding.buttonToMulti.setOnClickListener {
            findNavController().navigate(R.id.action_mainView_to_modulMulti)
        }
        binding.buttonToRanking.setOnClickListener {
            findNavController().navigate(R.id.action_mainView_to_modulFinishedTrack)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}