package com.example.elddriver.ui.logs.model

import com.example.elddriver.eld.DrivingState

data class LogSegmentUi(
    val startTimeMillis: Long,
    val endTimeMillis: Long,
    val state: DrivingState
)
