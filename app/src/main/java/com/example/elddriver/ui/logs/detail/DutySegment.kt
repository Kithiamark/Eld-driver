package com.example.elddriver.ui.logs.detail

import com.example.elddriver.eld.DrivingState

data class DutySegment(
    val state: DrivingState,
    val startMinute: Int, // since midnight
    val endMinute: Int
)
