package com.deepanjanxyz.weather.features.widgets

import android.content.Context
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
import androidx.glance.action.clickable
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
import com.deepanjanxyz.weather.core.calendar.BengaliCalendarEngine
import com.deepanjanxyz.weather.core.calendar.GregorianDate
import com.deepanjanxyz.weather.core.calendar.localizedDayMonth
import com.deepanjanxyz.weather.core.calendar.localizedName
import com.deepanjanxyz.weather.core.calendar.localizedShort
import com.deepanjanxyz.weather.core.calendar.localizedWeekdayName
import com.deepanjanxyz.weather.core.localization.LocalizedNumerals
import com.deepanjanxyz.weather.core.localization.R as LocR
import com.deepanjanxyz.weather.core.localization.localized
import com.deepanjanxyz.weather.core.location.LocationTracker
import com.deepanjanxyz.weather.core.reminders.ReminderItem
import com.deepanjanxyz.weather.core.reminders.ReminderRepositoryProvider
import com.deepanjanxyz.weather.core.weather.AppPreferencesRepository
import com.deepanjanxyz.weather.core.weather.TemperatureFormatter
import com.deepanjanxyz.weather.core.weather.WeatherRepository
import com.deepanjanxyz.weather.core.weather.WeatherSnapshot
import com.deepanjanxyz.weather.core.weather.localizedLabel
import kotlinx.coroutines.flow.first

class QuickSetGlanceWidget : GlanceAppWidget() {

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
      if (appWidgetId != -1) WidgetConfigStore(context).getQuickSetConfig(appWidgetId)
      else QuickSetWidgetConfig()

    val prefs = AppPreferencesRepository(context).preferencesFlow.first()
    val today = GregorianDate.today()
    val bn = BengaliCalendarEngine.convert(today, prefs.calendarMode)
    val weather = WeatherRepository.create(context, LocationTracker(context)).getCachedWeatherSync()
    val upcoming = ReminderRepositoryProvider.get(context).observeAll().first().filter { !it.isCompleted }.take(2)

    val tempText =
      weather?.let {
        TemperatureFormatter.format(it.current.temperatureCelsius, prefs.useFahrenheit)
      } ?: "--°"

    val dateLine =
      if (config.showBengaliDate) {
        "${bn.localizedDayMonth(lCtx, prefs.useBengaliNumerals)} · ${today.localizedShort(lCtx)}"
      } else {
        "${today.localizedWeekdayName(lCtx)}, ${today.localizedShort(lCtx)}"
      }

    provideContent {
      GlanceTheme {
        QuickSetWidgetContent(
          actionContext = context,
          lCtx = lCtx,
          appWidgetId = appWidgetId,
          config = config,
          dateStatus = dateLine,
          seasonStatus = "${bn.season.localizedName(lCtx)} · ${today.localizedWeekdayName(lCtx)}",
          weather = weather,
          tempText = tempText,
          upcoming = upcoming,
        )
      }
    }
  }
}

