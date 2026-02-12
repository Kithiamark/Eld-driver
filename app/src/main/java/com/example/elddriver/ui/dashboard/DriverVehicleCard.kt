package com.example.elddriver.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.elddriver.ui.theme.*
import com.example.elddriver.session.DriverSession

@Composable
fun DriverVehicleCard(
    session: DriverSession,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = BrownLight),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(20.dp)) {

            Text(
                text = session.fullName ?: "Driver",
                style = MaterialTheme.typography.titleMedium,
                color = OffWhite
            )

            Spacer(Modifier.height(6.dp))

            Text(
                text = "License: ${session.licenseNumber ?: "—"}",
                color = OffWhite.copy(alpha = 0.85f)
            )

            Divider(
                modifier = Modifier.padding(vertical = 12.dp),
                color = OffWhite.copy(alpha = 0.3f)
            )

            Text(
                text = "Vehicle",
                style = MaterialTheme.typography.labelMedium,
                color = OffWhite.copy(alpha = 0.7f)
            )

            Text(
                text = session.plateNumber ?: "Not Assigned",
                style = MaterialTheme.typography.titleMedium,
                color = OffWhite
            )

            if (session.vin != null) {
                Text(
                    text = "VIN ${session.vin}",
                    color = OffWhite.copy(alpha = 0.75f)
                )
            }
        }
    }
}
