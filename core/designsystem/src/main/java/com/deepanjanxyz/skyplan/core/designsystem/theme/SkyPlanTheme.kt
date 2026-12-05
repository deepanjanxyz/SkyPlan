package com.deepanjanxyz.skyplan.core.designsystem.theme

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
import com.deepanjanxyz.skyplan.core.designsystem.tokens.SkyPlanCornerTokens
import com.deepanjanxyz.skyplan.core.designsystem.tokens.SkyPlanCorners
import com.deepanjanxyz.skyplan.core.designsystem.tokens.SkyPlanElevation
import com.deepanjanxyz.skyplan.core.designsystem.tokens.SkyPlanElevationTokens
import com.deepanjanxyz.skyplan.core.designsystem.tokens.SkyPlanExtendedColors
import com.deepanjanxyz.skyplan.core.designsystem.tokens.SkyPlanPalettes
import com.deepanjanxyz.skyplan.core.designsystem.tokens.SkyPlanShapes
import com.deepanjanxyz.skyplan.core.designsystem.tokens.SkyPlanSpacing
import com.deepanjanxyz.skyplan.core.designsystem.tokens.SkyPlanSpacingTokens
import com.deepanjanxyz.skyplan.core.designsystem.tokens.SkyPlanTypography
import com.deepanjanxyz.skyplan.core.designsystem.tokens.LocalSkyPlanCorners
import com.deepanjanxyz.skyplan.core.designsystem.tokens.LocalSkyPlanElevation
import com.deepanjanxyz.skyplan.core.designsystem.tokens.LocalSkyPlanExtendedColors
import com.deepanjanxyz.skyplan.core.designsystem.tokens.LocalSkyPlanSpacing
import com.deepanjanxyz.skyplan.core.designsystem.tokens.toExtendedColors
import com.deepanjanxyz.skyplan.core.designsystem.tokens.toMaterialColorScheme

enum class SkyPlanContrastMode {
  STANDARD,
  HIGH,
}

// token accessors for the theme subtree
object SkyPlanThemeTokens {
  val extendedColors: SkyPlanExtendedColors
    @Composable @ReadOnlyComposable get() = LocalSkyPlanExtendedColors.current

  val spacing: SkyPlanSpacingTokens
    @Composable @ReadOnlyComposable get() = LocalSkyPlanSpacing.current

  val corners: SkyPlanCornerTokens
    @Composable @ReadOnlyComposable get() = LocalSkyPlanCorners.current

  val elevation: SkyPlanElevationTokens
    @Composable @ReadOnlyComposable get() = LocalSkyPlanElevation.current
}

// light / dark / high-contrast / dynamic color
@Composable
fun SkyPlanTheme(
  darkTheme: Boolean = isSystemInDarkTheme(),
  contrastMode: SkyPlanContrastMode = SkyPlanContrastMode.STANDARD,
  dynamicColor: Boolean = false,
  spacing: SkyPlanSpacingTokens = SkyPlanSpacing.Default,
  corners: SkyPlanCornerTokens = SkyPlanCorners.Default,
  elevation: SkyPlanElevationTokens = SkyPlanElevation.Default,
  shapes: Shapes = SkyPlanShapes,
  typography: Typography = SkyPlanTypography,
  content: @Composable () -> Unit,
) {
  val isHighContrast = contrastMode == SkyPlanContrastMode.HIGH
  val basePalette =
    when {
      darkTheme && isHighContrast -> SkyPlanPalettes.HighContrastDark
      darkTheme -> SkyPlanPalettes.Dark
      isHighContrast -> SkyPlanPalettes.HighContrastLight
      else -> SkyPlanPalettes.Light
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
    LocalSkyPlanExtendedColors provides extendedColors,
    LocalSkyPlanSpacing provides spacing,
    LocalSkyPlanCorners provides corners,
    LocalSkyPlanElevation provides elevation,
  ) {
    MaterialTheme(
      colorScheme = colorScheme,
      shapes = shapes,
      typography = typography,
      content = content,
    )
  }
}
