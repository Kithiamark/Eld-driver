package com.example.elddriver.ui.logs.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.elddriver.db.EldLogEntity
import com.example.elddriver.eld.DrivingState
import java.time.Instant
import java.time.ZoneId

@Composable
fun HosTimelineGraph(
    logs: List<EldLogEntity>,
    modifier: Modifier = Modifier
) {
    val rowHeight = 40f
    val totalWidthMinutes = 24 * 60f

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height((rowHeight * 4).dp)
    ) {

        val widthPerMinute = size.width / totalWidthMinutes

        fun yFor(state: DrivingState): Float =
            when (state) {
                DrivingState.OFF_DUTY -> 0f
                DrivingState.SLEEPER -> rowHeight
                DrivingState.DRIVING -> rowHeight * 2
                DrivingState.ON_DUTY -> rowHeight * 3
            }

        // Draw horizontal grid lines
        repeat(5) { i ->
            drawLine(
                color = Color.LightGray,
                start = Offset(0f, i * rowHeight),
                end = Offset(size.width, i * rowHeight),
                strokeWidth = 1f
            )
        }

        logs.forEach { log ->
            val localTime = Instant.ofEpochMilli(log.timestamp)
                .atZone(ZoneId.systemDefault())
                .toLocalTime()

            val minuteOfDay =
                localTime.hour * 60 + localTime.minute

            drawRect(
                color = when (log.state) {
                    DrivingState.DRIVING -> Color(0xFF2E7D32)
                    DrivingState.ON_DUTY -> Color(0xFF1565C0)
                    DrivingState.SLEEPER -> Color(0xFF6A1B9A)
                    DrivingState.OFF_DUTY -> Color.DarkGray
                },
                topLeft = Offset(
                    x = minuteOfDay * widthPerMinute,
                    y = yFor(log.state)
                ),
                size = androidx.compose.ui.geometry.Size(
                    width = widthPerMinute * 5, // 5-minute block
                    height = rowHeight
                )
            )
        }
    }
}
