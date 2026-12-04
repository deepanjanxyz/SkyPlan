package com.deepanjanxyz.weather.core.designsystem.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// 4dp grid
@Immutable
data class BangaDinSpacingTokens(
  val none: Dp = 0.dp,
  val xxs: Dp = 2.dp,
  val xs: Dp = 4.dp,
  val sm: Dp = 8.dp,
  val md: Dp = 12.dp,
  val lg: Dp = 16.dp,
  val xl: Dp = 20.dp,
  val xxl: Dp = 24.dp,
  val xxxl: Dp = 32.dp,
  val sectionGap: Dp = 20.dp,
  val cardPadding: Dp = 16.dp,
  val compactCardPadding: Dp = 12.dp,
  val screenHorizontal: Dp = 16.dp,
  val screenVertical: Dp = 16.dp,
  val touchTargetMin: Dp = 48.dp,
  val maxCompactContentWidth: Dp = 600.dp,
  val maxExpandedContentWidth: Dp = 840.dp,
)

object BangaDinSpacing {
  val Default = BangaDinSpacingTokens()
}

val LocalBangaDinSpacing = staticCompositionLocalOf { BangaDinSpacing.Default }
