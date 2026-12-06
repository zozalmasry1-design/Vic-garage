package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val VicGarageDarkColorScheme = darkColorScheme(
    primary = RacingGold,
    onPrimary = Color(0xFF0A0A0B),
    primaryContainer = RacingGoldSoft,
    onPrimaryContainer = RacingGold,
    secondary = WhatsAppEmerald,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFF143521),
    onSecondaryContainer = WhatsAppEmerald,
    tertiary = RacingGoldDark,
    onTertiary = Color(0xFF0A0A0B),
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = CarbonSurface,
    onSurface = TextPrimary,
    surfaceVariant = CarbonSurfaceElevated,
    onSurfaceVariant = TextMuted,
    outline = CarbonBorder,
    outlineVariant = Color(0xFF26262C),
    error = DangerRed,
    onError = Color.White,
    errorContainer = DangerRedSoft,
    onErrorContainer = DangerRed
)

val VicGarageShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun VicGarageTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = VicGarageDarkColorScheme,
        typography = VicGarageTypography,
        shapes = VicGarageShapes,
        content = content
    )
}
