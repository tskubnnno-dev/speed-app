package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val SpeedLightColorScheme = lightColorScheme(
    primary = SpeedNavy,
    onPrimary = SpeedWhite,
    primaryContainer = ColorMixPrimaryContainer,
    onPrimaryContainer = SpeedNavy,
    secondary = SpeedMedicalBlue,
    onSecondary = SpeedWhite,
    secondaryContainer = SpeedMedicalBlueContainer,
    onSecondaryContainer = SpeedNavy,
    tertiary = SpeedSuccessGreen,
    onTertiary = SpeedWhite,
    tertiaryContainer = SpeedSuccessGreenContainer,
    onTertiaryContainer = SpeedNavy,
    error = SpeedSosRed,
    onError = SpeedWhite,
    errorContainer = SpeedSosRedContainer,
    onErrorContainer = SpeedSosRedDark,
    background = SpeedSurfaceGray,
    onBackground = TextPrimary,
    surface = SpeedWhite,
    onSurface = TextPrimary,
    surfaceVariant = SpeedSurfaceGray,
    onSurfaceVariant = TextSecondary,
    outline = SpeedBorder,
    outlineVariant = SpeedDivider
)

private val ColorMixPrimaryContainer
    get() = androidx.compose.ui.graphics.Color(0xFFE3EAF2)

private val SpeedDarkColorScheme = darkColorScheme(
    primary = SpeedBrandOrange,
    onPrimary = SpeedNavyDark,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = DarkTextPrimary,
    secondary = SpeedMedicalBlue,
    onSecondary = SpeedWhite,
    secondaryContainer = androidx.compose.ui.graphics.Color(0xFF193C66),
    onSecondaryContainer = DarkTextPrimary,
    tertiary = SpeedSuccessGreen,
    onTertiary = SpeedWhite,
    tertiaryContainer = androidx.compose.ui.graphics.Color(0xFF134433),
    onTertiaryContainer = DarkTextPrimary,
    error = SpeedSosRed,
    onError = SpeedWhite,
    errorContainer = androidx.compose.ui.graphics.Color(0xFF4A1818),
    onErrorContainer = androidx.compose.ui.graphics.Color(0xFFFFB4AB),
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder,
    outlineVariant = androidx.compose.ui.graphics.Color(0xFF1F3854)
)

val SpeedShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun SpeedTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    // Enterprise light-first aesthetic (#10243A navy + #FFFFFF + #F4F6F8)
    // Dark theme also supported cleanly if toggled
    val colorScheme = if (darkTheme) SpeedDarkColorScheme else SpeedLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = SpeedShapes,
        content = content
    )
}
