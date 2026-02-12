package com.example.elddriver.ui.logs.detail

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.elddriver.eld.DrivingState

@Composable
fun DutyTimeline(
    segments: List<DutySegment>,
    modifier: Modifier = Modifier
        .fillMaxWidth()
        .height(48.dp)
) {
    Canvas(modifier = modifier) {

        val widthPerMinute = size.width / 1440f

        segments.forEach { segment ->

            val color = when (segment.state) {
                DrivingState.DRIVING -> Color(0xFF2E7D32)
                DrivingState.ON_DUTY -> Color(0xFF1565C0)
                DrivingState.SLEEPER -> Color(0xFFF9A825)
                DrivingState.OFF_DUTY -> Color.DarkGray
            }

            drawRect(
                color = color,
                topLeft = androidx.compose.ui.geometry.Offset(
                    x = segment.startMinute * widthPerMinute,
                    y = 0f
                ),
                size = androidx.compose.ui.geometry.Size(
                    width = (segment.endMinute - segment.startMinute) * widthPerMinute,
                    height = size.height
                )
            )
        }
    }
}
