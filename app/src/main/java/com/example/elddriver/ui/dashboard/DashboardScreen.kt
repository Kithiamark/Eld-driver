package com.example.elddriver.ui.dashboard

import androidx.compose.animation.core.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.elddriver.session.DriverSession
import com.example.elddriver.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    minutesRemaining: Int,
    dutyLabel: String,
    isDriving: Boolean,
    speedHistory: List<SpeedPoint>,
    path: List<Pair<Double, Double>>,
    hosClocks: List<HosClockState>,
    session: DriverSession,
    inspectionActive: Boolean,
    onInspect: () -> Unit,
    onHosRecap: () -> Unit,
    onOpenLogs: () -> Unit,
    onOpenSettings: () -> Unit,
    onLogout: () -> Unit,
    onSleep: () -> Unit,
    onDutyChange: (String) -> Unit
) {

    Scaffold(
        containerColor = OffWhite,

        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "${session.fullName ?: "Driver"} • ${session.plateNumber ?: "No Vehicle"}",
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Medium,
                        color = BrownDark
                    )
                },
                actions = {
                    TextButton(
                        onClick = onLogout,
                        enabled = !inspectionActive
                    ) {
                        Text("Logout", color = BrownDark)
                    }

                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Settings",
                            tint = BrownDark
                        )
                    }
                }
            )
        },

        bottomBar = {
            DashboardActions(
                isDriving = isDriving,
                inspectionActive = inspectionActive,
                onInspect = onInspect,
                onSleep = onSleep,
                onOpenLogs = onOpenLogs
            )
        }
    ) { padding ->

        val bottomInset = padding.calculateBottomPadding()

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    top = padding.calculateTopPadding()
                ),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(
                bottom = bottomInset + 24.dp
            )
        ) {

            /* ---------- PRIMARY CLOCK ---------- */

            item {
                PrimaryClockCard(
                    minutesRemaining = minutesRemaining,
                    label =
                        if (isDriving)
                            "DRIVING REMAINING"
                        else
                            "DUTY REMAINING",
                    isDriving = isDriving
                )
            }

            /* ---------- HOS CLOCKS ---------- */

            item {
                HosClocksPanel(clocks = hosClocks)
            }

            /* ---------- HOS RECAP ---------- */

            item {
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    TextButton(onClick = onHosRecap) {
                        Text("View HOS Recap", color = BrownDark)
                    }
                }
            }

            /* ---------- DUTY STATUS ---------- */

            item {
                DutyStatusPanel(
                    currentStatus = dutyLabel,
                    enabled = !inspectionActive,
                    onStatusSelected = onDutyChange
                )
            }

            /* ---------- SPEED GRAPH ---------- */

            item {
                SpeedGraph(speedHistory)
            }

            /* ---------- MAP ---------- */

            item {
                Card(
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                ) {
                    MapPreview(path = path)
                }
            }
        }
    }
}

@Composable
fun PrimaryClockCard(
    minutesRemaining: Int,
    label: String,
    isDriving: Boolean
) {
    val hours = (minutesRemaining / 60).coerceAtLeast(0)
    val minutes = (minutesRemaining % 60).coerceAtLeast(0)

    Card(
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = BrownLight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    "%02d".format(hours),
                    fontSize = 56.sp,
                    fontWeight = FontWeight.Bold,
                    color = OffWhite
                )
                Text(" : ", fontSize = 44.sp, color = OffWhite)
                Text(
                    "%02d".format(minutes),
                    fontSize = 28.sp,
                    color = OffWhite
                )
            }

            Spacer(Modifier.height(12.dp))
            DrivingIndicator(isDriving)
            Spacer(Modifier.height(10.dp))

            Surface(
                shape = RoundedCornerShape(50),
                color = BrownDark
            ) {
                Text(
                    label,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp),
                    color = OffWhite,
                    fontSize = 14.sp
                )
            }
        }
    }
}

@Composable
fun DrivingIndicator(isDriving: Boolean) {

    val alpha by animateFloatAsState(
        targetValue = if (isDriving) 1f else 0.4f,
        animationSpec =
            if (isDriving)
                infiniteRepeatable(
                    animation = tween(800),
                    repeatMode = RepeatMode.Reverse
                )
            else
                tween(300),
        label = "drivingPulse"
    )

    Surface(
        shape = RoundedCornerShape(50),
        color = if (isDriving) Color(0xFF2E7D32) else Color.Gray,
        modifier = Modifier.alpha(alpha)
    ) {
        Text(
            if (isDriving) "DRIVING" else "NOT MOVING",
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
            color = Color.White,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun DashboardActions(
    isDriving: Boolean,
    inspectionActive: Boolean,
    onInspect: () -> Unit,
    onSleep: () -> Unit,
    onOpenLogs: () -> Unit
) {
    Surface(
        tonalElevation = 3.dp,
        shadowElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Button(
                onClick = onInspect,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
            ) {
                Text("DOT INSPECTION")
            }

            Button(
                onClick = onSleep,
                enabled = !isDriving && !inspectionActive,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("SLEEP")
            }

            OutlinedButton(
                onClick = onOpenLogs,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text("VIEW LOGS")
            }
        }
    }
}
