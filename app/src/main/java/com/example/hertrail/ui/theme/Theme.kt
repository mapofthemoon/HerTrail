package com.example.hertrail.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val HerTrailColors = lightColorScheme(
    primary = Forest,
    onPrimary = Color.White,
    secondary = Pink,
    onSecondary = Color.White,
    tertiary = Sage,
    background = Cream,
    onBackground = Forest,
    surface = Color.White,
    onSurface = Forest,
    surfaceVariant = Blush,
    onSurfaceVariant = Forest,
    primaryContainer = Blush,
    onPrimaryContainer = Forest
)

@Composable
fun HerTrailTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = HerTrailColors, typography = Typography, content = content)
}
