package com.kshetrakredit.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryYellow,
    onPrimary = Color(0xFF1E2022),
    primaryContainer = Color(0xFF3B2E00),
    onPrimaryContainer = PrimaryYellow,
    secondary = SecondaryOrange,
    onSecondary = Color.White,
    background = DarkBackground,
    onBackground = DarkTextPrimary,
    surface = DarkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkCard,
    onSurfaceVariant = DarkTextSecondary,
    outline = DarkBorder
)

private val LightColorScheme = lightColorScheme(
    primary = PrimaryYellow,
    onPrimary = Color(0xFF1E2022),
    primaryContainer = Color(0xFFFFF3D6),
    onPrimaryContainer = Color(0xFF5C4300),
    secondary = SecondaryOrange,
    onSecondary = Color.White,
    background = LightBackground,
    onBackground = TextPrimary,
    surface = LightSurface,
    onSurface = TextPrimary,
    surfaceVariant = Color(0xFFFFFBEB),
    onSurfaceVariant = TextSecondary,
    outline = BorderLight
)

@Composable
fun KshetraKreditTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
