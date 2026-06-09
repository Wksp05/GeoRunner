package com.example.georunner.view

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.lifecycle.lifecycleScope
import androidx.preference.PreferenceManager
import com.example.georunner.R
import com.example.georunner.databinding.ShowMapFragmentBinding
import com.example.georunner.viewModel.ResultViewModel
import com.example.georunner.viewModel.viewModel
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

class ShowMapFragment : Fragment() {
    private val vm: viewModel by activityViewModels()
    private val rvm: ResultViewModel by activityViewModels()
    private var _binding: ShowMapFragmentBinding? = null
    private var mapView: MapView? = null

    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {

        _binding = ShowMapFragmentBinding.inflate(inflater, container, false)
        return binding.root

    }

    fun addMarker(marker: Marker){
        mapView?.let {
            marker.setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
            it.overlays.add(marker)
            it.invalidate()
        }
    }

    fun createMap(){
        val run = rvm.getRun()
        val runResult = rvm.getResultRun()
        viewLifecycleOwner.lifecycleScope.launch {
            val runPoint = vm.getPoints(run.id)
            val runResultPoint = vm.getPoints(runResult.id)
            var numberOK = 0
            var numberAll = 0;
            var first = true

            runPoint.forEach { point ->
                var done = false
                numberAll++
                runResultPoint.forEach { point2 ->
                    if(point.name == point2.name) {
                        done = true
                        val close = rvm.arePointsClose(point.latitude, point.longitude, point2.latitude, point2.longitude)
                        if(close){
                            numberOK++
                            val newMarker = Marker(mapView)
                            val geo = GeoPoint(point.latitude, point.longitude)
                            newMarker.position = geo
                            newMarker.title = point.name + " OK"
                            newMarker.position
                            addMarker(newMarker)
                            if(first){
                                mapView?.controller?.setCenter(geo)
                            }
                            first = false;
                        }else{
                            val newMarker = Marker(mapView)
                            val geo = GeoPoint(point.latitude, point.longitude)
                            newMarker.position = geo
                            newMarker.title = point.name + " FAIL"
                            newMarker.position
                            addMarker(newMarker)
                            val newMarker2 = Marker(mapView)
                            val geo2 = GeoPoint(point2.latitude, point2.longitude)
                            newMarker2.position = geo2
                            newMarker2.title = point.name + " FAIL (YOURS)"
                            newMarker2.position
                            addMarker(newMarker2)
                            if(first){
                                mapView?.controller?.setCenter(geo2)
                            }
                            first = false;
                        }

                    }
                }
                if(!done){
                    val newMarker = Marker(mapView)
                    val geo = GeoPoint(point.latitude, point.longitude)
                    newMarker.position = geo
                    newMarker.title = point.name + " FAIL (NO INPUT)"
                    newMarker.position
                    addMarker(newMarker)
                    if(first){
                        mapView?.controller?.setCenter(geo)
                    }
                    first = false;
                }

            }
            binding.statusMessage.text = "Twój wynik to $numberOK/$numberAll"

        }



        }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        Configuration.getInstance().load(context,
            PreferenceManager.getDefaultSharedPreferences(requireContext()))
        mapView = view.findViewById(R.id.mapView)
        mapView?.setTileSource(TileSourceFactory.MAPNIK)
        val mapController = mapView?.controller
        mapController?.setZoom(15.0)
        val startPoint = GeoPoint(50.0606, 19.9373) // Kraków
        mapController?.setCenter(startPoint)

        createMap()



    }

    override fun onResume() {
        super.onResume()
        mapView?.onResume()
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