package com.example.georunner.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import com.example.georunner.R
import com.example.georunner.databinding.ModulFinishedTrackBinding
import com.example.georunner.viewModel.ResultViewModel
import com.example.georunner.viewModel.viewModel
import kotlinx.coroutines.launch

class ModulFinishedTrack : Fragment() {

    private val vm: viewModel by activityViewModels()
    private val rvm: ResultViewModel by activityViewModels()

    private var _binding: ModulFinishedTrackBinding? = null

    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = ModulFinishedTrackBinding.inflate(inflater, container, false)
        return binding.root

    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val container =
            view.findViewById<LinearLayout>(R.id.containerRuns)
        val params = LinearLayout.LayoutParams(
            LinearLayout.LayoutParams.MATCH_PARENT,
            LinearLayout.LayoutParams.WRAP_CONTENT
        )

        params.setMargins(
            16.dp(),
            8.dp(),
            16.dp(),
            8.dp()
        )



        viewLifecycleOwner.lifecycleScope.launch {

            val runs = vm.getRun()
            val resRuns = vm.getResultRun()
            val resultsByRun = resRuns.groupBy { it.idRun }

            runs.forEach { run ->

                val groupLayout = LinearLayout(requireContext()).apply {
                    orientation = LinearLayout.VERTICAL
                }
                val header = TextView(requireContext()).apply {
                    text = "▶ ${run.name}"
                    textSize = 20f
                    setPadding(32, 24, 32, 24)
                }
                val resultsLayout = LinearLayout(requireContext()).apply {
                    orientation = LinearLayout.VERTICAL
                    visibility = View.GONE
                }
                resultsByRun[run.id]
                    ?.forEach { result ->
                        val button = Button(requireContext()).apply {
                            setBackgroundResource(R.drawable.rounded_button_blue)
                            text = result.name
                            setOnClickListener {
                                rvm.register(run, result)
                                findNavController().navigate(R.id.action_modulFinishedTrack_to_showMapFragment)
                            }
                        }
                        button.layoutParams = params
                        resultsLayout.addView(button)
                    }

                header.setOnClickListener {
                    if(resultsLayout.visibility == View.GONE) {
                        resultsLayout.visibility = View.VISIBLE
                        header.text = "▼ ${run.name}"
                    }else{
                        resultsLayout.visibility = View.GONE
                        header.text = "▶ ${run.name}"
                    }
                }
                groupLayout.addView(header)
                groupLayout.addView(resultsLayout)
                container.addView(groupLayout)
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private fun Int.dp(): Int {
        return (this * resources.displayMetrics.density).toInt()
    }
}