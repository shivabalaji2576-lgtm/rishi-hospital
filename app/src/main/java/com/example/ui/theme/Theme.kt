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
    primary = ClinicTealDarkPrimary,
    secondary = ClinicMintDarkSecondary,
    tertiary = ClinicBlueDarkTertiary,
    background = ClinicBgDark,
    surface = ClinicSurfaceDark,
    onBackground = ClinicBgLight,
    onSurface = ClinicBgLight
  )

private val LightColorScheme =
  lightColorScheme(
    primary = ClinicTealPrimary,
    secondary = ClinicMintSecondary,
    tertiary = ClinicBlueTertiary,
    background = ClinicBgLight,
    surface = ClinicSurfaceLight,
    onBackground = ClinicBgDark,
    onSurface = ClinicBgDark
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Custom bespoke clinic theme priority
  dynamicColor: Boolean = false,
  content: @Composable () -> Unit,
) {
  val colorScheme =
    when {
      dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }

      darkTheme -> DarkColorScheme
      else -> LightColorScheme
    }

  MaterialTheme(colorScheme = colorScheme, typography = Typography, content = content)
}
