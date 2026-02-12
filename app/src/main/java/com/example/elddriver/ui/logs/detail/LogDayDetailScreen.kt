package com.example.elddriver.ui.logs.detail

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LogDayDetailScreen(
    viewModel: LogDayDetailViewModel,
    onBack: () -> Unit
) {
    val logs by viewModel.logs.collectAsState()
    val segments by viewModel.segments.collectAsState()

    // These SHOULD come from the ViewModel
    val dayStartMillis by viewModel.dayStartMillis.collectAsState()
    val dayEndMillis by viewModel.dayEndMillis.collectAsState()

    val timeFormat = remember {
        SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Logs — ${viewModel.date}") },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            /* ---------- HOS TIMELINE GRAPH ---------- */

            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.large,
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            "HOS Timeline",
                            style = MaterialTheme.typography.titleSmall
                        )

                        LogTimeline(
                            segments = segments,
                            dayStartMillis = dayStartMillis,
                            dayEndMillis = dayEndMillis
                        )
                    }
                }
            }

            /* ---------- EVENT LIST HEADER ---------- */

            item {
                Text(
                    "Event Details",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            /* ---------- LOG EVENTS ---------- */

            items(logs) { log ->
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    elevation = CardDefaults.cardElevation(1.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            timeFormat.format(Date(log.timestamp)),
                            style = MaterialTheme.typography.labelMedium
                        )
                        Text("Status: ${log.state}")
                        Text("Speed: ${log.speedKmh} km/h")
                    }
                }
            }
        }
    }
}
