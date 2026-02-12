package com.example.elddriver.location

import android.content.Context
import android.location.Geocoder
import kotlin.math.*

object LocationFormatter {

    fun format(
        context: Context,
        fromLat: Double,
        fromLon: Double,
        toLat: Double,
        toLon: Double
    ): String {
        val miles = haversineMiles(fromLat, fromLon, toLat, toLon)
        val bearing = bearing(fromLat, fromLon, toLat, toLon)
        val direction = bearingToCompass(bearing)

        val place = reverseGeocode(context, toLat, toLon)

        return String.format(
            "%.1f mi %s of %s",
            miles,
            direction,
            place
        )
    }

    private fun haversineMiles(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val R = 3958.8 // Earth radius in miles
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)
        val a =
            sin(dLat / 2).pow(2) +
                    cos(Math.toRadians(lat1)) *
                    cos(Math.toRadians(lat2)) *
                    sin(dLon / 2).pow(2)
        return 2 * R * asin(sqrt(a))
    }

    private fun bearing(
        lat1: Double, lon1: Double,
        lat2: Double, lon2: Double
    ): Double {
        val y = sin(Math.toRadians(lon2 - lon1)) * cos(Math.toRadians(lat2))
        val x =
            cos(Math.toRadians(lat1)) * sin(Math.toRadians(lat2)) -
                    sin(Math.toRadians(lat1)) *
                    cos(Math.toRadians(lat2)) *
                    cos(Math.toRadians(lon2 - lon1))
        return (Math.toDegrees(atan2(y, x)) + 360) % 360
    }

    private fun bearingToCompass(bearing: Double): String =
        listOf(
            "N", "NE", "E", "SE",
            "S", "SW", "W", "NW"
        )[((bearing + 22.5) / 45).toInt() % 8]

    private fun reverseGeocode(
        context: Context,
        lat: Double,
        lon: Double
    ): String {
        return try {
            val geocoder = Geocoder(context)
            val result = geocoder.getFromLocation(lat, lon, 1)
            val place = result?.firstOrNull()
            "${place?.locality ?: "Unknown"}, ${place?.adminArea ?: ""}"
        } catch (e: Exception) {
            "Unknown Location"
        }
    }
}
