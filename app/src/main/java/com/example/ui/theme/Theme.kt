package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val AlphaDarkColorScheme = darkColorScheme(
    primary = AlphaCrimsonBright,
    onPrimary = AlphaTextPrimary,
    primaryContainer = AlphaCrimsonContainer,
    onPrimaryContainer = AlphaTextPrimary,
    secondary = AlphaGold,
    onSecondary = AlphaObsidian,
    secondaryContainer = AlphaGoldContainer,
    onSecondaryContainer = AlphaGold,
    tertiary = AlphaLiveCyan,
    onTertiary = AlphaObsidian,
    tertiaryContainer = AlphaLiveContainer,
    onTertiaryContainer = AlphaLiveCyan,
    background = AlphaObsidian,
    onBackground = AlphaTextPrimary,
    surface = AlphaSurface,
    onSurface = AlphaTextPrimary,
    surfaceVariant = AlphaSurfaceElevated,
    onSurfaceVariant = AlphaTextSecondary,
    surfaceContainerHigh = AlphaSurfaceHigh,
    outline = AlphaOutline,
    error = androidx.compose.ui.graphics.Color(0xFFEF4444),
    onError = AlphaTextPrimary
)

private val AlphaShapes = Shapes(
    small = RoundedCornerShape(8.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun AlphaPlusTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = AlphaDarkColorScheme,
        typography = Typography,
        shapes = AlphaShapes,
        content = content
    )
}
