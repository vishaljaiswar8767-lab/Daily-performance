package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = GoBluePrimary,
    onPrimary = GoWhite,
    primaryContainer = GoBlueSoft,
    onPrimaryContainer = GoBlueDeep,
    secondary = GoBlueSky,
    onSecondary = GoWhite,
    secondaryContainer = GoBlueContainer,
    onSecondaryContainer = GoBlueDeep,
    tertiary = Line5Orange,
    onTertiary = GoWhite,
    tertiaryContainer = StatusDevBg,
    onTertiaryContainer = StatusDevText,
    background = GoCanvas,
    onBackground = GoTextPrimary,
    surface = GoWhite,
    onSurface = GoTextPrimary,
    surfaceVariant = GoSurfaceAlt,
    onSurfaceVariant = GoTextSecondary,
    outline = GoBlueOutline,
    outlineVariant = GoBorderSubtle,
)

private val DarkColorScheme = darkColorScheme(
    primary = GoDarkPrimary,
    onPrimary = GoDarkOnPrimary,
    primaryContainer = GoBlueDeep,
    onPrimaryContainer = GoBlueContainer,
    secondary = GoBlueSky,
    onSecondary = GoWhite,
    secondaryContainer = GoDarkSurfaceVariant,
    onSecondaryContainer = GoDarkTextPrimary,
    tertiary = Line5OrangeBright,
    onTertiary = GoTextPrimary,
    tertiaryContainer = StatusDevText,
    onTertiaryContainer = StatusDevBg,
    background = GoDarkBackground,
    onBackground = GoDarkTextPrimary,
    surface = GoDarkSurface,
    onSurface = GoDarkTextPrimary,
    surfaceVariant = GoDarkSurfaceVariant,
    onSurfaceVariant = GoDarkTextSecondary,
    outline = GoBlueOutline.copy(alpha = 0.35f),
    outlineVariant = GoDarkSurfaceVariant,
)

val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun GoLocationTheme(
    darkTheme: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content,
    )
}
