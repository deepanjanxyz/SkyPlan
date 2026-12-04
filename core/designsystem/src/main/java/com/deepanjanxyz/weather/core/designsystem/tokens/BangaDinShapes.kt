package com.deepanjanxyz.weather.core.designsystem.tokens

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// shared by Compose shapes and Glance cornerRadius()
@Immutable
data class BangaDinCornerTokens(
  val none: Dp = 0.dp,
  val xs: Dp = 4.dp,
  val sm: Dp = 8.dp,
  val md: Dp = 12.dp,
  val lg: Dp = 16.dp,
  val xl: Dp = 20.dp,
  val xxl: Dp = 24.dp,
  val pill: Dp = 999.dp,
  val chip: Dp = 8.dp,
  val card: Dp = 16.dp,
  val heroCard: Dp = 24.dp,
  val banner: Dp = 16.dp,
  val widget: Dp = 20.dp,
)

object BangaDinCorners {
  val Default = BangaDinCornerTokens()
}

val BangaDinShapes =
  Shapes(
    extraSmall = RoundedCornerShape(BangaDinCorners.Default.xs),
    small = RoundedCornerShape(BangaDinCorners.Default.sm),
    medium = RoundedCornerShape(BangaDinCorners.Default.md),
    large = RoundedCornerShape(BangaDinCorners.Default.lg),
    extraLarge = RoundedCornerShape(BangaDinCorners.Default.xxl),
  )

val LocalBangaDinCorners = staticCompositionLocalOf { BangaDinCorners.Default }