@Composable
private fun QuickSetWidgetContent(
  actionContext: Context,
  lCtx: Context,
  appWidgetId: Int,
  config: QuickSetWidgetConfig,
  dateStatus: String,
  seasonStatus: String,
  weather: WeatherSnapshot?,
  tempText: String,
  upcoming: List<ReminderItem>,
) {
  val colors = resolveWidgetColors(config.themeStyle)
  val tier = WidgetResponsiveSizes.classify(LocalSize.current)
  val openChooser = actionStartActivity(WidgetDeepLinks.launchCalendarChooserIntent(actionContext))
  val openToday = actionStartActivity(WidgetDeepLinks.launchAppIntent(actionContext, targetTab = "today"))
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
        .padding(if (tier == WidgetSizeTier.COMPACT) 12.dp else 14.dp),
  ) {
    Row(
      modifier = GlanceModifier.fillMaxWidth().clickable(openChooser),
      verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
      Column(modifier = GlanceModifier.defaultWeight()) {
        Text(
          text = dateStatus,
          style = TextStyle(color = colors.primary, fontSize = 13.sp, fontWeight = FontWeight.Bold),
          maxLines = 1,
        )
        if (config.showBengaliDate && tier != WidgetSizeTier.COMPACT && tier != WidgetSizeTier.WIDE_COMPACT) {
          Text(
            text = seasonStatus,
            style = TextStyle(color = colors.onSurfaceVariant, fontSize = 10.sp),
            maxLines = 1,
          )
        }
      }
      if (config.showWeather && weather != null) {
        Row(
          modifier =
            GlanceModifier.background(colors.cardSurface)
              .cornerRadius(10.dp)
              .padding(horizontal = 8.dp, vertical = 4.dp),
          verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
          Image(
            provider = ImageProvider(weatherDrawableFor(weather.current.condition, weather.current.isDay)),
            contentDescription = weather.current.condition.localizedLabel(lCtx),
            contentScale = ContentScale.Fit,
            colorFilter = ColorFilter.tint(colors.primary),
            modifier = GlanceModifier.size(14.dp),
          )
          Spacer(GlanceModifier.width(4.dp))
          Text(
            text = tempText,
            style = TextStyle(color = colors.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Bold),
          )
        }
      }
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

    Column(
      modifier = GlanceModifier.fillMaxWidth().defaultWeight().clickable(openToday),
      verticalAlignment = Alignment.Vertical.CenterVertically,
      horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
    ) {
      if (upcoming.isEmpty()) {
        Text(
          text = lCtx.getString(LocR.string.widget_no_reminders_tap_below),
          style = TextStyle(color = colors.onSurfaceVariant, fontSize = 11.sp, textAlign = TextAlign.Center),
          maxLines = 2,
        )
      } else {
        val showCount = if (tier == WidgetSizeTier.EXTRA_LARGE || tier == WidgetSizeTier.TALL) 2 else 1
        upcoming.take(showCount).forEachIndexed { idx, item ->
          if (idx > 0) Spacer(GlanceModifier.height(4.dp))
          Row(
            modifier =
              GlanceModifier.fillMaxWidth()
                .background(colors.cardSurface)
                .cornerRadius(10.dp)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
          ) {
            Text(
              text = item.formattedTime(lCtx),
              style = TextStyle(color = colors.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold),
            )
            Spacer(GlanceModifier.width(8.dp))
            Text(
              text = item.title,
              style = TextStyle(color = colors.onSurface, fontSize = 12.sp, fontWeight = FontWeight.Medium),
              modifier = GlanceModifier.defaultWeight(),
              maxLines = 1,
            )
          }
        }
      }
    }

    Text(
      text = lCtx.getString(LocR.string.widget_quick_schedule),
      style = TextStyle(color = colors.onSurfaceVariant, fontSize = 10.sp, fontWeight = FontWeight.Medium),
    )
    Spacer(GlanceModifier.height(4.dp))

    when (tier) {
      WidgetSizeTier.COMPACT, WidgetSizeTier.TALL -> {
        val rows = listOf(listOf(8, 12), listOf(17, 20))
        rows.forEachIndexed { rIdx, pair ->
          if (rIdx > 0) Spacer(GlanceModifier.height(5.dp))
          SlotButtonRow(actionContext = actionContext, lCtx = lCtx, hours = pair, colors = colors)
        }
      }
      WidgetSizeTier.EXTRA_LARGE -> {
        val rows = listOf(listOf(8, 11, 14), listOf(17, 19, 21))
        rows.forEachIndexed { rIdx, triple ->
          if (rIdx > 0) Spacer(GlanceModifier.height(6.dp))
          SlotButtonRow(actionContext = actionContext, lCtx = lCtx, hours = triple, colors = colors)
        }
      }
      WidgetSizeTier.WIDE_COMPACT, WidgetSizeTier.MEDIUM, WidgetSizeTier.LARGE -> {
        val rowHours = if (tier == WidgetSizeTier.MEDIUM) listOf(9, 14, 19) else listOf(8, 12, 17, 20)
        SlotButtonRow(actionContext = actionContext, lCtx = lCtx, hours = rowHours, colors = colors)
      }
    }
  }
}

@Composable
private fun SlotButtonRow(
  actionContext: Context,
  lCtx: Context,
  hours: List<Int>,
  colors: WidgetColorTokens,
) {
  Row(modifier = GlanceModifier.fillMaxWidth()) {
    hours.forEachIndexed { idx, hour ->
      if (idx > 0) Spacer(GlanceModifier.width(5.dp))
      val slotIntent =
        WidgetDeepLinks.launchAppIntent(
          context = actionContext,
          targetTab = "reminders",
          openQuickAdd = true,
          prefillHour = hour,
          prefillMinute = 0,
        )
      Text(
        text = LocalizedNumerals.formatHour24(lCtx, hour),
        style =
          TextStyle(
            color = colors.onPrimaryContainer,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
          ),
        modifier =
          GlanceModifier.defaultWeight()
            .background(colors.primaryContainer)
            .cornerRadius(10.dp)
            .padding(vertical = 7.dp, horizontal = 4.dp)
            .clickable(actionStartActivity(slotIntent)),
      )
    }
  }
}

class QuickSetWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = QuickSetGlanceWidget()

  override fun onEnabled(context: Context) {
    super.onEnabled(context)
    WidgetUpdateCoordinator.ensurePeriodicSync(context)
  }
}
