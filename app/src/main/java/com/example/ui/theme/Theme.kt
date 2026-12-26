package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ViquisDarkColorScheme = darkColorScheme(
    primary = TextPrimary,
    onPrimary = ObsidianBlack,
    primaryContainer = SurfaceBubble,
    onPrimaryContainer = TextPrimary,
    secondary = AccentBlue,
    onSecondary = ObsidianBlack,
    secondaryContainer = SurfaceButton,
    onSecondaryContainer = TextPrimary,
    tertiary = ViquisGreen,
    onTertiary = ObsidianBlack,
    background = ObsidianBlack,
    onBackground = TextPrimary,
    surface = SurfaceElevated,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceButton,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = ObsidianBlack,
    surfaceContainerLow = SurfaceSheet,
    surfaceContainer = SurfaceElevated,
    surfaceContainerHigh = SurfaceButton,
    surfaceContainerHighest = SurfaceBubble,
    outline = OutlineHairline,
    outlineVariant = OutlineSubtle,
    error = ErrorOnContainerDark,
    onError = ErrorContainerDark,
    errorContainer = ErrorContainerDark,
    onErrorContainer = ErrorOnContainerDark,
)

private val ViquisShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun ViquisTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = ViquisDarkColorScheme,
        typography = ViquisTypography,
        shapes = ViquisShapes,
        content = content,
    )
}
