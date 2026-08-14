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
    primary = CollegePrimaryDark,
    onPrimary = CollegeOnPrimaryDark,
    primaryContainer = CollegePrimaryContainerDark,
    onPrimaryContainer = CollegeOnPrimaryContainerDark,
    secondary = CollegeSecondaryDark,
    onSecondary = CollegeOnSecondaryDark,
    secondaryContainer = CollegeSecondaryContainerDark,
    onSecondaryContainer = CollegeOnSecondaryContainerDark,
    tertiary = CollegeTertiaryDark,
    onTertiary = CollegeOnTertiaryDark,
    tertiaryContainer = CollegeTertiaryContainerDark,
    onTertiaryContainer = CollegeOnTertiaryContainerDark,
    background = CollegeBackgroundDark,
    onBackground = CollegeOnBackgroundDark,
    surface = CollegeSurfaceDark,
    onSurface = CollegeOnSurfaceDark,
    surfaceVariant = CollegeSurfaceVariantDark,
    onSurfaceVariant = CollegeOnSurfaceVariantDark,
    outline = CollegeOutlineDark,
    outlineVariant = CollegeOutlineVariantDark,
  )

private val LightColorScheme =
  lightColorScheme(
    primary = CollegePrimaryLight,
    onPrimary = CollegeOnPrimaryLight,
    primaryContainer = CollegePrimaryContainerLight,
    onPrimaryContainer = CollegeOnPrimaryContainerLight,
    secondary = CollegeSecondaryLight,
    onSecondary = CollegeOnSecondaryLight,
    secondaryContainer = CollegeSecondaryContainerLight,
    onSecondaryContainer = CollegeOnSecondaryContainerLight,
    tertiary = CollegeTertiaryLight,
    onTertiary = CollegeOnTertiaryLight,
    tertiaryContainer = CollegeTertiaryContainerLight,
    onTertiaryContainer = CollegeOnTertiaryContainerLight,
    background = CollegeBackgroundLight,
    onBackground = CollegeOnBackgroundLight,
    surface = CollegeSurfaceLight,
    onSurface = CollegeOnSurfaceLight,
    surfaceVariant = CollegeSurfaceVariantLight,
    onSurfaceVariant = CollegeOnSurfaceVariantLight,
    outline = CollegeOutlineLight,
    outlineVariant = CollegeOutlineVariantLight,
  )

@Composable
fun MyApplicationTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  // Disable dynamic color to maintain consistent campus branding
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
