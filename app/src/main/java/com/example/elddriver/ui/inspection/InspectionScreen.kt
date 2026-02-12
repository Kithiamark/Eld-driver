package com.example.elddriver.ui.inspection

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.elddriver.eld.InspectionSummary
import com.example.elddriver.ui.theme.*
import com.example.elddriver.util.formatHms

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun InspectionScreen(
    summary: InspectionSummary?,
    onBack: () -> Unit,
    onCapturePhoto: () -> Unit,
    onExport: () -> Unit
) {
    Scaffold(
        containerColor = OffWhite,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "DOT INSPECTION",
                        color = BrownDark,
                        style = MaterialTheme.typography.titleMedium
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onBack) {
                        Text("Exit", color = BrownDark)
                    }
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            /* 🔒 LOCK BANNER (REUSED COMPONENT) */
            InspectionLockBanner()

            summary?.let { data ->

                /* ---------- HOS SUMMARY ---------- */

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = BrownLight),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {

                        Text(
                            "HOS SUMMARY",
                            style = MaterialTheme.typography.titleSmall,
                            color = OffWhite
                        )

                        Divider(color = OffWhite.copy(alpha = 0.4f))

                        InspectionRow(
                            label = "Current Status",
                            value = data.currentStatus.toString(),
                            valueColor = OffWhite
                        )

                        InspectionRow(
                            label = "Driving Remaining",
                            value = formatHms(data.drivingRemainingSec),
                            valueColor = OffWhite
                        )

                        InspectionRow(
                            label = "Duty Remaining",
                            value = formatHms(data.dutyRemainingMin * 60L),
                            valueColor = OffWhite
                        )

                        if (data.violated) {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "⚠ HOS VIOLATION",
                                color = Color(0xFFFFCDD2),
                                style = MaterialTheme.typography.titleSmall
                            )
                        }
                    }
                }

                /* ---------- EVIDENCE ---------- */

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {

                        Text(
                            "Vehicle Condition Evidence",
                            style = MaterialTheme.typography.titleSmall
                        )

                        Text(
                            "Photos are allowed during inspection",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Button(
                            onClick = onCapturePhoto,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = BrownDark
                            ),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Text("Capture Photo", color = OffWhite)
                        }
                    }
                }
            }

            Spacer(Modifier.weight(1f))

            /* ---------- EXPORT ---------- */

            Button(
                onClick = onExport,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = BrownDark),
                shape = RoundedCornerShape(14.dp)
            ) {
                Text("Export Inspection PDF", color = OffWhite)
            }
        }
    }
}
