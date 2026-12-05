package com.deepanjanxyz.skyplan.core.designsystem.tokens

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

// shared by Compose shapes and Glance cornerRadius()
@Immutable
data class SkyPlanCornerTokens(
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

object SkyPlanCorners {
  val Default = SkyPlanCornerTokens()
}

val SkyPlanShapes =
  Shapes(
    extraSmall = RoundedCornerShape(SkyPlanCorners.Default.xs),
    small = RoundedCornerShape(SkyPlanCorners.Default.sm),
    medium = RoundedCornerShape(SkyPlanCorners.Default.md),
    large = RoundedCornerShape(SkyPlanCorners.Default.lg),
    extraLarge = RoundedCornerShape(SkyPlanCorners.Default.xxl),
  )

val LocalSkyPlanCorners = staticCompositionLocalOf { SkyPlanCorners.Default }
