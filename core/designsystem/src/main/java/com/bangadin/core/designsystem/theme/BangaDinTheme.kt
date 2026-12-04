package com.bangadin.core.designsystem.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.platform.LocalContext
import com.bangadin.core.designsystem.tokens.BangaDinCornerTokens
import com.bangadin.core.designsystem.tokens.BangaDinCorners
import com.bangadin.core.designsystem.tokens.BangaDinElevation
import com.bangadin.core.designsystem.tokens.BangaDinElevationTokens
import com.bangadin.core.designsystem.tokens.BangaDinExtendedColors
import com.bangadin.core.designsystem.tokens.BangaDinPalettes
import com.bangadin.core.designsystem.tokens.BangaDinShapes
import com.bangadin.core.designsystem.tokens.BangaDinSpacing
import com.bangadin.core.designsystem.tokens.BangaDinSpacingTokens
import com.bangadin.core.designsystem.tokens.BangaDinTypography
import com.bangadin.core.designsystem.tokens.LocalBangaDinCorners
import com.bangadin.core.designsystem.tokens.LocalBangaDinElevation
import com.bangadin.core.designsystem.tokens.LocalBangaDinExtendedColors
import com.bangadin.core.designsystem.tokens.LocalBangaDinSpacing
import com.bangadin.core.designsystem.tokens.toExtendedColors
import com.bangadin.core.designsystem.tokens.toMaterialColorScheme

enum class BangaDinContrastMode {
  STANDARD,
  HIGH,
}

// token accessors for the theme subtree
object BangaDinThemeTokens {
  val extendedColors: BangaDinExtendedColors
    @Composable @ReadOnlyComposable get() = LocalBangaDinExtendedColors.current

  val spacing: BangaDinSpacingTokens
    @Composable @ReadOnlyComposable get() = LocalBangaDinSpacing.current

  val corners: BangaDinCornerTokens
    @Composable @ReadOnlyComposable get() = LocalBangaDinCorners.current

  val elevation: BangaDinElevationTokens
    @Composable @ReadOnlyComposable get() = LocalBangaDinElevation.current
}

// light / dark / high-contrast / dynamic color
@Composable
fun BangaDinTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  contrastMode: BangaDinContrastMode = BangaDinContrastMode.STANDARD,
  dynamicColor: Boolean = false,
  spacing: BangaDinSpacingTokens = BangaDinSpacing.Default,
  corners: BangaDinCornerTokens = BangaDinCorners.Default,
  elevation: BangaDinElevationTokens = BangaDinElevation.Default,
  shapes: Shapes = BangaDinShapes,
  typography: Typography = BangaDinTypography,
  content: @Composable () -> Unit,
) {
  val isHighContrast = contrastMode == BangaDinContrastMode.HIGH
  val basePalette =
    when {
      darkTheme && isHighContrast -> BangaDinPalettes.HighContrastDark
      darkTheme -> BangaDinPalettes.Dark
      isHighContrast -> BangaDinPalettes.HighContrastLight
      else -> BangaDinPalettes.Light
    }

  val colorScheme: ColorScheme =
    when {
      dynamicColor && !isHighContrast && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
        val context = LocalContext.current
        if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
      }
      else -> basePalette.toMaterialColorScheme(isDark = darkTheme)
    }

  val extendedColors = basePalette.toExtendedColors(isHighContrast = isHighContrast)

  CompositionLocalProvider(
    LocalBangaDinExtendedColors provides extendedColors,
    LocalBangaDinSpacing provides spacing,
    LocalBangaDinCorners provides corners,
    LocalBangaDinElevation provides elevation,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      shapes = shapes,
      typography = typography,
      content = content,
    )
  }
}
