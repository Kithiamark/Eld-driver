package com.example.elddriver.ui.logs

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.elddriver.ui.logs.model.LogDay
import com.example.elddriver.ui.theme.*
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogsScreen(
    days: List<LogDay>,
    onOpenDay: (LogDay) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        containerColor = OffWhite,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Logs (Last 14 Days)", color = BrownDark) },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back", color = BrownDark)
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            days.forEach { day ->
                LogDayCard(
                    day = day,
                    onClick = { onOpenDay(day) }
                )
            }
        }
    }
}

@Composable
private fun LogDayCard(
    day: LogDay,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor =
                if (day.violated)
                    MaterialTheme.colorScheme.errorContainer
                else
                    StatusSafe
        ),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            /* ---------- DATE ---------- */

            Text(
                text = day.date.format(
                    DateTimeFormatter.ofPattern("EEEE, MMM d")
                ),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium
            )

            /* ---------- DRIVING + DISTANCE ---------- */

            Text(
                text =
                    "Driving: ${formatMinutes(day.totalDrivingMin)}" +
                            " • ${"%.1f".format(day.totalDistanceKm)} km",
                style = MaterialTheme.typography.bodySmall
            )

            /* ---------- LOCATIONS ---------- */

            if (day.hasGpsData) {
                Text(
                    text =
                        "Start: ${day.startLocation ?: "Unknown"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text =
                        "End: ${day.endLocation ?: "Unknown"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "No GPS location data",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            /* ---------- VIOLATION ---------- */

            if (day.violated) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = "⚠ Hours of Service Violation",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

/* ---------- HELPERS ---------- */

private fun formatMinutes(min: Int): String {
    val h = min / 60
    val m = min % 60
    return if (h > 0) "${h}h ${m}m" else "${m}m"
}
