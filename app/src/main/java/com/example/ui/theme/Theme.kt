package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ColorMixPrimaryContainer = Color(0xFF0E3244)
private val ColorMixSecondaryContainer = Color(0xFF241B4B)
private val ColorMixTertiaryContainer = Color(0xFF3A1846)
private val ColorMixElevatedHigh = Color(0xFF202E4F)
private val ColorMixOutlineVariant = Color(0xFF1C2742)
private val ColorMixErrorContainer = Color(0xFF3F1321)

private val GigGuardDarkColorScheme = darkColorScheme(
    primary = ElectricCyan,
    onPrimary = OnAccentDark,
    primaryContainer = ColorMixPrimaryContainer,
    onPrimaryContainer = ElectricCyan,
    secondary = NeonViolet,
    onSecondary = TextPrimary,
    secondaryContainer = ColorMixSecondaryContainer,
    onSecondaryContainer = NeonVioletSoft,
    tertiary = SubtleMagenta,
    onTertiary = OnAccentDark,
    tertiaryContainer = ColorMixTertiaryContainer,
    onTertiaryContainer = SubtleMagenta,
    background = ObsidianBg,
    onBackground = TextPrimary,
    surface = DeepNavySurface,
    onSurface = TextPrimary,
    surfaceVariant = GlassPanelSurface,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBg,
    surfaceContainerLow = DeepNavySurface,
    surfaceContainer = GlassPanelSurface,
    surfaceContainerHigh = ElevatedCardSurface,
    surfaceContainerHighest = ColorMixElevatedHigh,
    outline = SubtleBorder,
    outlineVariant = ColorMixOutlineVariant,
    error = CoralExpense,
    onError = TextPrimary,
    errorContainer = ColorMixErrorContainer,
    onErrorContainer = CoralExpenseSoft
)

val GigGuardShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun GigGuardTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GigGuardDarkColorScheme,
        typography = Typography,
        shapes = GigGuardShapes,
        content = content
    )
}
