package com.vedant.nulllauncher.core.designsystem.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val NullColorScheme = darkColorScheme(
    primary = NullPalette.Accent,
    onPrimary = NullPalette.Base,
    primaryContainer = NullPalette.SurfaceHigh,
    onPrimaryContainer = NullPalette.Ink,
    secondary = NullPalette.InkMuted,
    onSecondary = NullPalette.Base,
    background = NullPalette.Base,
    onBackground = NullPalette.Ink,
    surface = NullPalette.Surface,
    onSurface = NullPalette.Ink,
    surfaceVariant = NullPalette.SurfaceHigh,
    onSurfaceVariant = NullPalette.InkMuted,
    outline = NullPalette.Hairline,
    outlineVariant = NullPalette.Hairline,
    error = NullPalette.Danger,
    onError = NullPalette.Base,
)

private val NullShapes = Shapes(
    extraSmall = RoundedCornerShape(NullRadius.sm),
    small = RoundedCornerShape(NullRadius.sm),
    medium = RoundedCornerShape(NullRadius.md),
    large = RoundedCornerShape(NullRadius.lg),
    extraLarge = RoundedCornerShape(NullRadius.lg),
)

@Composable
fun NullTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = NullColorScheme,
        typography = NullTypography,
        shapes = NullShapes,
        content = content,
    )
}
