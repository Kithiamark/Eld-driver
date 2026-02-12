package com.example.elddriver.ui.logs.detail

import com.example.elddriver.eld.DrivingState

data class LogSegment(
    val state: DrivingState,
    val startTimestamp: Long,
    val endTimestamp: Long
)
