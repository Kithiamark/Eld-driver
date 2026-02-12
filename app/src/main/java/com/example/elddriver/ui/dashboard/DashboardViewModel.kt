package com.example.elddriver.ui.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.compose.ui.graphics.Color
import com.example.elddriver.db.EldDatabase
import com.example.elddriver.db.EldLogEntity
import com.example.elddriver.eld.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.UUID

data class SpeedPoint(
    val timestamp: Long,
    val speedKmh: Double
)

class DashboardViewModel(
    private val db: EldDatabase
) : ViewModel() {

    /* ---------- TIME TICK (MINUTE-BASED) ---------- */

    private val nowFlow: Flow<Long> = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(60_000) // minute precision = stable clocks
        }
    }

    /* ---------- HEADER CLOCK ---------- */

    private val _minutesRemaining = MutableStateFlow(0)
    val minutesRemaining: StateFlow<Int> = _minutesRemaining

    /* ---------- HOS CLOCKS ---------- */

    private val _hosClocks = MutableStateFlow<List<HosClockState>>(emptyList())
    val hosClocks: StateFlow<List<HosClockState>> = _hosClocks

    /* ---------- DUTY ---------- */

    private val _dutyLabel = MutableStateFlow("OFF DUTY")
    val dutyLabel: StateFlow<String> = _dutyLabel

    private val _isDriving = MutableStateFlow(false)
    val isDriving: StateFlow<Boolean> = _isDriving

    /* ---------- SPEED & MAP ---------- */

    private val _speedHistory = MutableStateFlow<List<SpeedPoint>>(emptyList())
    val speedHistory: StateFlow<List<SpeedPoint>> = _speedHistory

    private val _path = MutableStateFlow<List<Pair<Double, Double>>>(emptyList())
    val path: StateFlow<List<Pair<Double, Double>>> = _path

    init {
        observeHos()
        observeLatestLog()
        observePath()
        observeSpeedHistory()
    }

    /* ---------- HOS ---------- */

    private fun observeHos() {
        viewModelScope.launch {
            combine(
                db.eldLogDao().observeAll(),
                nowFlow
            ) { logs: List<EldLogEntity>, now: Long ->
                if (logs.isEmpty()) null
                else HosCalculator.calculate(logs, now)
            }
                .filterNotNull()
                .collect { status ->
                    updateHosState(status)
                }
        }
    }

    val inspectionActive: StateFlow<Boolean> =
        InspectionModeManager.inspectionActive
            .stateIn(
                viewModelScope,
                SharingStarted.WhileSubscribed(5_000),
                false
            )


    private fun updateHosState(status: HosStatus) {

        val activeLabel =
            when {
                _isDriving.value && status.drivingRemainingMin > 0 -> "Drive"
                status.breakRemainingMin > 0 -> "Break"
                status.dutyRemainingMin > 0 -> "Shift"
                else -> null
            }

        _hosClocks.value = listOf(
            HosClockState(
                label = "Break",
                remainingMinutes = status.breakRemainingMin,
                totalMinutes = 8 * 60,
                active = activeLabel == "Break",
                baseColor = Color(0xFF1976D2)
            ),
            HosClockState(
                label = "Drive",
                remainingMinutes = status.drivingRemainingMin,
                totalMinutes = 11 * 60,
                active = activeLabel == "Drive",
                baseColor = Color(0xFF388E3C)
            ),
            HosClockState(
                label = "Shift",
                remainingMinutes = status.dutyRemainingMin,
                totalMinutes = 14 * 60,
                active = activeLabel == "Shift",
                baseColor = Color(0xFF1565C0)
            ),
            HosClockState(
                label = "Cycle",
                remainingMinutes = status.cycleRemainingMin,
                totalMinutes = 70 * 60,
                active = false,
                baseColor = Color.DarkGray
            )
        )

        _minutesRemaining.value = status.dutyRemainingMin
    }

    /* ---------- DUTY OBSERVER ---------- */

    private fun observeLatestLog() {
        viewModelScope.launch {
            db.eldLogDao()
                .observeLatest()
                .filterNotNull()
                .collect { log ->
                    when (log.state) {
                        DrivingState.DRIVING -> {
                            _dutyLabel.value = "DRIVING"
                            _isDriving.value = true
                        }
                        DrivingState.SLEEPER -> {
                            _dutyLabel.value = "SLEEPER"
                            _isDriving.value = false
                        }
                        DrivingState.ON_DUTY -> {
                            _dutyLabel.value = "ON DUTY"
                            _isDriving.value = false
                        }
                        DrivingState.OFF_DUTY -> {
                            _dutyLabel.value = "OFF DUTY"
                            _isDriving.value = false
                        }
                    }
                }
        }
    }

    /* ---------- MAP ---------- */

    private fun observePath() {
        viewModelScope.launch {
            db.eldLogDao()
                .observeAll()
                .collect { logs: List<EldLogEntity> ->
                    _path.value = logs
                        .filter { it.latitude != 0.0 && it.longitude != 0.0 }
                        .map { it.latitude to it.longitude }
                }
        }
    }

    /* ---------- MANUAL DUTY CHANGE ---------- */

    fun changeDutyStatus(label: String) {
        // 🔒 Inspection lock
        if (inspectionActive.value) return

        // 🔒 DRIVING can NEVER be user-selected
        if (label == "DRIVING") return

        viewModelScope.launch {

            val newState = when (label) {
                "ON DUTY" -> DrivingState.ON_DUTY
                "SLEEPER" -> DrivingState.SLEEPER
                else -> DrivingState.OFF_DUTY
            }

            // Notify GPS/state service
            EldServiceBridge.setManualState(newState)

            // Avoid duplicate logs
            val latest = db.eldLogDao()
                .observeLatest()
                .firstOrNull()

            if (latest?.state == newState) return@launch

            db.eldLogDao().insert(
                EldLogEntity(
                    timestamp = System.currentTimeMillis(),
                    latitude = latest?.latitude ?: 0.0,
                    longitude = latest?.longitude ?: 0.0,
                    speedKmh = 0.0,
                    state = newState,

                    // ✅ REQUIRED
                    eventType = EldEventType.DUTY_STATUS,
                    eventSource = EldEventSource.DRIVER,

                    clientEventId = UUID.randomUUID().toString(),
                    synced = false
                )
            )
        }
    }


    /* ---------- SPEED ---------- */

    private fun observeSpeedHistory() {
        viewModelScope.launch {
            db.eldLogDao()
                .observeAll()
                .collect { logs: List<EldLogEntity> ->
                    val since = System.currentTimeMillis() - (30 * 60 * 1000)
                    _speedHistory.value = logs
                        .filter { it.timestamp >= since }
                        .map { SpeedPoint(it.timestamp, it.speedKmh) }
                }
        }
    }
}
