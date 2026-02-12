package com.example.elddriver.eld

import android.content.Context
import android.content.SharedPreferences
import android.util.Log

class DrivingStateManager(
    private val prefs: SharedPreferences
) {

    constructor(context: Context) : this(
        context.getSharedPreferences("eld_state", Context.MODE_PRIVATE)
    )

    companion object {
        private const val PREF_LAST_STATE = "eld_last_state"
        private const val PREF_LAST_TS = "eld_last_state_ts"
    }

    private var currentState: DrivingState =
        DrivingState.valueOf(
            prefs.getString(
                PREF_LAST_STATE,
                DrivingState.ON_DUTY.name
            )!!
        )

    private var movingSince: Long? = null
    private var stoppedSince: Long? = null

    /* ---------- THRESHOLDS ---------- */

    private val DRIVE_SPEED_MPH = 5.0
    private val STOP_SPEED_MPH = 3.0

    private val DRIVE_CONFIRM_MS = 30_000L
    private val STOP_CONFIRM_MS = 120_000L

    /* ---------- MANUAL ---------- */

    fun setManualState(state: DrivingState) {
        if (state == currentState) return

        // Manual lock ONLY for OFF / SLEEPER
        if (
            state == DrivingState.OFF_DUTY ||
            state == DrivingState.SLEEPER
        ) {
            Log.d("ELD", "Manual duty set → $state")

            currentState = state
            movingSince = null
            stoppedSince = null

            persistState(System.currentTimeMillis())
        }
    }

    /* ---------- GPS ---------- */

    fun onSpeedUpdate(
        speedKmh: Float,
        timestamp: Long,
        onStateChanged: (DrivingState) -> Unit
    ) {
        val speedMph = speedKmh * 0.621371

        // GPS NEVER overrides these
        if (
            currentState == DrivingState.SLEEPER ||
            currentState == DrivingState.OFF_DUTY
        ) {
            return
        }

        when {
            speedMph >= DRIVE_SPEED_MPH -> {
                stoppedSince = null
                if (movingSince == null) movingSince = timestamp

                if (
                    currentState != DrivingState.DRIVING &&
                    timestamp - movingSince!! >= DRIVE_CONFIRM_MS
                ) {
                    transitionTo(
                        DrivingState.DRIVING,
                        timestamp,
                        onStateChanged
                    )
                }
            }

            speedMph <= STOP_SPEED_MPH -> {
                movingSince = null
                if (stoppedSince == null) stoppedSince = timestamp

                if (
                    currentState == DrivingState.DRIVING &&
                    timestamp - stoppedSince!! >= STOP_CONFIRM_MS
                ) {
                    transitionTo(
                        DrivingState.ON_DUTY,
                        timestamp,
                        onStateChanged
                    )
                }
            }
        }
    }

    /* ---------- INTERNAL ---------- */

    private fun transitionTo(
        newState: DrivingState,
        timestamp: Long,
        onStateChanged: (DrivingState) -> Unit
    ) {
        if (newState == currentState) return

        currentState = newState
        movingSince = null
        stoppedSince = null

        persistState(timestamp)

        Log.d("ELD", "Driving state → $newState")
        onStateChanged(newState)
    }

    private fun persistState(timestamp: Long) {
        prefs.edit()
            .putString(PREF_LAST_STATE, currentState.name)
            .putLong(PREF_LAST_TS, timestamp)
            .apply()
    }

    fun getCurrentState(): DrivingState = currentState
}
