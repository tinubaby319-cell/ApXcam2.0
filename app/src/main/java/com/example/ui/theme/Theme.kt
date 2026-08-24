package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightHighDensityColorScheme = lightColorScheme(
  primary = HighDensityPrimary,
  onPrimary = HighDensityOnPrimary,
  primaryContainer = HighDensityPrimaryContainer,
  onPrimaryContainer = HighDensityOnPrimaryContainer,
  secondary = HighDensitySecondary,
  onSecondary = HighDensityOnSecondary,
  secondaryContainer = HighDensitySecondaryContainer,
  onSecondaryContainer = HighDensityOnSecondaryContainer,
  tertiary = HighDensityTertiary,
  onTertiary = HighDensityOnTertiary,
  tertiaryContainer = HighDensityTertiaryContainer,
  onTertiaryContainer = HighDensityOnTertiaryContainer,
  background = HighDensityBackground,
  onBackground = HighDensityOnBackground,
  surface = HighDensitySurface,
  onSurface = HighDensityOnSurface,
  surfaceVariant = HighDensitySurfaceVariant,
  onSurfaceVariant = HighDensityOnSurfaceVariant,
  outline = HighDensityOutline,
  outlineVariant = HighDensityOutlineVariant
)

private val DarkHighDensityColorScheme = darkColorScheme(
  primary = Color(0xFFD0BCFF),
  onPrimary = Color(0xFF381E72),
  primaryContainer = Color(0xFF4F378B),
  onPrimaryContainer = Color(0xFFEADDFF),
  secondary = Color(0xFFCCC2DC),
  onSecondary = Color(0xFF332D41),
  secondaryContainer = Color(0xFF4A4458),
  onSecondaryContainer = Color(0xFFE8DEF8),
  tertiary = Color(0xFFEFB8C8),
  onTertiary = Color(0xFF492532),
  background = Color(0xFF141318),
  onBackground = Color(0xFFE6E1E5),
  surface = Color(0xFF1D1B20),
  onSurface = Color(0xFFE6E1E5),
  surfaceVariant = Color(0xFF49454F),
  onSurfaceVariant = Color(0xFFCAC4D0),
  outline = Color(0xFF938F99),
  outlineVariant = Color(0xFF49454F)
)

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  content: @Composable () -> Unit
) {
  val colorScheme = if (darkTheme) DarkHighDensityColorScheme else LightHighDensityColorScheme

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
