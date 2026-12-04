package com.deepanjanxyz.weather.features.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.GlanceTheme
import androidx.glance.LocalSize
import androidx.glance.action.Action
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
import androidx.glance.layout.Box
import androidx.glance.layout.Column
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
import androidx.glance.unit.ColorProvider
import com.deepanjanxyz.weather.core.calendar.BengaliCalendarEngine
import com.deepanjanxyz.weather.core.calendar.BengaliDate
import com.deepanjanxyz.weather.core.calendar.CalendarDayDetail
import com.deepanjanxyz.weather.core.calendar.CalendarDisplayFocus
import com.deepanjanxyz.weather.core.calendar.CalendarHighlightStyle
import com.deepanjanxyz.weather.core.calendar.CalendarLocalizer
import com.deepanjanxyz.weather.core.calendar.GregorianDate
import com.deepanjanxyz.weather.core.calendar.SolarTimesCalculator
import com.deepanjanxyz.weather.core.calendar.localizedDayMonth
import com.deepanjanxyz.weather.core.calendar.localizedLine
import com.deepanjanxyz.weather.core.calendar.localizedMonthName
import com.deepanjanxyz.weather.core.calendar.localizedName
import com.deepanjanxyz.weather.core.calendar.localizedShort
import com.deepanjanxyz.weather.core.localization.R as LocR
import com.deepanjanxyz.weather.core.localization.localized
import com.deepanjanxyz.weather.core.location.LocationTracker
import com.deepanjanxyz.weather.core.reminders.ReminderRepositoryProvider
import com.deepanjanxyz.weather.core.weather.AppPreferencesRepository
import com.deepanjanxyz.weather.core.weather.WeatherRepository
import kotlinx.coroutines.flow.first

private data class WidgetGridCell(
  val date: GregorianDate,
  val bengaliDate: BengaliDate,
  val isCurrentMonth: Boolean,
  val isToday: Boolean,
  val hasEventOrReminder: Boolean,
)

class CalendarGridGlanceWidget : GlanceAppWidget() {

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
      if (appWidgetId != -1) WidgetConfigStore(context).getCalendarGridConfig(appWidgetId)
      else CalendarGridWidgetConfig()

    val prefs = AppPreferencesRepository(context).preferencesFlow.first()
    val weather = WeatherRepository.create(context, LocationTracker(context)).getCachedWeatherSync()
    val repo = ReminderRepositoryProvider.get(context)
    val activeReminders = repo.observeAll().first().filter { !it.isCompleted }
    val reminderDates = activeReminders.map { it.date.toIsoString() }.toSet()
    val customEvents = repo.observeCustomEvents().first()

    val today = GregorianDate.today()
    val calMode = prefs.calendarMode
    val lat = weather?.latitude ?: prefs.manualLatitude ?: SolarTimesCalculator.KOLKATA_LAT
    val lon = weather?.longitude ?: prefs.manualLongitude ?: SolarTimesCalculator.KOLKATA_LON
    val todayDaily = weather?.daily?.firstOrNull { it.dateIso == today.toIsoString() }

    val todayDetail =
      BengaliCalendarEngine.getDayDetail(
        date = today,
        mode = calMode,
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

    fun buildCell(date: GregorianDate, monthAnchor: GregorianDate): WidgetGridCell {
      val detail = BengaliCalendarEngine.getDayDetail(date, calMode)
      val hasCustom =
        customEvents.any { evt ->
          if (evt.repeatAnnually) evt.date.month == date.month && evt.date.dayOfMonth == date.dayOfMonth
          else evt.date == date
        }
      return WidgetGridCell(
        date = date,
        bengaliDate = detail.bengali,
        isCurrentMonth = date.month == monthAnchor.month && date.year == monthAnchor.year,
        isToday = date == today,
        hasEventOrReminder = detail.events.isNotEmpty() || hasCustom || reminderDates.contains(date.toIsoString()),
      )
    }

    val firstOfMonth = today.withDayOfMonth(1)
    val leading = firstOfMonth.dayOfWeekSundayZero
    val totalDays = today.lengthOfMonth()
    val totalCells = if (leading + totalDays > 35) 42 else 35
    val gridStart = firstOfMonth.plusDays(-leading)
    val monthCells = (0 until totalCells).map { buildCell(gridStart.plusDays(it), today) }

    val weekStart = today.plusDays(-today.dayOfWeekSundayZero)
    val weekCells = (0 until 7).map { buildCell(weekStart.plusDays(it), today) }

    provideContent {
      GlanceTheme {
        CalendarGridWidgetContent(
          actionContext = context,
          lCtx = lCtx,
          appWidgetId = appWidgetId,
          config = config,
          todayDetail = todayDetail,
          monthCells = monthCells,
          weekCells = weekCells,
          useRegionalNumerals = useRegionalNumerals,
        )
      }
    }
  }
}

