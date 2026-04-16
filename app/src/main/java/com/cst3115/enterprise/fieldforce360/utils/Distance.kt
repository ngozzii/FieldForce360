package com.cst3115.enterprise.fieldforce360.utils

import android.location.Location

/**
 * Returns approximate straight-line (great-circle) distance between two WGS84 points in meters.
 * Uses [Location.distanceBetween] (same result as the Haversine formula for a sphere).
 */
fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val results = FloatArray(1)
    Location.distanceBetween(lat1, lon1, lat2, lon2, results)
    return results[0].toDouble()
}
