package com.example.elddriver.ui.logs.detail

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.elddriver.ui.logs.model.LogDay
import com.example.elddriver.ui.theme.*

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
                title = {
                    Text(
                        "Logs (Last 14 Days)",
                        color = BrownDark,
                        style = MaterialTheme.typography.titleMedium
                    )
                },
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
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            if (days.isEmpty()) {
                Text(
                    "No logs available",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                return@Column
            }

            days.forEach { day ->
                LogDayCard(
                    day = day,
                    onClick = { onOpenDay(day) }
                )
            }
        }
    }
}

/* ---------- DAY CARD ---------- */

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
            containerColor = if (day.violated)
                MaterialTheme.colorScheme.errorContainer
            else
                BrownLight
        ),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {

        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    day.date.toString(),
                    style = MaterialTheme.typography.titleSmall
                )

                if (day.violated) {
                    AssistChip(
                        onClick = {},
                        enabled = false,
                        label = {
                            Text(
                                "Violation",
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        },
                        colors = AssistChipDefaults.assistChipColors(
                            containerColor = MaterialTheme.colorScheme.error
                        )
                    )
                }
            }

            Divider(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f))

            Text(
                "Driving Time: ${day.totalDrivingMin} min",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
