package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection

private val FishingColorScheme = darkColorScheme(
    primary = SunlitTurquoise,
    onPrimary = OceanMidnight,
    primaryContainer = OceanCardElevated,
    onPrimaryContainer = SeaFoam,
    secondary = CoralGold,
    onSecondary = OceanMidnight,
    secondaryContainer = Color(0xFF4C3500),
    onSecondaryContainer = Color(0xFFFFE599),
    tertiary = EmeraldSuccess,
    onTertiary = OceanMidnight,
    background = OceanMidnight,
    onBackground = SeaFoam,
    surface = OceanDeep,
    onSurface = SeaFoam,
    surfaceVariant = OceanCard,
    onSurfaceVariant = MistText,
    error = CoralDanger,
    onError = Color.White,
    outline = Color(0xFF2B6A9C)
)

@Composable
fun FishingMasterTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = FishingColorScheme,
            typography = AppTypography,
            content = content
        )
    }
}
