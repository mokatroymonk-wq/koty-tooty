package com.kotytoty.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColors = lightColorScheme(
    primary = TurquoiseLight,
    onPrimary = CreamSurface,
    primaryContainer = ColorHolder.TurquoiseSoft,
    onPrimaryContainer = InkText,
    secondary = Gold,
    onSecondary = CreamSurface,
    secondaryContainer = SandTrack,
    onSecondaryContainer = InkText,
    background = CreamBackground,
    onBackground = InkText,
    surface = CreamSurface,
    onSurface = InkText,
    surfaceVariant = SandTrack,
    onSurfaceVariant = InkSoft,
    outline = ColorHolder.SandOutline,
    error = ColorHolder.RedSoft,
    onError = CreamSurface
)

private val DarkColors = darkColorScheme(
    primary = TurquoiseDark,
    onPrimary = NightBackground,
    primaryContainer = ColorHolder.NightTurquoiseContainer,
    onPrimaryContainer = NightText,
    secondary = Gold,
    onSecondary = NightBackground,
    secondaryContainer = NightTrack,
    onSecondaryContainer = NightText,
    background = NightBackground,
    onBackground = NightText,
    surface = NightSurface,
    onSurface = NightText,
    surfaceVariant = NightTrack,
    onSurfaceVariant = NightSoft,
    outline = ColorHolder.NightOutline,
    error = ColorHolder.RedSoft,
    onError = NightBackground
)

@Composable
fun KotyTotyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        content = content
    )
}
