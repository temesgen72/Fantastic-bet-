package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val FantasticDarkColorScheme = darkColorScheme(
    primary = EmeraldPrimary,
    onPrimary = TextOnEmerald,
    primaryContainer = EmeraldDark,
    onPrimaryContainer = EmeraldBright,
    secondary = GoldAccent,
    onSecondary = TextOnGold,
    secondaryContainer = GoldDark,
    onSecondaryContainer = GoldBright,
    tertiary = SkyInfo,
    onTertiary = ObsidianDeep,
    tertiaryContainer = SkySoft,
    onTertiaryContainer = SkyInfo,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = SurfaceElevated,
    onSurface = TextPrimary,
    surfaceVariant = CardSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianDeep,
    surfaceContainerLow = SurfaceElevated,
    surfaceContainer = CardSurface,
    surfaceContainerHigh = CardSurfaceAlt,
    surfaceContainerHighest = CardSurfaceHover,
    outline = BorderGlow,
    outlineVariant = BorderSubtle,
    error = CrimsonAlert,
    onError = TextPrimary,
    errorContainer = CrimsonSoft,
    onErrorContainer = CrimsonAlert
)

val FantasticShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(26.dp)
)

@Composable
fun FantasticBetTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = FantasticDarkColorScheme,
        typography = FantasticTypography,
        shapes = FantasticShapes,
        content = content
    )
}
