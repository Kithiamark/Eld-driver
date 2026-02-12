package com.example.elddriver.ui.logs.detail

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.location.LocationFormatter
import com.example.elddriver.ui.logs.model.LogEventUi
import com.example.elddriver.ui.logs.model.LogSegmentUi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.ZoneId
import kotlinx.coroutines.flow.first

class LogDayDetailViewModel(
    application: Application,
    private val db: EldDatabase,
    val date: LocalDate
) : AndroidViewModel(application) {


    private val _dayStartMillis = MutableStateFlow(0L)
    val dayStartMillis: StateFlow<Long> = _dayStartMillis

    private val _dayEndMillis = MutableStateFlow(0L)
    val dayEndMillis: StateFlow<Long> = _dayEndMillis

    /* ---------- EVENTS ---------- */

    private val _logs = MutableStateFlow<List<LogEventUi>>(emptyList())
    val logs: StateFlow<List<LogEventUi>> = _logs

    /* ---------- TIMELINE ---------- */

    private val _segments = MutableStateFlow<List<LogSegmentUi>>(emptyList())
    val segments: StateFlow<List<LogSegmentUi>> = _segments

    init {
        loadLogs()
    }

    private fun loadLogs() {
        viewModelScope.launch {

            val start = date
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()

            val end = date
                .plusDays(1)
                .atStartOfDay(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli()

            _dayStartMillis.value = start
            _dayEndMillis.value = end

            val entities = db.eldLogDao()
                .observeAll()
                .first()
                .filter { it.timestamp in start until end }
                .sortedBy { it.timestamp }


            val context = getApplication<Application>()

            _logs.value = entities.mapIndexed { index, log ->

                val prev = entities.getOrNull(index - 1)

                val locationText =
                    if (prev != null &&
                        prev.latitude != 0.0 &&
                        prev.longitude != 0.0 &&
                        log.latitude != 0.0 &&
                        log.longitude != 0.0
                    ) {
                        LocationFormatter.format(
                            context,
                            prev.latitude,
                            prev.longitude,
                            log.latitude,
                            log.longitude
                        )
                    } else {
                        "Location unavailable"
                    }

                LogEventUi(
                    timestamp = log.timestamp,
                    state = log.state,
                    speedKmh = log.speedKmh,
                    latitude = log.latitude,
                    longitude = log.longitude,
                    locationText = locationText
                )
            }

            val segments = mutableListOf<LogSegmentUi>()

            for (i in entities.indices) {
                val current = entities[i]
                val next = entities.getOrNull(i + 1)

                segments += LogSegmentUi(
                    startTimeMillis = current.timestamp,
                    endTimeMillis = next?.timestamp ?: end,
                    state = current.state
                )
            }

            _segments.value = segments
        }
    }
}
