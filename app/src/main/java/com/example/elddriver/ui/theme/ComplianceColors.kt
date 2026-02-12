package com.example.elddriver.ui.theme

import androidx.compose.ui.graphics.Color

fun remainingColor(minutesRemaining: Int): Color = when {
    minutesRemaining <= 0 -> RedViolation
    minutesRemaining <= 120 -> YellowWarn
    else -> GreenSafe
}
