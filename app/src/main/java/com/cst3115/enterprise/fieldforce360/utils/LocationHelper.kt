package com.cst3115.enterprise.fieldforce360.utils

import android.content.Context
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

object LocationHelper {

    /**
     * Requests a fix from [com.google.android.gms.location.FusedLocationProviderClient].
     * Uses [com.google.android.gms.location.FusedLocationProviderClient.getCurrentLocation] first;
     * if that returns null or fails, falls back to [com.google.android.gms.location.FusedLocationProviderClient.getLastLocation].
     * Call only when location permission is granted.
     */
    fun getCurrentLocation(
        context: Context,
        onLocationReceived: (latitude: Double, longitude: Double) -> Unit,
        onUnavailable: () -> Unit = {},
    ) {
        val client = LocationServices.getFusedLocationProviderClient(context)
        val cancellation = CancellationTokenSource()

        fun tryLastLocation() {
            client.lastLocation
                .addOnSuccessListener { location ->
                    if (location != null) {
                        onLocationReceived(location.latitude, location.longitude)
                    } else {
                        onUnavailable()
                    }
                }
                .addOnFailureListener { onUnavailable() }
        }

        client.getCurrentLocation(Priority.PRIORITY_BALANCED_POWER_ACCURACY, cancellation.token)
            .addOnSuccessListener { location ->
                if (location != null) {
                    onLocationReceived(location.latitude, location.longitude)
                } else {
                    tryLastLocation()
                }
            }
            .addOnFailureListener { tryLastLocation() }
    }
}
