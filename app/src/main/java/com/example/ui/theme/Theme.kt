package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val WarmParchmentLightColorScheme = lightColorScheme(
    primary = DeepForestGreen,
    onPrimary = PureWhite,
    primaryContainer = ForestContainer,
    onPrimaryContainer = DeepForestGreen,
    secondary = SoftEmerald,
    onSecondary = PureWhite,
    secondaryContainer = EmeraldSoftTint,
    onSecondaryContainer = DeepForestGreen,
    tertiary = HeritageGold,
    onTertiary = PureWhite,
    tertiaryContainer = HeritageGoldSoft,
    onTertiaryContainer = HeritageGoldDark,
    background = WarmParchment,
    onBackground = TextForestPrimary,
    surface = PureWhite,
    onSurface = TextForestPrimary,
    surfaceVariant = SecondaryParchment,
    onSurfaceVariant = TextForestMuted,
    outline = ParchmentBorder,
    outlineVariant = SecondaryParchment,
    error = StatusErrorText,
    onError = PureWhite,
    errorContainer = StatusErrorBg,
    onErrorContainer = StatusErrorText
)

val AlMaqraShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AlMaqraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = WarmParchmentLightColorScheme,
        typography = AlMaqraTypography,
        shapes = AlMaqraShapes,
        content = content
    )
}
