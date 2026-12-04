package com.deepanjanxyz.weather.core.designsystem.tokens

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

@Immutable
data class BangaDinElevationTokens(
  val none: Dp = 0.dp,
  val level1: Dp = 1.dp,
  val level2: Dp = 3.dp,
  val level3: Dp = 6.dp,
  val level4: Dp = 8.dp,
  val level5: Dp = 12.dp,
  val cardResting: Dp = 0.dp,
  val cardRaised: Dp = 2.dp,
  val floating: Dp = 6.dp,
)

object BangaDinElevation {
  val Default = BangaDinElevationTokens()
}

val LocalBangaDinElevation = staticCompositionLocalOf { BangaDinElevation.Default }
