package com.example.georunner.gps

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import android.os.Looper

class GPSTracker(
    private val context: Context,
    private val mapView: MapView
) {

    private val fusedClient =
        LocationServices.getFusedLocationProviderClient(context)

    private var callback: LocationCallback? = null
    private var marker: Marker? = null

    fun startTracking() {

        if (ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) return

        val map = mapView

        if (marker == null) {
            marker = Marker(map).also {
                map.overlays.add(it)
            }
        }
        marker?.title = "GPS lokalizacja"

        val request = LocationRequest.Builder(
            Priority.PRIORITY_HIGH_ACCURACY,
            2000
        ).setMinUpdateDistanceMeters(2f).build()

        callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val location = result.lastLocation ?: return
                val point = GeoPoint(
                    location.latitude,
                    location.longitude
                )

                marker?.position = point
                map.controller.animateTo(point)
                map.invalidate()
            }
        }

        fusedClient.requestLocationUpdates(
            request,
            callback ?: return,
            Looper.getMainLooper()
        )
    }

    fun stopTracking() {
        callback?.let {
            fusedClient.removeLocationUpdates(it)
        }
        callback = null
    }

    fun getMarker(): Marker?{
        return marker
    }
}