package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = SacredPrimary,
    onPrimary = SacredOnPrimary,
    primaryContainer = SacredJesusRed,
    onPrimaryContainer = SacredOnPrimaryContainer,
    secondary = SacredSecondary,
    onSecondary = SacredOnSecondary,
    secondaryContainer = SacredSecondaryContainer,
    onSecondaryContainer = SacredOnSecondaryContainer,
    tertiary = SacredTertiary,
    background = SacredBackground,
    onBackground = SacredOnSurface,
    surface = SacredSurface,
    onSurface = SacredOnSurface,
    surfaceVariant = SacredSurfaceContainerHighest,
    onSurfaceVariant = SacredOnSurfaceVariant,
    outline = SacredOutline,
    outlineVariant = SacredOutlineVariant,
    error = SacredError,
    onError = SacredOnError,
    errorContainer = SacredErrorContainer,
    onErrorContainer = SacredOnErrorContainer
)

private val LightColorScheme = lightColorScheme(
    primary = SacredLightPrimary,
    onPrimary = SacredLightOnPrimary,
    primaryContainer = SacredLightPrimaryContainer,
    onPrimaryContainer = SacredLightOnPrimaryContainer,
    secondary = SacredSecondary,
    onSecondary = SacredOnSecondary,
    background = SacredLightBackground,
    onBackground = SacredLightOnSurface,
    surface = SacredLightSurface,
    onSurface = SacredLightOnSurface,
    onSurfaceVariant = SacredLightOnSurfaceVariant,
    outline = SacredLightOutline
)

@Composable
fun MyApplicationTheme(
    themeConfig: String = "dark", // "dark", "light", "auto"
    content: @Composable () -> Unit,
) {
    val darkTheme = when (themeConfig) {
        "dark" -> true
        "light" -> false
        else -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
