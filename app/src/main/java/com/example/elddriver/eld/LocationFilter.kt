package com.example.elddriver.eld

import android.location.Location

class LocationFilter {

    private var lastLocation: Location? = null

    fun shouldLog(newLocation: Location): Boolean {
        val last = lastLocation ?: run {
            lastLocation = newLocation
            return true
        }

        val distanceMeters = last.distanceTo(newLocation)
        val speedDelta =
            kotlin.math.abs(last.speed - newLocation.speed)

        val shouldLog =
            distanceMeters >= 160 || speedDelta >= 2.2f

        if (shouldLog) {
            lastLocation = newLocation
        }

        return shouldLog
    }
}
