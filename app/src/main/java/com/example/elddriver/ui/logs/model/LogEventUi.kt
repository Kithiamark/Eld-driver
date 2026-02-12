package com.example.elddriver.ui.logs.model

import com.example.elddriver.eld.DrivingState

data class LogEventUi(
    val timestamp: Long,
    val state: DrivingState,
    val speedKmh: Double,
    val latitude: Double,
    val longitude: Double,
    val locationText: String
)
