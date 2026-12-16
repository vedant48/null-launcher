package com.vedant.nulllauncher.core.designsystem.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/**
 * The only place colour, spacing and radius values are defined. Base is the
 * exact black of the Null mark, so the icon and the shell agree.
 */
object NullPalette {
    val Base = Color(0xFF0B0B0B)
    val Surface = Color(0xFF141414)
    val SurfaceHigh = Color(0xFF1C1C1E)
    val Hairline = Color(0xFF2A2A2C)
    val Ink = Color(0xFFF4F4F2)
    val InkMuted = Color(0xFF8C8C90)
    val InkFaint = Color(0xFF5C5C60)
    val Accent = Color(0xFFFFFFFF)
    val Warn = Color(0xFFFFB020)
    val Danger = Color(0xFFFF6B5A)
    val Success = Color(0xFF6FDD9C)
}

object NullSpacing {
    val xxs = 4.dp
    val xs = 8.dp
    val sm = 12.dp
    val md = 16.dp
    val lg = 24.dp
    val xl = 32.dp
    val xxl = 48.dp
}

object NullRadius {
    val sm = 12.dp
    val md = 18.dp
    val lg = 26.dp
    val pill = 100.dp
}
