package com.example.elddriver.ui.dashboard

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.elddriver.ui.theme.*
import com.example.elddriver.ui.theme.remainingColor

@Composable
fun RemainingTimeCard(
    minutesRemaining: Int,
    dutyLabel: String
) {
    val hours = (minutesRemaining / 60).coerceAtLeast(0)
    val minutes = (minutesRemaining % 60).coerceAtLeast(0)
    val color = remainingColor(minutesRemaining)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        shape = RoundedCornerShape(28.dp),
        colors = CardDefaults.cardColors(containerColor = OffWhite),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = dutyLabel,
                fontSize = 18.sp,
                color = BrownDark,
                fontWeight = FontWeight.Medium
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "%02d".format(hours),
                    fontSize = 64.sp,
                    fontWeight = FontWeight.Bold,
                    color = color
                )

                Text(
                    text = ":%02d".format(minutes),
                    fontSize = 28.sp,
                    modifier = Modifier.padding(bottom = 8.dp),
                    color = color
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Remaining",
                fontSize = 14.sp,
                color = BrownPrimary
            )
        }
    }
}
