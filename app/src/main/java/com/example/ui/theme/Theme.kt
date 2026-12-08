package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val DarkEmeraldSilkGlassColorScheme = darkColorScheme(
    primary = CreamBeige,
    onPrimary = DarkEmerald,
    primaryContainer = OliveGreen,
    onPrimaryContainer = CreamBeige,
    secondary = ChampagneGold,
    onSecondary = DarkEmerald,
    secondaryContainer = SmokedSheetSurfaceElevated,
    onSecondaryContainer = CreamBeige,
    tertiary = OliveLuminance,
    onTertiary = CreamBeige,
    tertiaryContainer = EmeraldDepthMid,
    onTertiaryContainer = CreamBeige,
    background = DarkEmerald,
    onBackground = PureWhite,
    surface = SmokedSheetSurface,
    onSurface = PureWhite,
    surfaceVariant = SmokedSheetSurfaceElevated,
    onSurfaceVariant = OnGlassInkMuted,
    surfaceContainerLowest = DarkEmerald,
    surfaceContainerLow = SmokedSheetSurface,
    surfaceContainer = EmeraldDepthMid,
    surfaceContainerHigh = SmokedSheetSurfaceElevated,
    surfaceContainerHighest = OliveGreen,
    outline = GlassBorderCream,
    outlineVariant = CreamBeige.copy(alpha = 0.18f),
    error = StatusErrorText,
    onError = DarkEmerald,
    errorContainer = StatusErrorBg,
    onErrorContainer = StatusErrorText
)

val AlMaqraShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AlMaqraTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkEmeraldSilkGlassColorScheme,
        typography = AlMaqraTypography,
        shapes = AlMaqraShapes,
        content = content
    )
}
