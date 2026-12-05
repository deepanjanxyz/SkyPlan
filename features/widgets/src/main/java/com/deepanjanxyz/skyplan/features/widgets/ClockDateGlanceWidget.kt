package com.deepanjanxyz.skyplan.features.widgets

import android.content.Context
import android.widget.RemoteViews
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.Action
import androidx.glance.action.clickable
import androidx.glance.appwidget.AndroidRemoteViews
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextAlign
import androidx.glance.text.TextStyle
import com.deepanjanxyz.skyplan.core.calendar.BengaliCalendarEngine
import com.deepanjanxyz.skyplan.core.calendar.CalendarDayDetail
import com.deepanjanxyz.skyplan.core.calendar.CalendarLocalizer
import com.deepanjanxyz.skyplan.core.calendar.GregorianDate
import com.deepanjanxyz.skyplan.core.calendar.SolarTimesCalculator
import com.deepanjanxyz.skyplan.core.calendar.localizedDayMonth
import com.deepanjanxyz.skyplan.core.calendar.localizedFull
import com.deepanjanxyz.skyplan.core.calendar.localizedLine
import com.deepanjanxyz.skyplan.core.calendar.localizedName
import com.deepanjanxyz.skyplan.core.calendar.localizedReadable
import com.deepanjanxyz.skyplan.core.calendar.localizedShort
import com.deepanjanxyz.skyplan.core.calendar.localizedWeekdayName
import com.deepanjanxyz.skyplan.core.localization.R as LocR
import com.deepanjanxyz.skyplan.core.localization.localized
import com.deepanjanxyz.skyplan.core.location.LocationTracker
import com.deepanjanxyz.skyplan.core.weather.AppPreferencesRepository
import com.deepanjanxyz.skyplan.core.weather.DailyForecastItem
import com.deepanjanxyz.skyplan.core.weather.WeatherRepository
import com.deepanjanxyz.skyplan.core.weather.localizedSunrise
import com.deepanjanxyz.skyplan.core.weather.localizedSunset
import kotlinx.coroutines.flow.first

class ClockDateGlanceWidget : GlanceAppWidget() {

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
      if (appWidgetId != -1) WidgetConfigStore(context).getClockDateConfig(appWidgetId)
      else ClockDateWidgetConfig()

    val prefs = AppPreferencesRepository(context).preferencesFlow.first()
    val weather = WeatherRepository.create(context, LocationTracker(context)).getCachedWeatherSync()
    val today = GregorianDate.today()
    val lat = weather?.latitude ?: prefs.manualLatitude ?: SolarTimesCalculator.KOLKATA_LAT
    val lon = weather?.longitude ?: prefs.manualLongitude ?: SolarTimesCalculator.KOLKATA_LON
    val todayDaily = weather?.daily?.firstOrNull { it.dateIso == today.toIsoString() }

    val dayDetail =
      BengaliCalendarEngine.getDayDetail(
        date = today,
        mode = prefs.calendarMode,
        latitude = lat,
        longitude = lon,
        overrideSunrise = todayDaily?.formattedSunrise(),
        overrideSunset = todayDaily?.formattedSunset(),
      )

    val useRegionalNumerals =
      when (config.numeralOverride) {
        WidgetNumeralOverride.FOLLOW_APP -> prefs.useBengaliNumerals
        WidgetNumeralOverride.BENGALI -> true
        WidgetNumeralOverride.ENGLISH -> false
      }

    provideContent {
      GlanceTheme {
        ClockDateWidgetContent(
          actionContext = context,
          lCtx = lCtx,
          appWidgetId = appWidgetId,
          config = config,
          dayDetail = dayDetail,
          todayDaily = todayDaily,
          useRegionalNumerals = useRegionalNumerals,
        )
      }
    }
  }
}

