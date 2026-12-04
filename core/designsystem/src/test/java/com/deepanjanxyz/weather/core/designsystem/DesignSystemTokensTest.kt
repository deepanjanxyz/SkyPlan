package com.deepanjanxyz.weather.core.designsystem

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.deepanjanxyz.weather.core.designsystem.components.AdaptiveWidthClass
import com.deepanjanxyz.weather.core.designsystem.components.classifyAdaptiveWidth
import com.deepanjanxyz.weather.core.designsystem.tokens.BangaDinColorPalette
import com.deepanjanxyz.weather.core.designsystem.tokens.BangaDinCorners
import com.deepanjanxyz.weather.core.designsystem.tokens.BangaDinElevation
import com.deepanjanxyz.weather.core.designsystem.tokens.BangaDinPalettes
import com.deepanjanxyz.weather.core.designsystem.tokens.BangaDinShapes
import com.deepanjanxyz.weather.core.designsystem.tokens.BangaDinSpacing
import com.deepanjanxyz.weather.core.designsystem.tokens.BangaDinTypography
import kotlin.math.max
import kotlin.math.min
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DesignSystemTokensTest {

  private fun contrastRatio(foreground: Color, background: Color): Double {
    val l1 = foreground.luminance().toDouble()
    val l2 = background.luminance().toDouble()
    val lighter = max(l1, l2)
    val darker = min(l1, l2)
    return (lighter + 0.05) / (darker + 0.05)
  }

  private fun assertDistinctSurfaceHierarchy(palette: BangaDinColorPalette) {
    val surfaces =
      listOf(
        palette.surfaceContainerLowest,
        palette.surfaceContainerLow,
        palette.surfaceContainer,
        palette.surfaceContainerHigh,
        palette.surfaceContainerHighest,
      )
    assertEquals(
      "Tonal surface containers should all be distinct",
      surfaces.size,
      surfaces.distinct().size,
    )
  }

  @Test
  fun spacingScaleMatchesExpectedDpProgression() {
    val s = BangaDinSpacing.Default
    assertEquals(4.dp, s.xs)
    assertEquals(8.dp, s.sm)
    assertEquals(12.dp, s.md)
    assertEquals(16.dp, s.lg)
    assertEquals(20.dp, s.xl)
    assertEquals(24.dp, s.xxl)
    assertTrue(s.touchTargetMin >= 48.dp)
  }

  @Test
  fun cornerAndElevationTokensAreMonotonic() {
    val c = BangaDinCorners.Default
    assertTrue(c.xs < c.sm && c.sm < c.md && c.md < c.lg && c.lg < c.xl && c.xl < c.xxl)

    val e = BangaDinElevation.Default
    assertTrue(
      e.none < e.level1 &&
        e.level1 < e.level2 &&
        e.level2 < e.level3 &&
        e.level3 < e.level4 &&
        e.level4 < e.level5
    )
    assertEquals(BangaDinShapes.small, BangaDinShapes.small)
  }

  @Test
  fun typographyTokensDefineReadableLineHeightsAboveFontSizes() {
    val styles =
      listOf(
        BangaDinTypography.displayLarge,
        BangaDinTypography.displayMedium,
        BangaDinTypography.displaySmall,
        BangaDinTypography.headlineLarge,
        BangaDinTypography.headlineMedium,
        BangaDinTypography.headlineSmall,
        BangaDinTypography.titleLarge,
        BangaDinTypography.titleMedium,
        BangaDinTypography.titleSmall,
        BangaDinTypography.bodyLarge,
        BangaDinTypography.bodyMedium,
        BangaDinTypography.bodySmall,
        BangaDinTypography.labelLarge,
        BangaDinTypography.labelMedium,
        BangaDinTypography.labelSmall,
      )
    styles.forEach { style ->
      assertTrue(
        "Expected lineHeight > fontSize for $style",
        style.lineHeight.value > style.fontSize.value,
      )
    }
  }

  @Test
  fun allPalettesHaveDistinctTonalSurfacesAndAccessibleTextContrast() {
    val palettes =
      listOf(
        BangaDinPalettes.Light,
        BangaDinPalettes.Dark,
        BangaDinPalettes.HighContrastLight,
        BangaDinPalettes.HighContrastDark,
        BangaDinPalettes.TintedDay,
        BangaDinPalettes.TintedNight,
      )
    palettes.forEachIndexed { idx, palette ->
      assertDistinctSurfaceHierarchy(palette)
      assertTrue("surface contrast failed for palette $idx", contrastRatio(palette.onSurface, palette.surface) >= 7.0)
      assertTrue("primary contrast failed for palette $idx", contrastRatio(palette.onPrimary, palette.primary) >= 4.5)
      assertTrue("primaryContainer contrast failed for palette $idx", contrastRatio(palette.onPrimaryContainer, palette.primaryContainer) >= 4.5)
      assertTrue("infoContainer contrast failed for palette $idx", contrastRatio(palette.onInfoContainer, palette.infoContainer) >= 4.5)
      assertTrue("successContainer contrast failed for palette $idx", contrastRatio(palette.onSuccessContainer, palette.successContainer) >= 4.5)
      assertTrue("warningContainer contrast failed for palette $idx", contrastRatio(palette.onWarningContainer, palette.warningContainer) >= 4.5)
      assertTrue("errorContainer contrast failed for palette $idx", contrastRatio(palette.onErrorContainer, palette.errorContainer) >= 4.5)
    }

    assertTrue(
      contrastRatio(BangaDinPalettes.HighContrastLight.onSurface, BangaDinPalettes.HighContrastLight.surface) >
        contrastRatio(BangaDinPalettes.Light.onSurface, BangaDinPalettes.Light.surface)
    )
    assertTrue(
      contrastRatio(BangaDinPalettes.HighContrastDark.onSurface, BangaDinPalettes.HighContrastDark.surface) >
        contrastRatio(BangaDinPalettes.Dark.onSurface, BangaDinPalettes.Dark.surface)
    )
  }

  @Test
  fun adaptiveWidthClassificationMatchesMaterialBreakpoints() {
    assertEquals(AdaptiveWidthClass.COMPACT, classifyAdaptiveWidth(360.dp))
    assertEquals(AdaptiveWidthClass.MEDIUM, classifyAdaptiveWidth(600.dp))
    assertEquals(AdaptiveWidthClass.EXPANDED, classifyAdaptiveWidth(840.dp))
  }
}
