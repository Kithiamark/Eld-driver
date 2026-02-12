package com.example.elddriver.ui.logs.model

import java.time.LocalDate

data class LogDay(
    val date: LocalDate,

    val totalDrivingMin: Int,
    val violated: Boolean,

    val startLocation: String?,
    val endLocation: String?,

    val totalDistanceKm: Double,
    val hasGpsData: Boolean
)
