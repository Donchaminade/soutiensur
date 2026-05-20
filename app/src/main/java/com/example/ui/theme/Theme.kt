package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme =
  darkColorScheme(
    primary = ElegantDarkPrimary,
    onPrimary = ElegantDarkOnPrimary,
    secondary = ElegantDarkSecondary,
    onSecondary = ElegantDarkOnSecondary,
    tertiary = ElegantDarkTertiary,
    background = ElegantDarkBg,
    surface = ElegantDarkSurface,
    onBackground = ElegantDarkOnSurface,
    onSurface = ElegantDarkOnSurface,
    onSurfaceVariant = ElegantDarkOnSurfaceVariant,
    outline = ElegantDarkOutline,
    error = ElegantDarkError,
    onError = ElegantDarkOnError,
    surfaceVariant = ElegantDarkSurface
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ElegantLightPrimary,
    onPrimary = ElegantLightOnPrimary,
    secondary = ElegantLightSecondary,
    onSecondary = ElegantLightOnSecondary,
    tertiary = ElegantLightTertiary,
    background = ElegantLightBg,
    surface = ElegantLightSurface,
    onBackground = ElegantLightOnSurface,
    onSurface = ElegantLightOnSurface,
    onSurfaceVariant = ElegantLightOnSurfaceVariant,
    outline = ElegantLightOutline,
    error = ElegantLightError,
    onError = ElegantLightOnError,
    surfaceVariant = ElegantLightSurfaceVariant,
    primaryContainer = ElegantLightPrimaryContainer,
    onPrimaryContainer = ElegantLightOnPrimaryContainer,
    secondaryContainer = ElegantLightSecondaryContainer,
    onSecondaryContainer = ElegantLightOnSecondaryContainer
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = false, // Default to false for Elegant Light Theme by default
  dynamicColor: Boolean = false, // Disable dynamic colors to preserve explicit design system
  content: @Composable () -> Unit,
) {
  val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
