package com.example.bookforest.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val BookForestLightColorScheme = lightColorScheme(
    primary = ForestGreen,
    onPrimary = Color.White,
    primaryContainer = ForestMintContainer,
    onPrimaryContainer = ForestGreenDark,
    secondary = OakMid,
    onSecondary = Color.White,
    secondaryContainer = SoftBeige,
    onSecondaryContainer = ForestGreenDark,
    background = CreamBackground,
    onBackground = TextPrimary,
    surface = SurfaceWhite,
    onSurface = TextPrimary,
    surfaceVariant = SoftBeige,
    onSurfaceVariant = TextSecondary,
    error = DangerText,
    onError = Color.White
)

@Composable
fun BookForestTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = BookForestLightColorScheme,
        typography = Typography,
        content = content
    )
}
