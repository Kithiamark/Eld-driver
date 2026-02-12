package com.example.elddriver.data.api

data class GpsEventDto(
    val client_event_id: String,
    val latitude: Double,
    val longitude: Double,
    val speed_kmh: Double,
    val engine_on: Boolean,
    val odometer_miles: Double,
    val engine_hours: Double,
    val device_id: String,
    val recorded_at: String
)
