package com.example.elddriver.ui.logs

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.db.EldLogEntity
import com.example.elddriver.eld.DrivingState
import com.example.elddriver.ui.logs.model.LogDay
import com.example.elddriver.ui.logs.model.ViolationExplanation
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import kotlin.math.*
import kotlinx.coroutines.flow.first


class LogsViewModel(
    private val db: EldDatabase
) : ViewModel() {

    private val _days = MutableStateFlow<List<LogDay>>(emptyList())
    val days: StateFlow<List<LogDay>> = _days

    init {
        loadLast14Days()
    }

    private fun loadLast14Days() {
        viewModelScope.launch {

            val allLogs = db.eldLogDao()
                .observeAll()
                .first()

            val today = LocalDate.now()

            val result = (0..13).map { offset ->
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

                val dayLogs = allLogs
                    .filter { it.timestamp in start until end }
                    .sortedBy { it.timestamp }

                val drivingMin =
                    dayLogs.count { it.state == DrivingState.DRIVING } * 5

                val violated = drivingMin > (11 * 60)

                val hasGpsData = dayLogs.any {
                    it.latitude != 0.0 && it.longitude != 0.0
                }

                val startLog = dayLogs.firstOrNull()
                val endLog = dayLogs.lastOrNull()

                val startLocation = startLog?.let {
                    formatLocation(it.latitude, it.longitude)
                }

                val endLocation = endLog?.let {
                    formatLocation(it.latitude, it.longitude)
                }

                val totalDistanceKm = calculateDistanceKm(dayLogs)

                LogDay(
                    date = date,
                    totalDrivingMin = drivingMin,
                    violated = violated,
                    startLocation = startLocation,
                    endLocation = endLocation,
                    totalDistanceKm = totalDistanceKm,
                    hasGpsData = hasGpsData
                )
            }

            _days.value = result
        }
    }


    private fun formatLocation(lat: Double, lon: Double): String {
        return "%.5f, %.5f".format(lat, lon)
    }

    /**
     * Distance accumulator using Haversine formula.
     * Accurate enough for DOT summaries.
     */

    private fun explainViolation(
        drivingMin: Int
    ): ViolationExplanation? {

        if (drivingMin <= 11 * 60) return null

        return ViolationExplanation(
            title = "11-Hour Driving Limit Exceeded",
            description =
                "Driver exceeded the maximum allowed " +
                        "11 hours of driving in a single duty period."
        )
    }

    private fun calculateDistanceKm(
        logs: List<EldLogEntity>
    ): Double {
        if (logs.size < 2) return 0.0

        var distance = 0.0

        for (i in 1 until logs.size) {
            distance += haversine(
                logs[i - 1].latitude,
                logs[i - 1].longitude,
                logs[i].latitude,
                logs[i].longitude
            )
        }

        return distance
    }

    private fun haversine(
        lat1: Double,
        lon1: Double,
        lat2: Double,
        lon2: Double
    ): Double {
        val r = 6371.0 // Earth radius (km)
        val dLat = Math.toRadians(lat2 - lat1)
        val dLon = Math.toRadians(lon2 - lon1)

        val a = sin(dLat / 2).pow(2.0) +
                cos(Math.toRadians(lat1)) *
                cos(Math.toRadians(lat2)) *
                sin(dLon / 2).pow(2.0)

        val c = 2 * atan2(sqrt(a), sqrt(1 - a))
        return r * c
    }
}
