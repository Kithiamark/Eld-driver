package com.example.elddriver.ui.logs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.elddriver.ui.logs.model.LogDay
import java.time.format.DateTimeFormatter

@Composable
fun LogDayItem(
    day: LogDay,
    onClick: () -> Unit
) {
    val dateFmt = DateTimeFormatter.ofPattern("EEE, MMM d")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {

            Column {
                Text(
                    day.date.format(dateFmt),
                    fontSize = 16.sp
                )

                Text(
                    "Driving: ${day.totalDrivingMin} min",
                    fontSize = 12.sp
                )

                if (day.hasGpsData) {
                    Text(
                        "Distance: %.1f km".format(day.totalDistanceKm),
                        fontSize = 12.sp
                    )
                }
            }

            if (day.violated) {
                Text(
                        "⚠ Violation detected — tap for details",
                        color = MaterialTheme.colorScheme.error
                    )
                }

            }
        }
    }

