package com.example.elddriver.ui.dashboard

import androidx.compose.ui.graphics.Color


data class HosClockState(
    val label: String,
    val remainingMinutes: Int,

    val totalMinutes: Int,

    val active: Boolean,

    val baseColor: Color,

    val warningThresholdMinutes: Int = 60
) {


    val safeRemainingMinutes: Int
        get() = remainingMinutes.coerceAtLeast(0)

    val safeTotalMinutes: Int
        get() = totalMinutes.coerceAtLeast(1)


    val progress: Float
        get() = (
                safeRemainingMinutes.toFloat() /
                        safeTotalMinutes.toFloat()
                ).coerceIn(0f, 1f)


    val severity: HosSeverity
        get() = when {
            safeRemainingMinutes <= 0 ->
                HosSeverity.VIOLATION

            safeRemainingMinutes <= warningThresholdMinutes ->
                HosSeverity.WARNING

            else ->
                HosSeverity.NORMAL
        }

    // DISPLAY COLOR

    val displayColor: Color
        get() = when (severity) {
            HosSeverity.NORMAL ->
                baseColor

            HosSeverity.WARNING ->
                Color(0xFFF57C00) // amber

            HosSeverity.VIOLATION ->
                Color(0xFFD32F2F) // red
        }

    // TEXT

    val formattedTime: String
        get() {
            val h = safeRemainingMinutes / 60
            val m = safeRemainingMinutes % 60
            return "%02d:%02d".format(h, m)
        }

    // FLAGS

    val isExpired: Boolean
        get() = severity == HosSeverity.VIOLATION
}

enum class HosSeverity {
    NORMAL,
    WARNING,
    VIOLATION
}
