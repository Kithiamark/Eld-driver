package com.example.elddriver.eld.export

import com.example.elddriver.db.EldDatabase
import com.example.elddriver.eld.HosCalculator
import com.example.elddriver.session.DriverSession
import java.time.LocalDate
import java.time.ZoneId

class DotExportBuilder(
    private val db: EldDatabase
) {

    suspend fun buildLast7Days(
        session: DriverSession
    ): DotExport {

        val today = LocalDate.now()

        val days: List<DotDay> = (0..6).map { offset ->
            val date = today.minusDays(offset.toLong())

            val start = date
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()

            val end = date
                .plusDays(1)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()

            // ✅ CORRECT DAO USAGE
            val dayLogs = db.eldLogDao()
                .getForInspection(start, end)

            val hos = HosCalculator.calculate(
                logs = dayLogs,
                now = end
            )

            DotDay(
                date = date,
                logs = dayLogs.map {
                    DotLog(
                        timestamp = it.timestamp,
                        state = it.state,
                        latitude = it.latitude,
                        longitude = it.longitude,
                        speedKmh = it.speedKmh
                    )
                },
                hosSummary = DotHosSummary(
                    drivingRemainingMin = hos.drivingRemainingMin,
                    dutyRemainingMin = hos.dutyRemainingMin,
                    cycleRemainingMin = hos.cycleRemainingMin,
                    breakRemainingMin = hos.breakRemainingMin,
                    violated = hos.violated
                )
            )
        }

        return DotExport(
            driver = DotDriver(
                id = session.driverId,
                name = session.fullName,
                licenseNumber = session.licenseNumber
            ),
            vehicle = session.vehicleId?.let {
                DotVehicle(
                    id = it,
                    plateNumber = session.plateNumber,
                    vin = session.vin
                )
            },
            days = days
        )
    }
}
