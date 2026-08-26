package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val DarkColorScheme =
  darkColorScheme(
    primary = ElegantLavender,
    onPrimary = ElegantDeepPurple,
    primaryContainer = ElegantContainerPurple,
    onPrimaryContainer = ElegantLavenderLight,
    secondary = ElegantLavender,
    onSecondary = ElegantDeepPurple,
    secondaryContainer = ElegantSurfaceVariant,
    onSecondaryContainer = ElegantLavenderLight,
    tertiary = AmberGlow,
    background = ElegantBackground,
    onBackground = TextPrimary,
    surface = ElegantSurface,
    onSurface = TextPrimary,
    surfaceVariant = ElegantSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    outline = ElegantBorder,
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  MaterialTheme(
    colorScheme = DarkColorScheme,
    typography = Typography,
    content = content
  )
}

