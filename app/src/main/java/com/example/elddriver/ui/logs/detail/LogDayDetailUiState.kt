package com.example.elddriver.ui.logs.detail

import com.example.elddriver.db.EldLogEntity
import com.example.elddriver.ui.dashboard.SpeedPoint
import java.time.LocalDate

data class LogDayDetailUiState(
    val date: LocalDate,
    val logs: List<EldLogEntity>,
    val speed: List<SpeedPoint>,
    val segments: List<DutySegment>
)

