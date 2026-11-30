package com.example.patasla.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val PatasLaColors = lightColorScheme(
    primary = Forest,
    onPrimary = Color.White,
    primaryContainer = Mint,
    onPrimaryContainer = Ink,
    secondary = Leaf,
    onSecondary = Color.White,
    secondaryContainer = Mint,
    onSecondaryContainer = Ink,
    tertiary = DarkAmber,
    tertiaryContainer = Amber,
    onTertiaryContainer = Ink,
    background = Cream,
    onBackground = Ink,
    surface = Color.White,
    onSurface = Ink,
    surfaceVariant = Mint,
    onSurfaceVariant = Muted,
    outline = Muted,
    outlineVariant = Border,
    error = Clay,
    onError = Color.White
)

@Composable
fun PatasLaTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = PatasLaColors, typography = Typography, content = content)
}
