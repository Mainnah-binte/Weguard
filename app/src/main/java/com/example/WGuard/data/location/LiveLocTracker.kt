package com.example.WGuard.data.location

import android.annotation.SuppressLint
import android.content.Context
import android.os.Looper
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.Priority
class LiveLocationTracker(
    private val context: Context,
    private val fusedLocationClient: FusedLocationProviderClient
) {
    private var locationCallback: LocationCallback? = null
    @SuppressLint("MissingPermission")
    fun startTracking(
        onLocationUpdate: (
            latitude: Double,
            longitude: Double,
            accuracy: Float
        ) -> Unit
    ) {
        stopTracking()
        val locationRequest =
            LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY,
                5000L
            )
                .setMinUpdateIntervalMillis(3000L)
                .setMaxUpdateDelayMillis(5000L)
                .setWaitForAccurateLocation(false)
                .build()
        locationCallback =
            object : LocationCallback() {
                override fun onLocationResult(
                    result: LocationResult
                ) {
                    val location =
                        result.lastLocation
                            ?: return
                    onLocationUpdate(
                        location.latitude,
                        location.longitude,
                        location.accuracy
                    )
                }
            }
        fusedLocationClient.requestLocationUpdates(
            locationRequest,
            locationCallback!!,
            Looper.getMainLooper()
        )
    }
    fun stopTracking() {
        locationCallback?.let {
            fusedLocationClient.removeLocationUpdates(it)
        }
        locationCallback = null
    }
}