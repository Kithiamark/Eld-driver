package com.example.elddriver.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.db.EldLogEntity
import com.example.elddriver.eld.DrivingState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

class HosRecapViewModel(
    private val db: EldDatabase
) : ViewModel() {

    private val _days = MutableStateFlow<List<HosDayRecap>>(emptyList())
    val days: StateFlow<List<HosDayRecap>> = _days

    init {
        observeRecap()
    }

    private fun observeRecap() {
        viewModelScope.launch {
            db.eldLogDao()
                .observeAll()
                .collectLatest { logs ->
                    if (logs.isEmpty()) {
                        _days.value = emptyList()
                        return@collectLatest
                    }

                    _days.value = buildRecap(logs)
                }
        }
    }

    private fun buildRecap(
        logs: List<EldLogEntity>
    ): List<HosDayRecap> {

        // Group logs by local calendar day
        val groupedByDay: Map<LocalDate, List<EldLogEntity>> =
            logs.groupBy { log ->
                Instant.ofEpochMilli(log.timestamp)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()
            }

        var cycleUsed = 0

        return groupedByDay
            .entries
            .sortedByDescending { it.key } // newest first
            .take(8) // FMCSA 8-day cycle
            .map { entry ->

                val dayLogs = entry.value

                val drivingMin =
                    dayLogs.count { it.state == DrivingState.DRIVING } * 5

                val onDutyMin =
                    dayLogs.count { it.state == DrivingState.ON_DUTY } * 5

                val totalDuty = drivingMin + onDutyMin
                cycleUsed += totalDuty

                HosDayRecap(
                    date = entry.key,
                    drivingMin = drivingMin,
                    onDutyMin = onDutyMin,
                    totalDutyMin = totalDuty,
                    cycleUsedMin = cycleUsed,
                    cycleRemainingMin =
                        (70 * 60 - cycleUsed).coerceAtLeast(0),
                    violated = cycleUsed > 70 * 60
                )
            }
    }
}
