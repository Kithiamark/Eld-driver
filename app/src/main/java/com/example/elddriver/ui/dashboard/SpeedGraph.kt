package com.example.elddriver.ui.dashboard

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.elddriver.ui.theme.BrownDark
import com.example.elddriver.ui.theme.OffWhite
import kotlin.math.max

@Composable
fun SpeedGraph(
    data: List<SpeedPoint>,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = OffWhite),
        elevation = CardDefaults.cardElevation(2.dp),
        modifier = modifier
            .fillMaxWidth()
            .height(180.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(12.dp)
        ) {

            /* ---------- HEADER ---------- */

            Text(
                text = "Speed (km/h)",
                style = MaterialTheme.typography.labelMedium,
                fontSize = 12.sp
            )

            Spacer(Modifier.height(8.dp))

            /* ---------- CONTENT ---------- */

            if (data.size < 2) {
                Text(
                    text = "No speed data available",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                ) {
                    val maxSpeed = max(10.0, data.maxOf { it.speedKmh })
                    val graphHeight = size.height
                    val graphWidth = size.width
                    val stepX = graphWidth / (data.size - 1)

                    // Baseline
                    drawLine(
                        color = Color.LightGray,
                        start = Offset(0f, graphHeight),
                        end = Offset(graphWidth, graphHeight),
                        strokeWidth = 2f
                    )

                    data.zipWithNext().forEachIndexed { index, (a, b) ->
                        val x1 = index * stepX
                        val x2 = (index + 1) * stepX

                        val y1 =
                            graphHeight - (a.speedKmh / maxSpeed).toFloat() * graphHeight
                        val y2 =
                            graphHeight - (b.speedKmh / maxSpeed).toFloat() * graphHeight

                        val lineColor =
                            if (a.speedKmh < 1 && b.speedKmh < 1)
                                Color.Gray
                            else
                                BrownDark

                        drawLine(
                            color = lineColor,
                            start = Offset(x1, y1),
                            end = Offset(x2, y2),
                            strokeWidth = 3.5f
                        )
                    }
                }
            }
        }
    }
}
