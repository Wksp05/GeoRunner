package com.example.georunner.view

import android.Manifest
import android.app.AlertDialog
import android.os.Bundle
import android.text.InputType
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.navigation.fragment.findNavController
import androidx.preference.PreferenceManager
import com.example.georunner.R
import com.example.georunner.databinding.ModulRunTrackBinding
import com.example.georunner.gps.GPSTrackerWithoutMap
import com.example.georunner.viewModel.ResultViewModel
import com.example.georunner.viewModel.viewModel
import com.google.android.material.snackbar.Snackbar
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class ModulRunTrack : Fragment() {

    private val vm: viewModel by activityViewModels()
    private lateinit var gpsTracker: GPSTrackerWithoutMap
    private val rvm: ResultViewModel by activityViewModels()

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            if (isGranted) {
                gpsTracker.startTracking()
            }
        }


    private var mainRunId: Int = 0
    private var _binding: ModulRunTrackBinding? = null
    private var mapView: MapView? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = ModulRunTrackBinding.inflate(inflater, container, false)
        return binding.root

    }

    fun addMarker(marker: Marker){
        mapView?.let {
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            it.overlays.add(marker)
            it.invalidate()
        }
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Configuration.getInstance().load(context,
            PreferenceManager.getDefaultSharedPreferences(requireContext()))
        mapView = view.findViewById(R.id.mapView)
        mapView?.setTileSource(TileSourceFactory.MAPNIK)
        mapView?.let{
            gpsTracker = GPSTrackerWithoutMap(
                requireContext(),
                it
            )
        }
        val mapController = mapView?.controller
        mapController?.setZoom(15.0)
        val startPoint = GeoPoint(52.2297, 21.0122) // Warszawa
        mapController?.setCenter(startPoint)
        binding.fabAddPoint.setOnClickListener { view ->
            val builder = AlertDialog.Builder(requireContext())
            builder.setTitle("Podaj w którym punkcie jesteś")

            val input = EditText(requireContext())
            input.inputType = InputType.TYPE_CLASS_NUMBER

            // Opcjonalnie: dodaj trochę odstępu (padding), żeby tekst nie dotykał brzegów okna
            input.setPadding(50, 40, 50, 40)

            builder.setView(input)

            builder.setPositiveButton("OK") { _, _ ->
                val liczba = input.text.toString()

                val gpsMarker = gpsTracker.getMarker()
                gpsMarker?.let { oldMarker ->
                    val newMarker = Marker(mapView)
                    newMarker.position = oldMarker.position
                    newMarker.title = "$liczba"

                    vm.addPoint(newMarker)
                }

                Snackbar.make(view, "Dodano punkt: $liczba", Snackbar.LENGTH_LONG)
                    .setAnchorView(binding.fabAddPoint)
                    .show()
            }
            builder.show()
        }
        binding.fabRemovePoint.setOnClickListener { view ->
            val builder = AlertDialog.Builder(requireContext())
            builder.setTitle("Podaj nr znaczniku do usunięcia")

            val input = EditText(requireContext())
            input.inputType = InputType.TYPE_CLASS_NUMBER

            input.setPadding(50, 40, 50, 40)

            builder.setView(input)

            builder.setPositiveButton("OK") { _, _ ->
                val number = input.text.toString()

                vm.removePoint(number)

                Snackbar.make(view, "Usunięto znacznik nr $number", Snackbar.LENGTH_LONG)
                    .setAction("Action", null)
                    .setAnchorView(R.id.fab_add_point).show()
            }
            builder.show()



        }
        binding.fabSaveTruck.setOnClickListener { view ->
            val builder = AlertDialog.Builder(requireContext())
            builder.setTitle("Podaj nazwę")

            val input = EditText(requireContext())
            input.inputType = InputType.TYPE_CLASS_TEXT

            builder.setView(input)

            builder.setPositiveButton("OK") { _, _ ->
                val text = input.text.toString()
                viewLifecycleOwner.lifecycleScope.launch {
                    val newRunId = vm.saveResult(text, mainRunId)
                    val mainRunArr = vm.getRun().filter { run -> run.id == mainRunId}
                    val mainRun = mainRunArr.get(0);
                    val mainRunResultArr = vm.getResultRun().filter { run -> run.id == newRunId}
                    val mainRunResult = mainRunResultArr.get(0)
                    rvm.register(mainRun, mainRunResult)
                    findNavController().navigate(R.id.action_modulRunTrack_to_modulRunTrackSave)
                    Toast.makeText(
                        requireContext(),
                        "Wpisałeś: $text",
                        Toast.LENGTH_SHORT

                    ).show()

                }




            }

            builder.setNegativeButton("Anuluj", null)

            builder.show()
        }
        vm.selectedRun.observe(viewLifecycleOwner) { run ->
            viewLifecycleOwner.lifecycleScope.launch {
                mainRunId = run.id
                val points = vm.getPoints(run.id)
                mapView?.let {
                    var first = true
                    for(p in points){
                        val marker = Marker(it)
                        val newPoint = GeoPoint(p.latitude, p.longitude)
                        marker.position = newPoint
                        marker.title = p.name
                        marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                        it.overlays.add(marker)
                        if(first){
                            mapController?.setCenter(newPoint)
                        }
                        first = false;
                    }
                    it.invalidate()
                }
            }
        }

    }

    override fun onResume() {
        super.onResume()
        mapView?.onResume()
        permissionLauncher.launch(
            Manifest.permission.ACCESS_FINE_LOCATION
        )
    }

    override fun onPause() {
        super.onPause()
        mapView?.onPause()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}