package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SvaraDarkColorScheme = darkColorScheme(
    primary = SaffronAmber,
    onPrimary = ObsidianBlack,
    primaryContainer = ElevatedPlum,
    onPrimaryContainer = WarmGold,
    secondary = MintOffline,
    onSecondary = ObsidianBlack,
    secondaryContainer = SlateStage,
    onSecondaryContainer = MintOffline,
    tertiary = ElectricViolet,
    onTertiary = IvoryText,
    background = ObsidianBlack,
    onBackground = IvoryText,
    surface = VelvetCharcoal,
    onSurface = IvoryText,
    surfaceVariant = SlateStage,
    onSurfaceVariant = MutedLavender,
    surfaceContainerLow = VelvetCharcoal,
    surfaceContainer = SlateStage,
    surfaceContainerHigh = ElevatedPlum,
    outline = SubtleOutline,
    error = CrimsonCoral,
    onError = IvoryText
)

private val SvaraShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(36.dp)
)

@Composable
fun SvaraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SvaraDarkColorScheme,
        typography = SvaraTypography,
        shapes = SvaraShapes,
        content = content
    )
}
