package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val CinnmxDarkColorScheme = darkColorScheme(
    primary = AppleBlue,
    onPrimary = AppleTextPrimary,
    primaryContainer = AppleBlueDark,
    onPrimaryContainer = AppleTextPrimary,
    secondary = AppleBlueBright,
    onSecondary = ApplePureBlack,
    secondaryContainer = AppleCardDark,
    onSecondaryContainer = AppleTextPrimary,
    tertiary = AppleGold,
    onTertiary = ApplePureBlack,
    background = ApplePureBlack,
    onBackground = AppleTextPrimary,
    surface = AppleObsidian,
    onSurface = AppleTextPrimary,
    surfaceVariant = AppleElevatedDark,
    onSurfaceVariant = AppleTextSecondary,
    surfaceContainerLowest = ApplePureBlack,
    surfaceContainerLow = AppleObsidian,
    surfaceContainer = AppleElevatedDark,
    surfaceContainerHigh = AppleCardDark,
    surfaceContainerHighest = AppleCardDark,
    outline = AppleGlassStroke,
    error = AppleRed,
    onError = AppleTextPrimary
)

private val CinnmxLightColorScheme = lightColorScheme(
    primary = AppleBlue,
    onPrimary = AppleLightSurface,
    primaryContainer = AppleBlueBright,
    onPrimaryContainer = AppleLightText,
    secondary = AppleBlueDark,
    onSecondary = AppleLightSurface,
    background = AppleLightBg,
    onBackground = AppleLightText,
    surface = AppleLightSurface,
    onSurface = AppleLightText,
    surfaceVariant = AppleLightCard,
    onSurfaceVariant = AppleLightTextSecondary,
    error = AppleRed,
    onError = AppleLightSurface
)

val CinnmxShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun CinnmxTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) CinnmxDarkColorScheme else CinnmxLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = CinnmxTypography,
        shapes = CinnmxShapes,
        content = content
    )
}
