package com.example.elddriver.eld

data class InspectionSummary(
    val currentStatus: DrivingState,
    val drivingRemainingMin: Int,
    val dutyRemainingMin: Int,
    val drivingRemainingSec: Long,
    val violated: Boolean
)
