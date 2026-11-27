package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightPastelColorScheme = lightColorScheme(
    primary = WarmPeach,
    onPrimary = PureWhite,
    primaryContainer = SoftPeachContainer,
    onPrimaryContainer = DeepCoralText,
    secondary = DeepSage,
    onSecondary = PureWhite,
    secondaryContainer = PastelSage,
    onSecondaryContainer = DeepSage,
    tertiary = DeepSky,
    onTertiary = PureWhite,
    tertiaryContainer = PastelSky,
    onTertiaryContainer = DeepSky,
    background = WarmCream,
    onBackground = InkPrimary,
    surface = PureWhite,
    onSurface = InkPrimary,
    surfaceVariant = SoftCreamSurface,
    onSurfaceVariant = InkSecondary,
    outline = SoftOutline,
    outlineVariant = PastelSageBorder,
    error = WarmPeachDark,
    onError = PureWhite,
    errorContainer = SoftPeachContainer,
    onErrorContainer = DeepCoralText
)

private val DarkWarmColorScheme = darkColorScheme(
    primary = WarmPeach,
    onPrimary = Color(0xFF3E110B),
    primaryContainer = Color(0xFF5E221A),
    onPrimaryContainer = Color(0xFFFFDAD4),
    secondary = Color(0xFF8CC7A8),
    onSecondary = Color(0xFF0E3524),
    secondaryContainer = Color(0xFF1F4735),
    onSecondaryContainer = Color(0xFFC5EBD6),
    tertiary = Color(0xFF9AC8FA),
    onTertiary = Color(0xFF0C3054),
    tertiaryContainer = Color(0xFF1B436E),
    onTertiaryContainer = Color(0xFFD2E7FF),
    background = DarkCreamBg,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceElevated,
    onSurfaceVariant = DarkInkSecondary,
    outline = Color(0xFF4B443E),
    outlineVariant = Color(0xFF3A3530),
    error = Color(0xFFFFB4A9),
    onError = Color(0xFF56150E),
    errorContainer = Color(0xFF742319),
    onErrorContainer = Color(0xFFFFDAD4)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(14.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun RencanakanMasaDepanTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkWarmColorScheme else LightPastelColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
