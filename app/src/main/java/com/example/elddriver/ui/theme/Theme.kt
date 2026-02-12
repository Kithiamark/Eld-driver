package com.example.elddriver.ui.theme

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.shape.RoundedCornerShape


private val colorScheme = lightColorScheme(
    primary = BrownPrimary,
    secondary = BrownSecondary,
    background = WhiteBackground,
    surface = OffWhite,
    onPrimary = Color.White,
    onSurface = BrownPrimary
)

@Composable
fun ELDDriverTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colorScheme,
        shapes = Shapes(
            extraSmall = RoundedCornerShape(8.dp),
            small = RoundedCornerShape(12.dp),
            medium = RoundedCornerShape(16.dp),
            large = RoundedCornerShape(24.dp),
            extraLarge = RoundedCornerShape(28.dp)
        ),
        typography = Typography(),
        content = content
    )
}
