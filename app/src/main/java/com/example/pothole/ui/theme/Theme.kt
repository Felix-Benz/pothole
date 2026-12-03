package com.example.pothole.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// The design only has a light theme, and we don't use Android 12+ "dynamic color"
// because it would replace our greens with colors taken from the phone's wallpaper.
private val PotholeColorScheme = lightColorScheme(
    primary = Teal,
    onPrimary = CardWhite,
    secondary = ForestGreen,
    onSecondary = CardWhite,
    tertiary = Lime,
    onTertiary = ForestGreen,
    background = Background,
    onBackground = ForestGreen,
    surface = CardWhite,
    onSurface = ForestGreen,
    surfaceVariant = SoftGreen,
    onSurfaceVariant = MutedText,
)

@Composable
fun PotholeTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = PotholeColorScheme,
        typography = Typography,
        content = content
    )
}
