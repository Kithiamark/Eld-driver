package com.example.elddriver.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HosRecapScreen(
    days: List<HosDayRecap>,
    onBack: () -> Unit
) {
    val formatter = DateTimeFormatter.ofPattern("EEE, MMM d")

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("HOS Recap") },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Back")
                    }
                }
            )
        }
    ) { padding ->

        LazyColumn(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(days) { day ->

                Card {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            day.date.format(formatter),
                            fontWeight = FontWeight.Bold
                        )

                        Text("Driving: ${day.drivingMin / 60}h ${day.drivingMin % 60}m")
                        Text("On Duty: ${day.onDutyMin / 60}h ${day.onDutyMin % 60}m")
                        Text("Total: ${day.totalDutyMin / 60}h ${day.totalDutyMin % 60}m")
                        Text("Cycle Remaining: ${day.cycleRemainingMin / 60}h")

                        if (day.violated) {
                            Text(
                                "⚠ Cycle Limit Exceeded",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
