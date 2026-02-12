package com.example.elddriver.eld

import com.example.elddriver.db.EldLogEntity
import java.util.concurrent.TimeUnit

data class HosStatus(
    val drivingRemainingMin: Int,
    val dutyRemainingMin: Int,
    val cycleRemainingMin: Int,
    val breakRemainingMin: Int,
    val violated: Boolean
)

object HosCalculator {

    fun calculate(logs: List<EldLogEntity>, now: Long): HosStatus {
        if (logs.isEmpty()) {
            return HosStatus(0, 0, 0, 0, false)
        }

        val sorted = logs.sortedBy { it.timestamp }

        val drivingMin = calculateStateMinutes(sorted, DrivingState.DRIVING, now)
        val dutyMin = calculateDutyWindowMinutes(sorted, now)
        val cycleMin = calculateCycleMinutes(sorted, now)
        val breakDrivingMin = calculateBreakDrivingMinutes(sorted, now)

        val drivingRemaining = (11 * 60 - drivingMin).coerceAtLeast(0)
        val dutyRemaining = (14 * 60 - dutyMin).coerceAtLeast(0)
        val cycleRemaining = (70 * 60 - cycleMin).coerceAtLeast(0)
        val breakRemaining = (8 * 60 - breakDrivingMin).coerceAtLeast(0)

        return HosStatus(
            drivingRemainingMin = drivingRemaining,
            dutyRemainingMin = dutyRemaining,
            cycleRemainingMin = cycleRemaining,
            breakRemainingMin = breakRemaining,
            violated =
                drivingRemaining <= 0 ||
                        dutyRemaining <= 0 ||
                        cycleRemaining <= 0 ||
                        breakRemaining <= 0
        )
    }

    /* ---------- GENERIC STATE DURATION ---------- */

    private fun calculateStateMinutes(
        logs: List<EldLogEntity>,
        state: DrivingState,
        now: Long
    ): Int {
        var totalMillis = 0L

        for (i in logs.indices) {
            val current = logs[i]
            if (current.state != state) continue

            val end =
                logs.getOrNull(i + 1)?.timestamp ?: now

            totalMillis += (end - current.timestamp)
        }

        return (totalMillis / 60000).toInt()
    }

    /* ---------- DUTY WINDOW ---------- */

    private fun calculateDutyWindowMinutes(
        logs: List<EldLogEntity>,
        now: Long
    ): Int {
        val start = findDutyWindowStart(logs)
        return ((now - start) / 60000).toInt()
    }

    private fun findDutyWindowStart(logs: List<EldLogEntity>): Long {
        var restMillis = 0L

        for (i in logs.indices.reversed()) {
            val log = logs[i]
            val prev = logs.getOrNull(i - 1) ?: break

            if (
                log.state == DrivingState.OFF_DUTY ||
                log.state == DrivingState.SLEEPER
            ) {
                restMillis += (log.timestamp - prev.timestamp)
                if (restMillis >= TimeUnit.HOURS.toMillis(10)) {
                    // Duty window starts AFTER this rest
                    return logs.getOrNull(i + 1)?.timestamp ?: log.timestamp
                }
            } else {
                restMillis = 0L
            }
        }

        return logs.first().timestamp
    }

    /* ---------- BREAK ---------- */

    private fun calculateBreakDrivingMinutes(
        logs: List<EldLogEntity>,
        now: Long
    ): Int {
        var drivingMillis = 0L

        for (i in logs.indices.reversed()) {
            val log = logs[i]

            val end =
                logs.getOrNull(i + 1)?.timestamp ?: now

            when (log.state) {
                DrivingState.DRIVING ->
                    drivingMillis += (end - log.timestamp)

                DrivingState.OFF_DUTY,
                DrivingState.SLEEPER ->
                    break

                DrivingState.ON_DUTY -> {
                    // does NOT reset break
                }
            }
        }

        return (drivingMillis / 60000).toInt()
    }

    /* ---------- CYCLE ---------- */

    private fun calculateCycleMinutes(
        logs: List<EldLogEntity>,
        now: Long
    ): Int {
        val windowStart = now - TimeUnit.DAYS.toMillis(8)
        var totalMillis = 0L

        for (i in logs.indices) {
            val log = logs[i]
            if (log.timestamp < windowStart) continue

            val end =
                logs.getOrNull(i + 1)?.timestamp ?: now

            if (
                log.state == DrivingState.ON_DUTY ||
                log.state == DrivingState.DRIVING
            ) {
                totalMillis += (end - log.timestamp)
            }
        }

        return (totalMillis / 60000).toInt()
    }
}
