package com.example.elddriver.ui.inspection

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun InspectionLockBanner() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFFFFF3CD))
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            "INSPECTION MODE ACTIVE — DRIVER INPUT LOCKED",
            color = Color(0xFF856404),
            style = MaterialTheme.typography.labelLarge
        )
    }
}
