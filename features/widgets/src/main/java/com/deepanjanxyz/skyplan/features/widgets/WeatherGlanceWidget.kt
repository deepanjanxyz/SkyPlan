package com.deepanjanxyz.skyplan.features.widgets

import android.content.Context
import android.text.format.DateUtils
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ColorFilter
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.Image
import androidx.glance.ImageProvider
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.ContentScale
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.layout.size
import androidx.glance.layout.width
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.deepanjanxyz.skyplan.core.localization.R as LocR
import com.deepanjanxyz.skyplan.core.localization.localized
import com.deepanjanxyz.skyplan.core.location.LocationTracker
import com.deepanjanxyz.skyplan.core.weather.AppPreferencesRepository
import com.deepanjanxyz.skyplan.core.weather.TemperatureFormatter
import com.deepanjanxyz.skyplan.core.weather.WeatherRepository
import com.deepanjanxyz.skyplan.core.weather.WeatherSnapshot
import com.deepanjanxyz.skyplan.core.weather.localizedHour
import com.deepanjanxyz.skyplan.core.weather.localizedLabel
import com.deepanjanxyz.skyplan.core.weather.localizedProviderSource
import com.deepanjanxyz.skyplan.core.weather.localizedSunrise
import com.deepanjanxyz.skyplan.core.weather.localizedSunset
import java.util.Locale
import kotlinx.coroutines.flow.first

class WeatherGlanceWidget : GlanceAppWidget() {

  override val sizeMode: SizeMode = WidgetResponsiveSizes.ALL_TIERS

  override suspend fun onDelete(context: Context, glanceId: GlanceId) {
    val appWidgetId = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(glanceId) }.getOrNull()
    if (appWidgetId != null) {
      WidgetConfigStore(context).clearWidgetConfig(appWidgetId)
    }
    super.onDelete(context, glanceId)
  }

  override suspend fun provideGlance(context: Context, id: GlanceId) {
    val lCtx = context.localized()
    val appWidgetId = runCatching { GlanceAppWidgetManager(context).getAppWidgetId(id) }.getOrDefault(-1)
    val config =
      if (appWidgetId != -1) WidgetConfigStore(context).getWeatherConfig(appWidgetId)
      else WeatherWidgetConfig()

    val tracker = LocationTracker(context)
    val weatherRepo = WeatherRepository.create(context, tracker)
    val snapshot = weatherRepo.getCachedWeatherSync()
    val prefs = AppPreferencesRepository(context).preferencesFlow.first()
    val hasLocPerm = tracker.hasLocationPermission()

    val useF =
      when (config.unitOverride) {
        WidgetUnitOverride.FOLLOW_APP -> prefs.useFahrenheit
        WidgetUnitOverride.CELSIUS -> false
        WidgetUnitOverride.FAHRENHEIT -> true
      }

    provideContent {
      GlanceTheme {
        WeatherWidgetContent(
          actionContext = context,
          lCtx = lCtx,
          appWidgetId = appWidgetId,
          config = config,
          snapshot = snapshot,
          useFahrenheit = useF,
          hasLocationPermission = hasLocPerm,
        )
      }
    }
  }
}

