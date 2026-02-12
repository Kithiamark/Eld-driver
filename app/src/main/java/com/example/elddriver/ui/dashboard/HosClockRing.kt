package com.example.elddriver.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun HosClockRing(
    state: HosClockState,
    modifier: Modifier = Modifier
) {
    val total = state.totalMinutes.coerceAtLeast(1)
    val remaining = state.remainingMinutes.coerceAtLeast(0)

    val progress =
        (remaining.toFloat() / total.toFloat())
            .coerceIn(0f, 1f)

    val ringColor = state.displayColor

    Box(
        modifier = modifier.size(128.dp),
        contentAlignment = Alignment.Center
    ) {

        Canvas(modifier = Modifier.fillMaxSize()) {

            val strokeWidth = 10.dp.toPx()
            val radius = min(size.width, size.height) / 2f
            val center = Offset(size.width / 2, size.height / 2)

            val stroke = Stroke(
                width = strokeWidth,
                cap = StrokeCap.Round
            )

            //BACKGROUND RING

            drawArc(
                color = ringColor.copy(alpha = 0.15f),
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                style = stroke
            )

            //PROGRESS RING

            if (progress > 0f) {
                drawArc(
                    color = ringColor,
                    startAngle = -90f,
                    sweepAngle = 360f * progress,
                    useCenter = false,
                    style = stroke
                )
            }

            //ACTIVE DOT

            if (state.active && progress > 0f) {
                val angleRad =
                    Math.toRadians((360f * progress - 90f).toDouble())

                val dotRadius = radius - strokeWidth / 2

                drawCircle(
                    color = ringColor,
                    radius = 5.dp.toPx(),
                    center = Offset(
                        x = center.x + dotRadius * cos(angleRad).toFloat(),
                        y = center.y + dotRadius * sin(angleRad).toFloat()
                    )
                )
            }
        }

        //LABEL

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = formatMinutes(remaining),
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )

            Text(
                text = state.label.uppercase(),
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

// TIME FORMAT

private fun formatMinutes(minutes: Int): String {
    val safe = minutes.coerceAtLeast(0)
    val h = safe / 60
    val m = safe % 60
    return "%02d:%02d".format(h, m)
}
