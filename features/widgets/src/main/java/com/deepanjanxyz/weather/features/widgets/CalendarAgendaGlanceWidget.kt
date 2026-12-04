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
import com.deepanjanxyz.weather.core.calendar.BengaliFestivalsCatalog
import com.deepanjanxyz.weather.core.calendar.CalendarDayDetail
import com.deepanjanxyz.weather.core.calendar.CalendarDisplayFocus
import com.deepanjanxyz.weather.core.calendar.CalendarEventType
import com.deepanjanxyz.weather.core.calendar.CalendarLocalizer
import com.deepanjanxyz.weather.core.calendar.CalendarMarkerEvent
import com.deepanjanxyz.weather.core.calendar.GregorianDate
import com.deepanjanxyz.weather.core.calendar.SolarTimesCalculator
import com.deepanjanxyz.weather.core.calendar.localizedDayMonth
import com.deepanjanxyz.weather.core.calendar.localizedFull
import com.deepanjanxyz.weather.core.calendar.localizedLine
import com.deepanjanxyz.weather.core.calendar.localizedName
import com.deepanjanxyz.weather.core.calendar.localizedReadable
import com.deepanjanxyz.weather.core.calendar.localizedShort
import com.deepanjanxyz.weather.core.calendar.localizedTitle
import com.deepanjanxyz.weather.core.calendar.localizedTypeBadge
import com.deepanjanxyz.weather.core.calendar.localizedWeekdayName
import com.deepanjanxyz.weather.core.localization.R as LocR
import com.deepanjanxyz.weather.core.localization.localized
import com.deepanjanxyz.weather.core.location.LocationTracker
import com.deepanjanxyz.weather.core.reminders.ReminderRepositoryProvider
import com.deepanjanxyz.weather.core.weather.AppPreferencesRepository
import com.deepanjanxyz.weather.core.weather.RainForecastStatus
import com.deepanjanxyz.weather.core.weather.WeatherRepository
import kotlinx.coroutines.flow.first

private data class AgendaWidgetRow(
  val title: String,
  val subtitle: String,
  val tag: String,
  val isToday: Boolean,
  val rainBadge: String? = null,
)

class CalendarAgendaGlanceWidget : GlanceAppWidget() {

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
      if (appWidgetId != -1) WidgetConfigStore(context).getCalendarAgendaConfig(appWidgetId)
      else CalendarAgendaWidgetConfig()

    val prefs = AppPreferencesRepository(context).preferencesFlow.first()
    val weather = WeatherRepository.create(context, LocationTracker(context)).getCachedWeatherSync()
    val repo = ReminderRepositoryProvider.get(context)
    val allReminders = repo.observeAll().first().filter { !it.isCompleted }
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

    val useRegional =
      when (config.numeralOverride) {
        WidgetNumeralOverride.FOLLOW_APP -> prefs.useBengaliNumerals
        WidgetNumeralOverride.BENGALI -> true
        WidgetNumeralOverride.ENGLISH -> false
      }

    val agendaRows = mutableListOf<AgendaWidgetRow>()
    for (offset in 0 until 45) {
      if (agendaRows.size >= 8) break
      val date = today.plusDays(offset)
      val bn = BengaliCalendarEngine.convert(date, calMode)
      val dualDate = "${bn.localizedDayMonth(lCtx, useRegional)} · ${date.localizedShort(lCtx)}"

      if (config.showReminders) {
        allReminders.filter { it.date == date }.forEach { rem ->
          val rainStatus =
            if (config.showRainAlerts) weather?.rainForecastFor(rem.date.toIsoString(), rem.hour)
            else null
          val rainBadge =
            if (rainStatus is RainForecastStatus.Available && rainStatus.summary.willRain) {
              val pct = rainStatus.summary.hourProbabilityPercent ?: rainStatus.summary.maxProbabilityPercent
              lCtx.getString(LocR.string.widget_rain_pct_fmt, pct)
            } else null

          agendaRows.add(
            AgendaWidgetRow(
              title = rem.title,
              subtitle = "${rem.formattedTime(lCtx)} · $dualDate",
              tag = lCtx.getString(rem.category.labelRes),
              isToday = offset == 0,
              rainBadge = rainBadge,
            )
          )
        }
      }

      if (config.showFestivals) {
        val dayDetail = BengaliCalendarEngine.getDayDetail(date, calMode)
        val fests = BengaliFestivalsCatalog.eventsForDate(date, dayDetail.bengali, dayDetail.panchang)
        val custom =
          customEvents
            .filter { evt ->
              if (evt.repeatAnnually) evt.date.month == date.month && evt.date.dayOfMonth == date.dayOfMonth
              else evt.date == date
            }
            .map {
              CalendarMarkerEvent(
                title = it.title,
                bengaliTitle = it.note.takeIf { n -> n.isNotBlank() },
                type = CalendarEventType.CUSTOM_EVENT,
              )
            }
        (fests + custom).forEach { evt ->
          agendaRows.add(
            AgendaWidgetRow(
              title = evt.localizedTitle(lCtx),
              subtitle = dualDate,
              tag = evt.localizedTypeBadge(lCtx),
              isToday = offset == 0,
            )
          )
        }
      }
    }