@Composable
private fun WeatherWidgetContent(
  actionContext: Context,
  lCtx: Context,
  appWidgetId: Int,
  config: WeatherWidgetConfig,
  snapshot: WeatherSnapshot?,
  useFahrenheit: Boolean,
  hasLocationPermission: Boolean,
) {
  val colors = resolveWidgetColors(config.themeStyle)
  val tier = WidgetResponsiveSizes.classify(LocalSize.current)
  val outerPadding =
    when (tier) {
      WidgetSizeTier.COMPACT, WidgetSizeTier.WIDE_COMPACT -> 12.dp
      WidgetSizeTier.MEDIUM, WidgetSizeTier.TALL -> 14.dp
      WidgetSizeTier.LARGE, WidgetSizeTier.EXTRA_LARGE -> 16.dp
    }

  val openWeatherAction =
    actionStartActivity(WidgetDeepLinks.launchAppIntent(actionContext, targetTab = "weather"))
  val refreshAction = actionRunCallback<RefreshWeatherWidgetAction>()
  val editAction =
    if (appWidgetId != -1) {
      actionStartActivity(WidgetDeepLinks.configureWidgetIntent(actionContext, appWidgetId))
    } else {
      null
    }

  Column(
    modifier =
      GlanceModifier.fillMaxSize()
        .background(colors.surface)
        .cornerRadius(22.dp)
        .padding(outerPadding)
        .clickable(openWeatherAction),
  ) {
    if (snapshot == null) {
      WeatherEmptyState(
        lCtx = lCtx,
        colors = colors,
        tier = tier,
        hasLocationPermission = hasLocationPermission,
        editAction = editAction,
      )
      return@Column
    }

    val conditionLabel = snapshot.current.condition.localizedLabel(lCtx)

    WeatherHeaderBar(
      lCtx = lCtx,
      snapshot = snapshot,
      config = config,
      colors = colors,
      tier = tier,
      refreshAction = refreshAction,
      editAction = editAction,
    )

    when (tier) {
      WidgetSizeTier.WIDE_COMPACT -> {
        Row(
          modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
          verticalAlignment = Alignment.Vertical.CenterVertically,
          horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        ) {
          Row(
            modifier = GlanceModifier.defaultWeight(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
          ) {
            Image(
              provider = ImageProvider(weatherDrawableFor(snapshot.current.condition, snapshot.current.isDay)),
              contentDescription = conditionLabel,
              contentScale = ContentScale.Fit,
              colorFilter = ColorFilter.tint(colors.primary),
              modifier = GlanceModifier.size(34.dp),
            )
            Spacer(GlanceModifier.width(8.dp))
            Text(
              text = TemperatureFormatter.format(snapshot.current.temperatureCelsius, useFahrenheit),
              style = TextStyle(color = colors.primary, fontSize = 30.sp, fontWeight = FontWeight.Bold),
            )
          }
          Column(
            modifier = GlanceModifier.defaultWeight(),
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            verticalAlignment = Alignment.Vertical.CenterVertically,
          ) {
            Text(
              text = conditionLabel,
              style =
                TextStyle(
                  color = colors.onSurface,
                  fontSize = 13.sp,
                  fontWeight = FontWeight.Bold,
                  textAlign = TextAlign.Center,
                ),
              maxLines = 1,
            )
            if (config.showRainForecast || config.showFeelsLike) {
              Spacer(GlanceModifier.height(4.dp))
              val sub =
                buildList {
                  if (config.showFeelsLike) {
                    add(
                      lCtx.getString(
                        LocR.string.widget_feels_fmt,
                        TemperatureFormatter.formatValueOnly(snapshot.current.apparentTemperatureCelsius, useFahrenheit),
                      )
                    )
                  }
                  if (config.showRainForecast) {
                    add(lCtx.getString(LocR.string.widget_rain_pct_fmt, snapshot.current.precipitationProbability))
                  }
                }.joinToString(" · ")
              Text(
                text = sub,
                style =
                  TextStyle(
                    color = colors.onRainContainer,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    textAlign = TextAlign.Center,
                  ),
                modifier =
                  GlanceModifier.background(colors.rainContainer)
                    .cornerRadius(10.dp)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
                maxLines = 1,
              )
            }
          }
        }
      }

      else -> {
        val iconSize =
          when (tier) {
            WidgetSizeTier.COMPACT -> 30.dp
            WidgetSizeTier.MEDIUM, WidgetSizeTier.TALL -> 38.dp
            WidgetSizeTier.LARGE -> 44.dp
            WidgetSizeTier.EXTRA_LARGE -> 50.dp
            WidgetSizeTier.WIDE_COMPACT -> 34.dp
          }
        val tempSize =
          when (tier) {
            WidgetSizeTier.COMPACT -> 28.sp
            WidgetSizeTier.MEDIUM, WidgetSizeTier.TALL -> 36.sp
            WidgetSizeTier.LARGE -> 42.sp
            WidgetSizeTier.EXTRA_LARGE -> 46.sp
            WidgetSizeTier.WIDE_COMPACT -> 30.sp
          }

        Column(
          modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
          horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
          verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
          Row(
            verticalAlignment = Alignment.Vertical.CenterVertically,
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
          ) {
            Image(
              provider = ImageProvider(weatherDrawableFor(snapshot.current.condition, snapshot.current.isDay)),
              contentDescription = conditionLabel,
              contentScale = ContentScale.Fit,
              colorFilter = ColorFilter.tint(colors.primary),
              modifier = GlanceModifier.size(iconSize),
            )
            Spacer(GlanceModifier.width(10.dp))
            Text(
              text = TemperatureFormatter.format(snapshot.current.temperatureCelsius, useFahrenheit),
              style = TextStyle(color = colors.primary, fontSize = tempSize, fontWeight = FontWeight.Bold),
            )
          }

          Spacer(GlanceModifier.height(4.dp))

          Text(
            text = conditionLabel,
            style =
              TextStyle(
                color = colors.onSurface,
                fontSize = if (tier == WidgetSizeTier.COMPACT) 12.sp else 14.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
              ),
            maxLines = 1,
          )

          val heroMeta =
            buildList {
              if (config.showFeelsLike) {
                add(
                  lCtx.getString(
                    LocR.string.widget_feels_fmt,
                    TemperatureFormatter.format(snapshot.current.apparentTemperatureCelsius, useFahrenheit),
                  )
                )
              }
              if (config.showRainForecast) {
                val prob = snapshot.current.precipitationProbability
                if (snapshot.current.precipitationMm >= 0.1 && tier != WidgetSizeTier.COMPACT) {
                  add(lCtx.getString(LocR.string.widget_rain_mm_fmt, prob, snapshot.current.precipitationMm))
                } else {
                  add(lCtx.getString(LocR.string.widget_rain_pct_fmt, prob))
                }
              }
            }.joinToString(" · ")

          if (heroMeta.isNotEmpty()) {
            Spacer(GlanceModifier.height(6.dp))
            Text(
              text = heroMeta,
              style =
                TextStyle(
                  color = colors.onRainContainer,
                  fontSize = if (tier == WidgetSizeTier.COMPACT) 11.sp else 12.sp,
                  fontWeight = FontWeight.Medium,
                  textAlign = TextAlign.Center,
                ),
              modifier =
                GlanceModifier.background(colors.rainContainer)
                  .cornerRadius(12.dp)
                  .padding(horizontal = 10.dp, vertical = 4.dp),
              maxLines = 1,
            )
          }
        }
      }
    }

    when (tier) {
      WidgetSizeTier.COMPACT, WidgetSizeTier.WIDE_COMPACT -> Unit

      WidgetSizeTier.MEDIUM, WidgetSizeTier.TALL -> {
        if (config.showWindAndSun) {
          Spacer(GlanceModifier.height(6.dp))
          val todayDaily = snapshot.daily.firstOrNull()
          Row(
            modifier =
              GlanceModifier.fillMaxWidth()
                .background(colors.cardSurface)
                .cornerRadius(12.dp)
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
          ) {
            Text(
              text = lCtx.getString(LocR.string.weather_wind_kmh_fmt, snapshot.current.windSpeedKmh),
              style = TextStyle(color = colors.onSurfaceVariant, fontSize = 11.sp, fontWeight = FontWeight.Medium),
              maxLines = 1,
            )
            if (todayDaily != null && tier == WidgetSizeTier.TALL) {
              Spacer(GlanceModifier.width(8.dp))
              Text(
                text = "↑ ${todayDaily.localizedSunrise(lCtx)}",
                style = TextStyle(color = colors.onSurfaceVariant, fontSize = 11.sp),
                maxLines = 1,
              )
            } else if (todayDaily != null) {
              Spacer(GlanceModifier.width(10.dp))
              Text(
                text =
                  lCtx.getString(
                    LocR.string.widget_high_low_fmt,
                    TemperatureFormatter.formatValueOnly(todayDaily.tempMaxCelsius, useFahrenheit),
                    TemperatureFormatter.formatValueOnly(todayDaily.tempMinCelsius, useFahrenheit),
                  ),
                style = TextStyle(color = colors.onSurfaceVariant, fontSize = 11.sp),
                maxLines = 1,
              )
            }
          }
        }
      }

      WidgetSizeTier.LARGE, WidgetSizeTier.EXTRA_LARGE -> {
        val hourlyItems = snapshot.hourly.take(if (tier == WidgetSizeTier.EXTRA_LARGE) 5 else 4)
        if (hourlyItems.isNotEmpty()) {
          Spacer(GlanceModifier.height(8.dp))
          Row(
            modifier = GlanceModifier.fillMaxWidth(),
            verticalAlignment = Alignment.Vertical.CenterVertically,
          ) {
            hourlyItems.forEachIndexed { idx, item ->
              if (idx > 0) Spacer(GlanceModifier.width(5.dp))
              Column(
                modifier =
                  GlanceModifier.defaultWeight()
                    .background(colors.cardSurface)
                    .cornerRadius(12.dp)
                    .padding(vertical = 6.dp, horizontal = 4.dp),
                horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
              ) {
                Text(
                  text = item.localizedHour(lCtx),
                  style = TextStyle(color = colors.onSurfaceVariant, fontSize = 10.sp, textAlign = TextAlign.Center),
                  maxLines = 1,
                )
                Spacer(GlanceModifier.height(3.dp))
                Image(
                  provider = ImageProvider(weatherDrawableFor(item.condition, item.isDay)),
                  contentDescription = item.condition.localizedLabel(lCtx),
                  contentScale = ContentScale.Fit,
                  colorFilter = ColorFilter.tint(colors.primary),
                  modifier = GlanceModifier.size(16.dp),
                )
                Spacer(GlanceModifier.height(3.dp))
                Text(
                  text = TemperatureFormatter.formatValueOnly(item.temperatureCelsius, useFahrenheit),
                  style = TextStyle(color = colors.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
                )
                if (config.showRainForecast) {
                  Text(
                    text = "${item.precipitationProbability}%",
                    style = TextStyle(color = colors.onRainContainer, fontSize = 9.sp, textAlign = TextAlign.Center),
                  )
                }
              }
            }
          }
        }

        if (tier == WidgetSizeTier.EXTRA_LARGE) {
          Spacer(GlanceModifier.height(8.dp))
          val todayDaily = snapshot.daily.firstOrNull()
          val updated =
            DateUtils.getRelativeTimeSpanString(
              snapshot.updatedAtMillis,
              System.currentTimeMillis(),
              DateUtils.MINUTE_IN_MILLIS,
            )
          Row(
            modifier =
              GlanceModifier.fillMaxWidth()
                .background(colors.secondaryContainer)
                .cornerRadius(12.dp)
                .padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
          ) {
            val leftSummary =
              if (config.showWindAndSun && todayDaily != null) {
                val wind = lCtx.getString(LocR.string.weather_wind_kmh_fmt, snapshot.current.windSpeedKmh)
                "$wind · ↑ ${todayDaily.localizedSunrise(lCtx)} · ↓ ${todayDaily.localizedSunset(lCtx)}"
              } else {
                lCtx.getString(LocR.string.widget_open_meteo_live)
              }
            Text(
              text = leftSummary,
              style = TextStyle(color = colors.onSecondaryContainer, fontSize = 10.sp, fontWeight = FontWeight.Medium),
              modifier = GlanceModifier.defaultWeight(),
              maxLines = 1,
            )
            Text(
              text = "$updated",
              style = TextStyle(color = colors.onSecondaryContainer, fontSize = 10.sp),
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun WeatherHeaderBar(
  lCtx: Context,
  snapshot: WeatherSnapshot,
  config: WeatherWidgetConfig,
  colors: WidgetColorTokens,
  tier: WidgetSizeTier,
  refreshAction: Action,
  editAction: Action?,
) {
  Row(
    modifier = GlanceModifier.fillMaxWidth(),
    verticalAlignment = Alignment.Vertical.CenterVertically,
  ) {
    Image(
      provider = ImageProvider(R.drawable.ic_w_location),
      contentDescription = null,
      contentScale = ContentScale.Fit,
      colorFilter = ColorFilter.tint(colors.primary),
      modifier = GlanceModifier.size(14.dp),
    )
    Spacer(GlanceModifier.width(5.dp))
    Column(modifier = GlanceModifier.defaultWeight()) {
      Text(
        text = snapshot.locationLabel,
        style = TextStyle(color = colors.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Bold),
        maxLines = 1,
      )
      if (config.showCoordinates && tier != WidgetSizeTier.COMPACT) {
        Text(
          text =
            String.format(
              Locale.US,
              "%.2f°, %.2f° · %s",
              snapshot.latitude,
              snapshot.longitude,
              localizedProviderSource(lCtx, snapshot.providerSource),
            ),
          style = TextStyle(color = colors.onSurfaceVariant, fontSize = 10.sp),
          maxLines = 1,
        )
      }
    }
    WidgetIconButton(
      iconRes = R.drawable.ic_w_refresh,
      contentDescription = lCtx.getString(LocR.string.weather_refresh_cd),
      tint = colors.onSecondaryContainer,
      backgroundColor = colors.secondaryContainer,
      onClick = refreshAction,
      iconSize = 14.dp,
    )
    if (editAction != null && tier != WidgetSizeTier.COMPACT) {
      Spacer(GlanceModifier.width(5.dp))
      WidgetIconButton(
        iconRes = R.drawable.ic_w_tune,
        contentDescription = lCtx.getString(LocR.string.widget_customize_cd),
        tint = colors.onSurfaceVariant,
        backgroundColor = colors.cardSurface,
        onClick = editAction,
        iconSize = 14.dp,
      )
    }
  }
}

@Composable
private fun WeatherEmptyState(
  lCtx: Context,
  colors: WidgetColorTokens,
  tier: WidgetSizeTier,
  hasLocationPermission: Boolean,
  editAction: Action?,
) {
  Column(
    modifier = GlanceModifier.fillMaxSize(),
    horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
    verticalAlignment = Alignment.Vertical.CenterVertically,
  ) {
    Row(
      modifier = GlanceModifier.fillMaxWidth(),
      verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
      Spacer(GlanceModifier.defaultWeight())
      if (editAction != null) {
        WidgetIconButton(
          iconRes = R.drawable.ic_w_tune,
          contentDescription = lCtx.getString(LocR.string.widget_customize_cd),
          tint = colors.onSurfaceVariant,
          backgroundColor = colors.cardSurface,
          onClick = editAction,
          iconSize = 14.dp,
        )
      }
    }
    Column(
      modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
      horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
      verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
      Image(
        provider = ImageProvider(R.drawable.ic_w_partly_cloudy),
        contentDescription = null,
        contentScale = ContentScale.Fit,
        colorFilter = ColorFilter.tint(colors.primary),
        modifier = GlanceModifier.size(if (tier == WidgetSizeTier.COMPACT) 28.dp else 36.dp),
      )
      Spacer(GlanceModifier.height(6.dp))
      Text(
        text = lCtx.getString(LocR.string.widget_weather_name),
        style = TextStyle(color = colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
      )
      Spacer(GlanceModifier.height(4.dp))
      Text(
        text =
          if (hasLocationPermission) lCtx.getString(LocR.string.widget_tap_load_weather)
          else lCtx.getString(LocR.string.widget_perm_needed_tap),
        style = TextStyle(color = colors.onSurfaceVariant, fontSize = 11.sp, textAlign = TextAlign.Center),
      )
    }
  }
}

class WeatherWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = WeatherGlanceWidget()

  override fun onEnabled(context: Context) {
    super.onEnabled(context)
    WidgetUpdateCoordinator.ensurePeriodicSync(context)
  }
}
