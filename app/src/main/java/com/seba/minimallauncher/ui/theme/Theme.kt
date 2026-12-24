package com.seba.minimallauncher.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

val OledBlack = Color(0xFF000000)
val SurfaceElevated = Color(0xFF0E0E11)
val SurfaceHighlight = Color(0xFF1A1A1F)
val BorderHairline = Color(0xFF232329)
val TextPrimary = Color(0xFFF5F5F7)
val TextSecondary = Color(0xFF8E8E93)
val TextMuted = Color(0xFF5A5A60)

private val MinimalDarkColors = darkColorScheme(
    primary = TextPrimary,
    onPrimary = OledBlack,
    background = OledBlack,
    onBackground = TextPrimary,
    surface = SurfaceElevated,
    onSurface = TextPrimary,
    surfaceVariant = SurfaceHighlight,
    onSurfaceVariant = TextSecondary,
    outline = BorderHairline
)

@Composable
fun MinimalLauncherTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = MinimalDarkColors,
        content = content
    )
}
