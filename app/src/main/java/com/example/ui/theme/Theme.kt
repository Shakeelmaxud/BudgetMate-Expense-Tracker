package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

enum class AppThemePalette(
  val displayName: String,
  val primaryColor: Color,
  val containerColor: Color
) {
  EMERALD("Cashew Emerald", Color(0xFF00796B), Color(0xFFB2DFDB)),
  OCEAN("Ocean Blue", Color(0xFF0284C7), Color(0xFFBAE6FD)),
  INDIGO("Royal Indigo", Color(0xFF4F46E5), Color(0xFFE0E7FF)),
  VIOLET("Purple Violet", Color(0xFF7C3AED), Color(0xFFEDE9FE)),
  ROSE("Crimson Rose", Color(0xFFE11D48), Color(0xFFFFE4E6)),
  AMBER("Warm Amber", Color(0xFFD97706), Color(0xFFFEF3C7)),
  NATURE("Forest Nature", Color(0xFF16A34A), Color(0xFFDCFCE7))
}

fun getLightColorScheme(palette: AppThemePalette): ColorScheme {
  val p = palette.primaryColor
  val pc = palette.containerColor
  return lightColorScheme(
    primary = p,
    onPrimary = Color.White,
    primaryContainer = pc,
    onPrimaryContainer = Color(0xFF00201A),
    secondary = CashewGold,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFEF3C7),
    onSecondaryContainer = CashewGoldDark,
    tertiary = p,
    background = CashewLightBackground,
    onBackground = CashewLightTextPrimary,
    surface = CashewLightSurface,
    onSurface = CashewLightTextPrimary,
    surfaceVariant = CashewLightSurfaceVariant,
    onSurfaceVariant = CashewLightTextSecondary,
    error = ExpenseRed,
    onError = Color.White
  )
}

fun getDarkColorScheme(palette: AppThemePalette): ColorScheme {
  val p = palette.primaryColor
  return darkColorScheme(
    primary = palette.primaryColor,
    onPrimary = CashewDarkBackground,
    primaryContainer = Color(0xFF003830),
    onPrimaryContainer = palette.containerColor,
    secondary = CashewGoldLight,
    onSecondary = CashewDarkBackground,
    secondaryContainer = CashewGoldDark,
    onSecondaryContainer = CashewGoldLight,
    tertiary = p,
    background = CashewDarkBackground,
    onBackground = CashewDarkTextPrimary,
    surface = CashewDarkSurface,
    onSurface = CashewDarkTextPrimary,
    surfaceVariant = CashewDarkSurfaceVariant,
    onSurfaceVariant = CashewDarkTextSecondary,
    error = ExpenseRed,
    onError = Color.White
  )
}

@Composable
fun CashewTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  palette: AppThemePalette = AppThemePalette.EMERALD,
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit
) {
  val colorScheme = when {
    dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
      val context = LocalContext.current
      if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
    }
    darkTheme -> getDarkColorScheme(palette)
    else -> getLightColorScheme(palette)
  }

  MaterialTheme(
    colorScheme = colorScheme,
    typography = Typography,
    content = content
  )
}
