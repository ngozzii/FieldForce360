package com.cst3115.enterprise.fieldforce360.utils

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DistanceTest {

    // Verifies distance from a point to itself is zero within floating-point tolerance.
    @Test
    fun `same coordinates yield zero distance`() {
        val lat = 40.7128
        val lon = -74.0060
        val distance = calculateDistance(lat, lon, lat, lon)
        assertEquals(0.0, distance, TOLERANCE_ZERO)
    }

    // Verifies great-circle distance is never negative for several representative pairs.
    @Test
    fun `distance is never negative`() {
        val pairs = listOf(
            CoordPair(0.0, 0.0, 0.0, 1.0),
            CoordPair(-33.8688, 151.2093, 48.8566, 2.3522),
            CoordPair(40.6892, -74.0445, 40.7484, -73.9857),
            CoordPair(90.0, 0.0, -90.0, 180.0),
        )
        for ((lat1, lon1, lat2, lon2) in pairs) {
            val d = calculateDistance(lat1, lon1, lat2, lon2)
            assertTrue("distance should be >= 0 for ($lat1,$lon1)-($lat2,$lon2)", d >= 0.0)
        }
    }

    // Verifies known short segments and a city-scale pair match expected meters within tolerance.
    @Test
    fun `known coordinates produce expected approximate distance`() {
        // Short north–south segment at the equator: 0.001° latitude ≈ 110.57 m (WGS84 meridian).
        val shortMeridianMeters = 110.574
        assertEquals(
            shortMeridianMeters,
            calculateDistance(0.0, 0.0, 0.001, 0.0),
            TOLERANCE_SHORT_METERS,
        )

        // Short east–west segment on the equator: 0.001° longitude ≈ 111.32 m.
        val shortParallelMeters = 111.319
        assertEquals(
            shortParallelMeters,
            calculateDistance(0.0, 0.0, 0.0, 0.001),
            TOLERANCE_SHORT_METERS,
        )

        // NYC-area landmarks, great-circle ≈ 8.2 km.
        val libertyLat = 40.6892
        val libertyLon = -74.0445
        val empireLat = 40.7484
        val empireLon = -73.9857
        val nycApproxMeters = 8_235.0
        assertEquals(
            nycApproxMeters,
            calculateDistance(libertyLat, libertyLon, empireLat, empireLon),
            TOLERANCE_CITY_METERS,
        )
    }

    private data class CoordPair(
        val lat1: Double,
        val lon1: Double,
        val lat2: Double,
        val lon2: Double,
    )

    companion object {
        private const val TOLERANCE_ZERO = 1e-6
        private const val TOLERANCE_SHORT_METERS = 0.5
        private const val TOLERANCE_CITY_METERS = 50.0
    }
}
