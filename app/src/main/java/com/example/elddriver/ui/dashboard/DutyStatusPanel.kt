package com.example.elddriver.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun DutyStatusPanel(
    currentStatus: String,
    enabled: Boolean,
    onStatusSelected: (String) -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {

        Text(
            text = "Change Duty Status",
            style = MaterialTheme.typography.titleSmall
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            val statuses = listOf(
                DutyUiStatus("OFF DUTY", "OFF"),
                DutyUiStatus("SLEEPER", "SB"),
                DutyUiStatus("ON DUTY", "ON")
                // DRIVING intentionally excluded (auto-derived)
            )

            statuses.forEach { status ->

                val selected = currentStatus == status.value
                val isEnabled = enabled && !selected

                OutlinedButton(
                    onClick = { onStatusSelected(status.value) },
                    enabled = isEnabled,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = if (selected)
                            MaterialTheme.colorScheme.primary.copy(alpha = 0.18f)
                        else
                            Color.Transparent,
                        contentColor = if (selected)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.onSurface
                    )
                ) {
                    Text(
                        text = status.shortLabel,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }

        // Context hint (important for audits)
        if (currentStatus == "DRIVING") {
            Text(
                text = "Driving status is set automatically when the vehicle is moving.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private data class DutyUiStatus(
    val value: String,
    val shortLabel: String
)
