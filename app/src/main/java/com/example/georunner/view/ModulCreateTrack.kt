package com.example.georunner.view

import android.Manifest
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.activity.result.contract.ActivityResultContracts
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import androidx.preference.PreferenceManager
import com.example.georunner.R
import com.example.georunner.databinding.ModulCreateTrackBinding
import com.example.georunner.gps.GPSTracker
import com.example.georunner.viewModel.viewModel
import com.google.android.material.snackbar.Snackbar
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class ModulCreateTrack : Fragment() {
    private val vm: viewModel by activityViewModels()
    private var _binding: ModulCreateTrackBinding? = null
    private var mapView: MapView? = null

    private lateinit var gpsTracker: GPSTracker

    private val permissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestPermission()
        ) { isGranted ->

            if (isGranted) {
                gpsTracker.startTracking()
            }
        }
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = ModulCreateTrackBinding.inflate(inflater, container, false)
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
            gpsTracker = GPSTracker(
                requireContext(),
                it
            )
        }
        val mapController = mapView?.controller
        mapController?.setZoom(15.0)
        val startPoint = GeoPoint(52.2297, 21.0122) // Warszawa
        mapController?.setCenter(startPoint)
        binding.fabAddPoint.setOnClickListener { view ->

            val gpsMarker = gpsTracker.getMarker()

            gpsMarker?.let { oldMarker ->

                val counter = vm.getCounter() + 1
                vm.updateCounter()
                val newMarker = Marker(mapView)

                newMarker.position = oldMarker.position
                newMarker.title = "$counter"
                newMarker.setAnchor(
                    Marker.ANCHOR_CENTER,
                    Marker.ANCHOR_BOTTOM
                )
                vm.addPoint(newMarker)
                addMarker(newMarker)
            }

            Snackbar.make(view, "Dodano Znacznik", Snackbar.LENGTH_LONG)
                .setAnchorView(R.id.fab_add_point)
                .show()
        }
        binding.fabSaveTruck.setOnClickListener { view ->
            findNavController().navigate(R.id.action_modulCreateTrack_to_modulCreateTrackSave)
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