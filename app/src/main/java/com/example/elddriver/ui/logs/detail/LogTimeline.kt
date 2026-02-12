package com.example.elddriver.ui.logs.detail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.elddriver.eld.DrivingState
import com.example.elddriver.ui.logs.model.LogSegmentUi
import java.util.concurrent.TimeUnit

@Composable
fun LogTimeline(
    segments: List<LogSegmentUi>,
    dayStartMillis: Long,
    dayEndMillis: Long
) {
    val totalDuration = (dayEndMillis - dayStartMillis).coerceAtLeast(1L)

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        /* ---------- TIMELINE BAR ---------- */

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(36.dp)
                .background(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = RoundedCornerShape(8.dp)
                )
                .padding(2.dp)
        ) {

            segments.forEach { seg ->
                val duration =
                    (seg.endTimeMillis - seg.startTimeMillis)
                        .coerceAtLeast(0L)

                val fraction = duration.toFloat() / totalDuration.toFloat()

                if (fraction > 0f) {
                    Box(
                        modifier = Modifier
                            .weight(fraction)
                            .fillMaxHeight()
                            .background(
                                color = colorForState(seg.state),
                                shape = RoundedCornerShape(6.dp)
                            )
                    )
                }
            }
        }

        /* ---------- HOUR TICKS ---------- */

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            for (hour in 0..24 step 6) {
                Text(
                    text = "%02d:00".format(hour),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        /* ---------- LEGEND ---------- */

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TimelineLegendItem("Driving", DrivingState.DRIVING)
            TimelineLegendItem("On Duty", DrivingState.ON_DUTY)
            TimelineLegendItem("Sleeper", DrivingState.SLEEPER)
            TimelineLegendItem("Off Duty", DrivingState.OFF_DUTY)
        }
    }
}

/* ---------- LEGEND ITEM ---------- */

@Composable
private fun TimelineLegendItem(
    label: String,
    state: DrivingState
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .background(
                    color = colorForState(state),
                    shape = RoundedCornerShape(2.dp)
                )
        )
        Text(
            label,
            fontSize = 11.sp,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}

/* ---------- STATE COLORS ---------- */

private fun colorForState(state: DrivingState): Color =
    when (state) {
        DrivingState.DRIVING -> Color(0xFF2E7D32)   // Green
        DrivingState.ON_DUTY -> Color(0xFFF9A825)   // Amber
        DrivingState.SLEEPER -> Color(0xFF1565C0)   // Blue
        DrivingState.OFF_DUTY -> Color.DarkGray
    }
