package com.example.elddriver.ui.inspection

import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun InspectionRow(
    label: String,
    value: String,
    valueColor: Color
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            label,
            color = valueColor.copy(alpha = 0.8f),
            style = MaterialTheme.typography.bodyMedium
        )
        Text(
            value,
            color = valueColor,
            style = MaterialTheme.typography.bodyMedium
        )
    }
}