    provideContent {
      GlanceTheme {
        CalendarAgendaWidgetContent(
          actionContext = context,
          lCtx = lCtx,
          appWidgetId = appWidgetId,
          config = config,
          todayDetail = todayDetail,
          agendaRows = agendaRows,
          useRegionalNumerals = useRegional,
        )
      }
    }
  }
}

@Composable
private fun CalendarAgendaWidgetContent(
  actionContext: Context,
  lCtx: Context,
  appWidgetId: Int,
  config: CalendarAgendaWidgetConfig,
  todayDetail: CalendarDayDetail,
  agendaRows: List<AgendaWidgetRow>,
  useRegionalNumerals: Boolean,
) {
  val colors = resolveWidgetColors(config.themeStyle)
  val tier = WidgetResponsiveSizes.classify(LocalSize.current)
  val bn = todayDetail.bengali
  val today = todayDetail.gregorian

  val openChooserAction =
    actionStartActivity(WidgetDeepLinks.launchCalendarChooserIntent(actionContext))
  val openAddAction =
    actionStartActivity(
      WidgetDeepLinks.launchAppIntent(actionContext, targetTab = "reminders", openQuickAdd = true)
    )
  val editAction: Action? =
    if (appWidgetId != -1) {
      actionStartActivity(WidgetDeepLinks.configureWidgetIntent(actionContext, appWidgetId))
    } else {
      null
    }

  val maxItems =
    when (tier) {
      WidgetSizeTier.COMPACT, WidgetSizeTier.WIDE_COMPACT -> 2
      WidgetSizeTier.MEDIUM, WidgetSizeTier.TALL -> 3
      WidgetSizeTier.LARGE -> 4
      WidgetSizeTier.EXTRA_LARGE -> 6
    }
  val visibleRows = agendaRows.take(maxItems)

  Column(
    modifier =
      GlanceModifier.fillMaxSize()
        .background(colors.surface)
        .cornerRadius(22.dp)
        .padding(if (tier == WidgetSizeTier.COMPACT) 11.dp else 14.dp),
  ) {
    // HEADER
    Row(
      modifier = GlanceModifier.fillMaxWidth().clickable(openChooserAction),
      verticalAlignment = Alignment.Vertical.CenterVertically,
    ) {
      Column(modifier = GlanceModifier.defaultWeight()) {
        val bnLine = bn.localizedFull(lCtx, useRegionalNumerals)
        val engLine = "${today.localizedWeekdayName(lCtx)}, ${today.localizedReadable(lCtx)}"

        Text(
          text = if (config.displayFocus == CalendarDisplayFocus.ENGLISH) engLine else bnLine,
          style =
            TextStyle(
              color = colors.primary,
              fontSize = if (tier == WidgetSizeTier.COMPACT) 13.sp else 14.sp,
              fontWeight = FontWeight.Bold,
            ),
          maxLines = 1,
        )
        Text(
          text = if (config.displayFocus == CalendarDisplayFocus.ENGLISH) bnLine else engLine,
          style = TextStyle(color = colors.onSurface, fontSize = 11.sp, fontWeight = FontWeight.Medium),
          maxLines = 1,
        )
        if (tier == WidgetSizeTier.LARGE || tier == WidgetSizeTier.EXTRA_LARGE) {
          Text(
            text = "${bn.season.localizedName(lCtx)} · ${todayDetail.panchang.localizedLine(lCtx)}",
            style = TextStyle(color = colors.onSurfaceVariant, fontSize = 10.sp),
            maxLines = 1,
          )
        }
      }

      if (editAction != null && tier != WidgetSizeTier.COMPACT) {
        WidgetIconButton(
          iconRes = R.drawable.ic_w_tune,
          contentDescription = lCtx.getString(LocR.string.widget_customize_cd),
          tint = colors.onSurfaceVariant,
          backgroundColor = colors.cardSurface,
          onClick = editAction,
          iconSize = 14.dp,
        )
        Spacer(GlanceModifier.width(5.dp))
      }
      WidgetIconButton(
        iconRes = R.drawable.ic_w_add,
        contentDescription = lCtx.getString(LocR.string.cal_add_reminder),
        tint = colors.onPrimaryContainer,
        backgroundColor = colors.primaryContainer,
        onClick = openAddAction,
        iconSize = 15.dp,
      )
    }

    Spacer(GlanceModifier.height(7.dp))

    if (visibleRows.isEmpty()) {
      Column(
        modifier =
          GlanceModifier.fillMaxWidth()
            .defaultWeight()
            .background(colors.cardSurface)
            .cornerRadius(14.dp)
            .padding(10.dp)
            .clickable(openChooserAction),
        horizontalAlignment = Alignment.Horizontal.CenterHorizontally,
        verticalAlignment = Alignment.Vertical.CenterVertically,
      ) {
        Image(
          provider = ImageProvider(R.drawable.ic_w_calendar),
          contentDescription = null,
          contentScale = ContentScale.Fit,
          colorFilter = ColorFilter.tint(colors.primary),
          modifier = GlanceModifier.size(24.dp),
        )
        Spacer(GlanceModifier.height(4.dp))
        Text(
          text = lCtx.getString(LocR.string.widget_cal_no_festivals_soon),
          style = TextStyle(color = colors.onSurfaceVariant, fontSize = 11.sp, textAlign = TextAlign.Center),
          maxLines = 2,
        )
      }
    } else {
      Column(
        modifier = GlanceModifier.fillMaxWidth().defaultWeight().clickable(openChooserAction),
      ) {
        visibleRows.forEachIndexed { idx, row ->
          if (idx > 0) Spacer(GlanceModifier.height(5.dp))
          Row(
            modifier =
              GlanceModifier.fillMaxWidth()
                .background(if (row.isToday) colors.primaryContainer else colors.cardSurface)
                .cornerRadius(11.dp)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.Vertical.CenterVertically,
          ) {
            Column(modifier = GlanceModifier.defaultWeight()) {
              Text(
                text = row.title,
                style =
                  TextStyle(
                    color = if (row.isToday) colors.onPrimaryContainer else colors.onSurface,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                  ),
                maxLines = 1,
              )
              Text(
                text = row.subtitle,
                style =
                  TextStyle(
                    color = if (row.isToday) colors.onPrimaryContainer else colors.onSurfaceVariant,
                    fontSize = 10.sp,
                  ),
                maxLines = 1,
              )
            }
            Spacer(GlanceModifier.width(6.dp))
            val badgeText = row.rainBadge ?: if (row.isToday) lCtx.getString(LocR.string.widget_cal_today_tag) else row.tag
            val badgeBg = if (row.rainBadge != null) colors.rainContainer else colors.secondaryContainer
            val badgeFg = if (row.rainBadge != null) colors.onRainContainer else colors.onSecondaryContainer
            Text(
              text = badgeText,
              style = TextStyle(color = badgeFg, fontSize = 9.sp, fontWeight = FontWeight.Bold),
              modifier =
                GlanceModifier.background(badgeBg)
                  .cornerRadius(8.dp)
                  .padding(horizontal = 6.dp, vertical = 3.dp),
              maxLines = 1,
            )
          }
        }
      }
    }
  }
}

class CalendarAgendaWidgetReceiver : GlanceAppWidgetReceiver() {
  override val glanceAppWidget: GlanceAppWidget = CalendarAgendaGlanceWidget()

  override fun onEnabled(context: Context) {
    super.onEnabled(context)
    WidgetUpdateCoordinator.ensurePeriodicSync(context)
  }
}
