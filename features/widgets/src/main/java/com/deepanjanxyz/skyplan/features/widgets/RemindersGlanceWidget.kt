package com.deepanjanxyz.skyplan.features.widgets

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
import androidx.glance.action.actionParametersOf
import androidx.glance.action.clickable
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.GlanceAppWidgetManager
import androidx.glance.appwidget.GlanceAppWidgetReceiver
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity
import androidx.glance.appwidget.cornerRadius
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.appwidget.provideContent
import androidx.glance.background
import androidx.glance.layout.Alignment
import androidx.glance.layout.Box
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
import com.deepanjanxyz.skyplan.core.calendar.BengaliCalendarEngine
import com.deepanjanxyz.skyplan.core.calendar.GregorianDate
import com.deepanjanxyz.skyplan.core.calendar.localizedDayMonth
import com.deepanjanxyz.skyplan.core.calendar.localizedShort
import com.deepanjanxyz.skyplan.core.localization.R as LocR
import com.deepanjanxyz.skyplan.core.localization.localized
import com.deepanjanxyz.skyplan.core.location.LocationTracker
import com.deepanjanxyz.skyplan.core.reminders.ReminderItem
import com.deepanjanxyz.skyplan.core.reminders.ReminderRepositoryProvider
import com.deepanjanxyz.skyplan.core.weather.AppPreferencesRepository
import com.deepanjanxyz.skyplan.core.weather.RainForecastStatus
import com.deepanjanxyz.skyplan.core.weather.WeatherRepository
import com.deepanjanxyz.skyplan.core.weather.WeatherSnapshot
import kotlinx.coroutines.flow.first

class RemindersGlanceWidget : GlanceAppWidget() {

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
      if (appWidgetId != -1) WidgetConfigStore(context).getRemindersConfig(appWidgetId)
      else RemindersWidgetConfig()

    val repo = ReminderRepositoryProvider.get(context)
    val reminders = repo.observeAll().first().filter { !it.isCompleted }.take(8)
    val weather = WeatherRepository.create(context, LocationTracker(context)).getCachedWeatherSync()
    val prefs = AppPreferencesRepository(context).preferencesFlow.first()

    val today = GregorianDate.today()
    val bn = BengaliCalendarEngine.convert(today, prefs.calendarMode)
    val bengaliTodayLabel = bn.localizedDayMonth(lCtx, prefs.useBengaliNumerals)

    provideContent {
      GlanceTheme {
        RemindersWidgetContent(
          actionContext = context,
          lCtx = lCtx,
          appWidgetId = appWidgetId,
          config = config,
          bengaliTodayLabel = bengaliTodayLabel,
          useRegionalNumerals = prefs.useBengaliNumerals,
          reminders = reminders,
          weather = weather,
        )
      }
    }
  }
}