@Composable
private fun CalendarGridWidgetContent(
  actionContext: Context,
  lCtx: Context,
  appWidgetId: Int,
  config: CalendarGridWidgetConfig,
  todayDetail: CalendarDayDetail,
  monthCells: List<WidgetGridCell>,
  weekCells: List<WidgetGridCell>,
  useRegionalNumerals: Boolean,
) {
  val colors = resolveWidgetColors(config.themeStyle)
  val tier = WidgetResponsiveSizes.classify(LocalSize.current)
  val today = todayDetail.gregorian
  val bn = todayDetail.bengali

  val todayAccent = ColorProvider(Color(config.highlightStyle.todayAccentArgb))
  val todayBg = ColorProvider(Color(config.highlightStyle.todayContainerArgb))
  val todayTextOnAccent = ColorProvider(Color.White)

  val openChooserAction =
    actionStartActivity(WidgetDeepLinks.launchCalendarChooserIntent(actionContext))
  val editAction: Action? =
    if (appWidgetId != -1) {
      actionStartActivity(WidgetDeepLinks.configureWidgetIntent(actionContext, appWidgetId))
    } else {
      null
    }

  val engYear = CalendarLocalizer.formatInt(lCtx, today.year, false)
  val bnYear = CalendarLocalizer.formatInt(lCtx, bn.year, useRegionalNumerals)
  val engHeader = "${today.localizedMonthName(lCtx)} $engYear"
  val bnHeader = "${bn.localizedDayMonth(lCtx, useRegionalNumerals)} $bnYear"

  val outerPadding =
    when (tier) {
      WidgetSizeTier.COMPACT, WidgetSizeTier.WIDE_COMPACT -> 10.dp
      WidgetSizeTier.MEDIUM, WidgetSizeTier.TALL -> 12.dp
      WidgetSizeTier.LARGE, WidgetSizeTier.EXTRA_LARGE -> 14.dp
    }

  val useWeekOnly = tier == WidgetSizeTier.COMPACT || tier == WidgetSizeTier.WIDE_COMPACT
  val rows = if (useWeekOnly) listOf(weekCells) else monthCells.chunked(7)
  val weekdays = CalendarLocalizer.weekdaysShort(lCtx)

  Column(
    modifier =
      GlanceModifier.fillMaxSize()
        .background(colors.surface)
        .cornerRadius(22.dp)
        .padding(outerPadding),
  ) {
    // HEADER
    Row(
      modifier = GlanceModifier.fillMaxWidth().clickable(openChooserAction),
      verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
      Column(modifier = GlanceModifier.defaultWeight()) {
        val primaryHeader =
          if (config.displayFocus == CalendarDisplayFocus.BENGALI) bnHeader else engHeader
        val secondaryHeader =
          if (config.displayFocus == CalendarDisplayFocus.BENGALI) today.localizedShort(lCtx)
          else "$bnHeader · ${bn.season.localizedName(lCtx)}"

        Text(
          text = primaryHeader,
          style =
            TextStyle(
              color = colors.onSurface,
              fontSize = if (tier == WidgetSizeTier.COMPACT) 12.sp else 14.sp,
              fontWeight = FontWeight.Bold,
            ),
          maxLines = 1,
        )
        Text(
          text = secondaryHeader,
          style =
            TextStyle(
              color = todayAccent,
              fontSize = if (tier == WidgetSizeTier.COMPACT) 10.sp else 11.sp,
              fontWeight = FontWeight.Medium,
            ),
          maxLines = 1,
        )
      }

      if (tier != WidgetSizeTier.COMPACT) {
        Text(
          text = lCtx.getString(LocR.string.widget_cal_switch_mode),
          style = TextStyle(color = colors.onPrimaryContainer, fontSize = 10.sp, fontWeight = FontWeight.Bold),
          modifier =
            GlanceModifier.background(colors.primaryContainer)
              .cornerRadius(10.dp)
              .padding(horizontal = 8.dp, vertical = 4.dp)
              .clickable(openChooserAction),
          maxLines = 1,
        )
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

    Spacer(GlanceModifier.height(6.dp))

    // WEEKDAY HEADERS
    Row(modifier = GlanceModifier.fillMaxWidth()) {
      weekdays.forEachIndexed { idx, label ->
        Text(
          text = label.take(2),
          style =
            TextStyle(
              color = if (idx == 0) todayAccent else colors.onSurfaceVariant,
              fontSize = 9.sp,
              fontWeight = FontWeight.Bold,
              textAlign = TextAlign.Center,
            ),
          modifier = GlanceModifier.defaultWeight(),
          maxLines = 1,
        )
      }
    }

    Spacer(GlanceModifier.height(3.dp))

    // GRID ROWS
    Column(
      modifier = GlanceModifier.fillMaxWidth().defaultWeight().clickable(openChooserAction),
      verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
      rows.forEach { week ->
        Row(
          modifier = GlanceModifier.fillMaxWidth().defaultWeight(),
          verticalAlignment = Alignment.Vertical.CenterVertically,
        ) {
          week.forEach { cell ->
            val engNum = CalendarLocalizer.formatInt(lCtx, cell.date.dayOfMonth, false)
            val bnNum = CalendarLocalizer.formatInt(lCtx, cell.bengaliDate.dayOfMonth, useRegionalNumerals)

            val topText =
              if (config.displayFocus == CalendarDisplayFocus.BENGALI) bnNum else engNum
            val bottomText =
              if (config.displayFocus == CalendarDisplayFocus.BENGALI) engNum else bnNum

            val cellBg =
              when {
                cell.isToday -> todayAccent
                cell.hasEventOrReminder && config.showEventDots && cell.isCurrentMonth -> colors.cardSurface
                else -> ColorProvider(Color.Transparent)
              }
            val topColor =
              when {
                cell.isToday -> todayTextOnAccent
                !cell.isCurrentMonth -> colors.onSurfaceVariant
                else -> colors.onSurface
              }
            val bottomColor =
              when {
                cell.isToday -> todayBg
                !cell.isCurrentMonth -> colors.onSurfaceVariant
                else -> todayAccent
              }

            Box(
              modifier =
                GlanceModifier.defaultWeight()
                  .background(cellBg)
                  .cornerRadius(8.dp)
                  .padding(vertical = 2.dp, horizontal = 1.dp),
              contentAlignment = Alignment.Center,
            ) {
              Column(horizontalAlignment = Alignment.Horizontal.CenterHorizontally) {
                Text(
                  text = topText,
                  style =
                    TextStyle(
                      color = topColor,
                      fontSize = if (useWeekOnly || tier == WidgetSizeTier.EXTRA_LARGE) 11.sp else 10.sp,
                      fontWeight = if (cell.isToday) FontWeight.Bold else FontWeight.Medium,
                      textAlign = TextAlign.Center,
                    ),
                  maxLines = 1,
                )
                Text(
                  text = bottomText,
                  style =
                    TextStyle(
                      color = bottomColor,
                      fontSize = if (useWeekOnly || tier == WidgetSizeTier.EXTRA_LARGE) 9.sp else 8.sp,
                      fontWeight = if (cell.isToday) FontWeight.Bold else FontWeight.Normal,
                      textAlign = TextAlign.Center,
                    ),
                  maxLines = 1,
                )
              }
            }
          }
        }
      }
    }

    if (config.showTithiAndSeason && (tier == WidgetSizeTier.LARGE || tier == WidgetSizeTier.EXTRA_LARGE || tier == WidgetSizeTier.TALL)) {
      Spacer(GlanceModifier.height(5.dp))
      Row(
        modifier =
          GlanceModifier.fillMaxWidth()
            .background(todayBg)
            .cornerRadius(10.dp)
            .padding(horizontal = 8.dp, vertical = 5.dp)
            .clickable(openChooserAction),
        verticalAlignment = Alignment.Vertical.CenterVertically,
      ) {
        Text(
          text = todayDetail.panchang.localizedLine(lCtx),
          style = TextStyle(color = todayAccent, fontSize = 10.sp, fontWeight = FontWeight.Bold),
          modifier = GlanceModifier.defaultWeight(),
          maxLines = 1,
        )
      }
    }
  }
}

class CalendarGridWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = CalendarGridGlanceWidget()

  override fun onEnabled(context: Context) {
    super.onEnabled(context)
    WidgetUpdateCoordinator.ensurePeriodicSync(context)
  }
}
