package com.deepanjanxyz.skyplan.features.widgets

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.glance.ColorFilter
import androidx.glance.GlanceModifier
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
import androidx.glance.layout.ContentScale
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.unit.ColorProvider
import com.deepanjanxyz.skyplan.core.weather.WeatherCondition

enum class WidgetSizeTier {
  COMPACT,      // 2x2 / tight
  WIDE_COMPACT, // 4x1 strip
  MEDIUM,       // 3x2
  TALL,         // 2x3 vertical
  LARGE,        // 4x2
  EXTRA_LARGE,  // 4x4+
}

object WidgetResponsiveSizes {
  val ALL_TIERS: SizeMode =
    SizeMode.Responsive(
      setOf(
        DpSize(125.dp, 95.dp),
        DpSize(245.dp, 95.dp),
        DpSize(185.dp, 145.dp),
        DpSize(135.dp, 215.dp),
        DpSize(255.dp, 175.dp),
        DpSize(305.dp, 255.dp),
      )
    )

  fun classify(size: DpSize): WidgetSizeTier {
    val w = size.width
    val h = size.height
    return when {
      w >= 295.dp && h >= 245.dp -> WidgetSizeTier.EXTRA_LARGE
      w >= 245.dp && h >= 165.dp -> WidgetSizeTier.LARGE
      w >= 235.dp && h < 145.dp -> WidgetSizeTier.WIDE_COMPACT
      w < 175.dp && h >= 200.dp -> WidgetSizeTier.TALL
      w >= 175.dp && h >= 135.dp -> WidgetSizeTier.MEDIUM
      else -> WidgetSizeTier.COMPACT
    }
  }
}

@DrawableRes
fun weatherDrawableFor(condition: WeatherCondition, isDay: Boolean): Int =
  when (condition) {
    WeatherCondition.CLEAR_SKY -> if (isDay) R.drawable.ic_w_sun else R.drawable.ic_w_moon
    WeatherCondition.PARTLY_CLOUDY ->
      if (isDay) R.drawable.ic_w_partly_cloudy else R.drawable.ic_w_cloud
    WeatherCondition.OVERCAST,
    WeatherCondition.FOG -> R.drawable.ic_w_cloud
    WeatherCondition.DRIZZLE,
    WeatherCondition.RAIN,
    WeatherCondition.HEAVY_RAIN,
    WeatherCondition.SNOW -> R.drawable.ic_w_rain
    WeatherCondition.THUNDERSTORM -> R.drawable.ic_w_storm
  }

@Composable
fun WidgetIconButton(
  @DrawableRes iconRes: Int,
  contentDescription: String,
  tint: ColorProvider,
  backgroundColor: ColorProvider,
  onClick: Action,
  iconSize: Dp = 15.dp,
  cornerRadiusDp: Dp = 10.dp,
) {
  Box(
    modifier =
      GlanceModifier.background(backgroundColor)
        .cornerRadius(cornerRadiusDp)
        .padding(7.dp)
        .clickable(onClick),
    contentAlignment = Alignment.Center,
  ) {
    Image(
      provider = ImageProvider(iconRes),
      contentDescription = contentDescription,
      contentScale = ContentScale.Fit,
      colorFilter = ColorFilter.tint(tint),
      modifier = GlanceModifier.size(iconSize),
    )
  }
}