@Composable
private fun ClockDateWidgetContent(
  actionContext: Context,
  lCtx: Context,
  appWidgetId: Int,
  config: ClockDateWidgetConfig,
  dayDetail: CalendarDayDetail,
  todayDaily: DailyForecastItem?,
  useRegionalNumerals: Boolean,
) {
  val colors = resolveWidgetColors(config.themeStyle)
  val tier = WidgetResponsiveSizes.classify(LocalSize.current)
  val bn = dayDetail.bengali
  val today = dayDetail.gregorian

  val bengaliLine =
    if (tier == WidgetSizeTier.COMPACT) bn.localizedDayMonth(lCtx, useRegionalNumerals)
    else bn.localizedFull(lCtx, useRegionalNumerals)
  val englishLine =
    if (tier == WidgetSizeTier.COMPACT) today.localizedShort(lCtx)
    else "${today.localizedWeekdayName(lCtx)}, ${today.localizedReadable(lCtx)}"

  val openCalendarChooser =
    actionStartActivity(WidgetDeepLinks.launchCalendarChooserIntent(actionContext))
  val editAction: Action? =
    if (appWidgetId != -1) {
      actionStartActivity(WidgetDeepLinks.configureWidgetIntent(actionContext, appWidgetId))
    } else {
      null
    }

  val clockLayoutRes =
    when (tier) {
      WidgetSizeTier.COMPACT ->
        when (config.themeStyle) {
          WidgetThemeStyle.LIGHT -> R.layout.widget_text_clock_compact_light
          WidgetThemeStyle.DARK -> R.layout.widget_text_clock_compact_dark
          WidgetThemeStyle.AUTO, WidgetThemeStyle.TINTED -> R.layout.widget_text_clock_compact
        }
      WidgetSizeTier.LARGE, WidgetSizeTier.EXTRA_LARGE ->
        when (config.themeStyle) {
          WidgetThemeStyle.LIGHT -> R.layout.widget_text_clock_large_light
          WidgetThemeStyle.DARK -> R.layout.widget_text_clock_large_dark
          WidgetThemeStyle.AUTO, WidgetThemeStyle.TINTED -> R.layout.widget_text_clock_large
        }
      else ->
        when (config.themeStyle) {
          WidgetThemeStyle.LIGHT -> R.layout.widget_text_clock_light
          WidgetThemeStyle.DARK -> R.layout.widget_text_clock_dark
          WidgetThemeStyle.AUTO, WidgetThemeStyle.TINTED -> R.layout.widget_text_clock
        }
    }
  val clockRemoteViews = RemoteViews(actionContext.packageName, clockLayoutRes)

  val outerPadding =
    when (tier) {
      WidgetSizeTier.COMPACT, WidgetSizeTier.WIDE_COMPACT -> 12.dp
      WidgetSizeTier.MEDIUM, WidgetSizeTier.TALL -> 14.dp
      WidgetSizeTier.LARGE, WidgetSizeTier.EXTRA_LARGE -> 16.dp
    }

  val sunriseText =
    todayDaily?.localizedSunrise(lCtx)
      ?: CalendarLocalizer.formatDigits(lCtx, dayDetail.sunriseFormatted, useRegionalNumerals)
  val sunsetText =
    todayDaily?.localizedSunset(lCtx)
      ?: CalendarLocalizer.formatDigits(lCtx, dayDetail.sunsetFormatted, useRegionalNumerals)

  Column(
    modifier =
      GlanceModifier.fillMaxSize()
        .background(colors.surface)
        .cornerRadius(22.dp)
        .padding(outerPadding)
        .clickable(openCalendarChooser),
  ) {
    if (tier != WidgetSizeTier.COMPACT && (config.showSeason || editAction != null)) {
      Row(
        modifier = GlanceModifier.fillMaxWidth(),
        verticalAlignment = Alignment.Vertical.CenterVertically,
      ) {
        if (config.showSeason) {
          Text(
            text = bn.season.localizedName(lCtx),
            style = TextStyle(color = colors.onSecondaryContainer, fontSize = 11.sp, fontWeight = FontWeight.Medium),
            modifier =
              GlanceModifier.background(colors.secondaryContainer)
                .cornerRadius(10.dp)
                .padding(horizontal = 8.dp, vertical = 4.dp),
            maxLines = 1,
          )
        }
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
    }

    if (tier == WidgetSizeTier.WIDE_COMPACT) {
      Row(
        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
        verticalAlignment = Alignment.Vertical.CenterVertically,
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
      ) {
        if (config.showClock) {
          Column(
            modifier = GlanceModifier.defaultWeight(),
            horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
            verticalAlignment = Alignment.Vertical.CenterVertically,
          ) {
            AndroidRemoteViews(remoteViews = clockRemoteViews)
          }
        }
        Column(
          modifier = GlanceModifier.defaultWeight(),
          horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
          verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
          if (config.showBengaliDate) {
            Text(
              text = bengaliLine,
              style = TextStyle(color = colors.primary, fontSize = 15.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
              maxLines = 1,
            )
          }
          if (config.showGregorianDate) {
            Spacer(GlanceModifier.height(4.dp))
            Text(
              text = englishLine,
              style = TextStyle(color = colors.onSurface, fontSize = 11.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center),
              modifier =
                GlanceModifier.background(colors.cardSurface)
                  .cornerRadius(8.dp)
                  .padding(horizontal = 8.dp, vertical = 3.dp),
              maxLines = 1,
            )
          }
        }
      }
    } else {
      Column(
        modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        verticalAlignment = Alignment.Vertical.CenterVertically,
      ) {
        if (config.showClock) {
          AndroidRemoteViews(remoteViews = clockRemoteViews)
          Spacer(GlanceModifier.height(4.dp))
        }
        if (config.showBengaliDate) {
          val dateSize =
            when (tier) {
              WidgetSizeTier.COMPACT -> 15.sp
              WidgetSizeTier.MEDIUM, WidgetSizeTier.TALL -> 17.sp
              WidgetSizeTier.LARGE, WidgetSizeTier.EXTRA_LARGE -> 20.sp
              WidgetSizeTier.WIDE_COMPACT -> 15.sp
            }
          Text(
            text = bengaliLine,
            style = TextStyle(color = colors.primary, fontSize = dateSize, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
            maxLines = 1,
          )
        }
        if (config.showSeason && tier != WidgetSizeTier.COMPACT) {
          Spacer(GlanceModifier.height(2.dp))
          Text(
            text = "${today.localizedWeekdayName(lCtx)} · ${bn.month.localizedName(lCtx)}",
            style = TextStyle(color = colors.onSurfaceVariant, fontSize = 12.sp, textAlign = TextAlign.Center),
            maxLines = 1,
          )
        }
      }
    }

    if (tier != WidgetSizeTier.WIDE_COMPACT) {
      val showExtraPanjika =
        tier == WidgetSizeTier.TALL || tier == WidgetSizeTier.LARGE || tier == WidgetSizeTier.EXTRA_LARGE
      if (config.showGregorianDate || showExtraPanjika) {
        Column(
          modifier =
            GlanceModifier.fillMaxWidth()
              .background(colors.cardSurface)
              .cornerRadius(14.dp)
              .padding(horizontal = 10.dp, vertical = 7.dp),
          horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        ) {
          if (config.showGregorianDate) {
            Text(
              text = englishLine,
              style = TextStyle(color = colors.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center),
              maxLines = 1,
            )
          }
          if (showExtraPanjika) {
            Spacer(GlanceModifier.height(3.dp))
            Text(
              text = "${dayDetail.panchang.localizedLine(lCtx)} · ↑ $sunriseText ↓ $sunsetText",
              style = TextStyle(color = colors.onSurfaceVariant, fontSize = 10.sp, textAlign = TextAlign.Center),
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

class ClockDateWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = ClockDateGlanceWidget()

  override fun onEnabled(context: Context) {
    super.onEnabled(context)
    WidgetUpdateCoordinator.ensurePeriodicSync(context)
  }
}
