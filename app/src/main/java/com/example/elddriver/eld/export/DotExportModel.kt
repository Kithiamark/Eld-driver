package com.example.elddriver.eld.export

import com.example.elddriver.eld.DrivingState
import java.time.LocalDate

data class DotExport(
    val driver: DotDriver,
    val vehicle: DotVehicle?,
    val days: List<DotDay>
)

data class DotDriver(
    val id: Int,
    val name: String?,
    val licenseNumber: String?
)

data class DotVehicle(
    val id: Int,
    val plateNumber: String?,
    val vin: String?
)

data class DotDay(
    val date: LocalDate,
    val logs: List<DotLog>,
    val hosSummary: DotHosSummary
)

data class DotLog(
    val timestamp: Long,
    val state: DrivingState,
    val latitude: Double,
    val longitude: Double,
    val speedKmh: Double
)

data class DotHosSummary(
    val drivingRemainingMin: Int,
    val dutyRemainingMin: Int,
    val cycleRemainingMin: Int,
    val breakRemainingMin: Int,
    val violated: Boolean
)