@Composable
private fun RemindersWidgetContent(
  actionContext: Context,
  lCtx: Context,
  appWidgetId: Int,
  config: RemindersWidgetConfig,
  bengaliTodayLabel: String,
  useRegionalNumerals: Boolean,
  reminders: List<ReminderItem>,
  weather: WeatherSnapshot?,
) {
  val colors = resolveWidgetColors(config.themeStyle)
  val tier = WidgetResponsiveSizes.classify(LocalSize.current)

  val openReminders =
    actionStartActivity(WidgetDeepLinks.launchAppIntent(actionContext, targetTab = "reminders"))
  val openQuickAdd =
    actionStartActivity(
      WidgetDeepLinks.launchAppIntent(
        actionContext,
        targetTab = "reminders",
        openQuickAdd = true,
        prefillHour = 9,
        prefillMinute = 0,
      )
    )
  val editAction =
    if (appWidgetId != -1) {
      actionStartActivity(WidgetDeepLinks.configureWidgetIntent(actionContext, appWidgetId))
    } else {
      null
    }

  val maxVisible =
    when (tier) {
      WidgetSizeTier.COMPACT, WidgetSizeTier.WIDE_COMPACT -> 2
      WidgetSizeTier.MEDIUM, WidgetSizeTier.TALL -> 4
      WidgetSizeTier.LARGE -> 5
      WidgetSizeTier.EXTRA_LARGE -> 8
    }
  val visibleReminders = reminders.take(maxVisible)

  Column(
    modifier =
      GlanceModifier.fillMaxSize()
        .background(colors.surface)
        .cornerRadius(22.dp)
        .padding(if (tier == WidgetSizeTier.COMPACT) 12.dp else 14.dp),
  ) {
    Row(
      modifier = GlanceModifier.fillMaxWidth(),
      verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
      Column(modifier = GlanceModifier.defaultWeight().clickable(openReminders)) {
        Text(
          text = lCtx.getString(LocR.string.cal_reminders_count, reminders.size),
          style = TextStyle(color = colors.onSurface, fontSize = 14.sp, fontWeight = FontWeight.Bold),
        )
        if (config.showBengaliDate && tier != WidgetSizeTier.COMPACT) {
          Text(
            text = bengaliTodayLabel,
            style = TextStyle(color = colors.primary, fontSize = 11.sp, fontWeight = FontWeight.Medium),
          )
        }
      }
      Row(verticalAlignment = Alignment.Vertical.CenterVertically) {
        if (editAction != null && tier != WidgetSizeTier.COMPACT) {
          WidgetIconButton(
            iconRes = R.drawable.ic_w_tune,
            contentDescription = lCtx.getString(LocR.string.widget_customize_cd),
            tint = colors.onSurfaceVariant,
            backgroundColor = colors.cardSurface,
            onClick = editAction,
            iconSize = 14.dp,
          )
          Spacer(GlanceModifier.width(6.dp))
        }
        WidgetIconButton(
          iconRes = R.drawable.ic_w_add,
          contentDescription = lCtx.getString(LocR.string.reminders_add_cd),
          tint = colors.onPrimaryContainer,
          backgroundColor = colors.primaryContainer,
          onClick = openQuickAdd,
          iconSize = 16.dp,
        )
      }
    }

    Spacer(GlanceModifier.height(8.dp))

    if (visibleReminders.isEmpty()) {
      Column(
        modifier =
          GlanceModifier.fillMaxSize()
            .defaultWeight()
            .background(colors.cardSurface)
            .cornerRadius(16.dp)
            .padding(12.dp)
            .clickable(openQuickAdd),
        verticalAlignment = Alignment.Vertical.CenterVertically,
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
      ) {
        Image(
          provider = ImageProvider(R.drawable.ic_w_calendar),
          contentDescription = null,
          contentScale = ContentScale.Fit,
          colorFilter = ColorFilter.tint(colors.primary),
          modifier = GlanceModifier.size(if (tier == WidgetSizeTier.COMPACT) 24.dp else 30.dp),
        )
        Spacer(GlanceModifier.height(6.dp))
        Text(
          text = lCtx.getString(LocR.string.widget_no_reminders),
          style = TextStyle(color = colors.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center),
        )
        Spacer(GlanceModifier.height(4.dp))
        Text(
          text = lCtx.getString(LocR.string.widget_tap_schedule_rain),
          style = TextStyle(color = colors.primary, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
        )
      }
    } else {
      LazyColumn(modifier = GlanceModifier.fillMaxSize().defaultWeight()) {
        items(visibleReminders, itemId = { it.id }) { item ->
          val rainStatus =
            if (config.showRainBadge) weather?.rainForecastFor(item.date.toIsoString(), item.hour)
            else null
          val rainProb =
            if (rainStatus is RainForecastStatus.Available && rainStatus.summary.willRain) {
              rainStatus.summary.hourProbabilityPercent ?: rainStatus.summary.maxProbabilityPercent
            } else {
              null
            }

          val subtitle =
            if (tier == WidgetSizeTier.LARGE || tier == WidgetSizeTier.EXTRA_LARGE) {
              val bnDate = BengaliCalendarEngine.convert(item.date)
              "${item.formattedTime(lCtx)} · ${item.date.localizedShort(lCtx)} (${bnDate.localizedDayMonth(lCtx, useRegionalNumerals)})"
            } else {
              "${item.formattedTime(lCtx)} · ${item.date.localizedShort(lCtx)}"
            }

          Column(modifier = GlanceModifier.fillMaxWidth().padding(bottom = 6.dp)) {
            Row(
              modifier =
                GlanceModifier.fillMaxWidth()
                  .background(colors.cardSurface)
                  .cornerRadius(12.dp)
                  .padding(horizontal = 10.dp, vertical = 7.dp)
                  .clickable(openReminders),
              verticalAlignment = Alignment.Vertical.CenterVertically,
            ) {
              Box(
                modifier =
                  GlanceModifier.background(colors.secondaryContainer)
                    .cornerRadius(8.dp)
                    .padding(6.dp)
                    .clickable(
                      actionRunCallback<ToggleReminderCompleteWidgetAction>(
                        actionParametersOf(
                          ToggleReminderCompleteWidgetAction.KEY_REMINDER_ID to item.id
                        )
                      )
                    ),
                contentAlignment = Alignment.Center,
              ) {
                Image(
                  provider = ImageProvider(R.drawable.ic_w_check),
                  contentDescription = lCtx.getString(LocR.string.widget_complete_cd),
                  contentScale = ContentScale.Fit,
                  colorFilter = ColorFilter.tint(colors.onSecondaryContainer),
                  modifier = GlanceModifier.size(14.dp),
                )
              }
              Spacer(GlanceModifier.width(8.dp))
              Column(modifier = GlanceModifier.defaultWeight()) {
                Text(
                  text = item.title,
                  style = TextStyle(color = colors.onSurface, fontSize = 13.sp, fontWeight = FontWeight.Medium),
                  maxLines = 1,
                )
                Text(
                  text = subtitle,
                  style = TextStyle(color = colors.onSurfaceVariant, fontSize = 11.sp),
                  maxLines = 1,
                )
              }
              if (rainProb != null && tier != WidgetSizeTier.COMPACT) {
                Spacer(GlanceModifier.width(6.dp))
                Text(
                  text = lCtx.getString(LocR.string.widget_rain_pct_fmt, rainProb),
                  style = TextStyle(color = colors.onRainContainer, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                  modifier =
                    GlanceModifier.background(colors.rainContainer)
                      .cornerRadius(8.dp)
                      .padding(horizontal = 6.dp, vertical = 3.dp),
                )
              }
            }
          }
        }
      }
    }
  }
}

class RemindersWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = RemindersGlanceWidget()

  override fun onEnabled(context: Context) {
    super.onEnabled(context)
    WidgetUpdateCoordinator.ensurePeriodicSync(context)
  }
}
