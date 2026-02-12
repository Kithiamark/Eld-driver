package com.example.elddriver.data.api

data class SyncRequest(
    val device_id: String,
    val gps_events: List<GpsEventDto>
)
