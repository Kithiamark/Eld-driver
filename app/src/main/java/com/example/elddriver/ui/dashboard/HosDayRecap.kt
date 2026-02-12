package com.example.elddriver.ui.dashboard

import java.time.LocalDate

data class HosDayRecap(
    val date: LocalDate,
    val drivingMin: Int,
    val onDutyMin: Int,
    val totalDutyMin: Int,
    val cycleUsedMin: Int,
    val cycleRemainingMin: Int,
    val violated: Boolean
)
