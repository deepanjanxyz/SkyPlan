package com.deepanjanxyz.skyplan.features.today

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deepanjanxyz.skyplan.core.calendar.BengaliCalendarEngine
import com.deepanjanxyz.skyplan.core.calendar.BengaliFestivalsCatalog
import com.deepanjanxyz.skyplan.core.calendar.CalendarDisplayFocus
import com.deepanjanxyz.skyplan.core.calendar.CalendarLocalizer
import com.deepanjanxyz.skyplan.core.calendar.GregorianDate
import com.deepanjanxyz.skyplan.core.calendar.localizedDayMonth
import com.deepanjanxyz.skyplan.core.calendar.localizedFull
import com.deepanjanxyz.skyplan.core.calendar.localizedLine
import com.deepanjanxyz.skyplan.core.calendar.localizedName
import com.deepanjanxyz.skyplan.core.calendar.localizedReadable
import com.deepanjanxyz.skyplan.core.calendar.localizedShort
import com.deepanjanxyz.skyplan.core.calendar.localizedTitle
import com.deepanjanxyz.skyplan.core.calendar.localizedWeekdayName
import com.deepanjanxyz.skyplan.core.localization.R as LocR
import com.deepanjanxyz.skyplan.core.reminders.ReminderItem
import com.deepanjanxyz.skyplan.core.reminders.SnoozeOption
import com.deepanjanxyz.skyplan.core.weather.RainForecastStatus
import com.deepanjanxyz.skyplan.core.weather.TemperatureFormatter
import com.deepanjanxyz.skyplan.core.weather.localizedLabel
import com.deepanjanxyz.skyplan.core.weather.localizedProviderSource
import com.deepanjanxyz.skyplan.core.weather.localizedSummaryText
import com.deepanjanxyz.skyplan.core.weather.localizedSunrise
import com.deepanjanxyz.skyplan.core.weather.localizedSunset
import com.deepanjanxyz.skyplan.features.weather.HourlyWeatherTimelineStrip
import com.deepanjanxyz.skyplan.features.weather.weatherIconFor
import java.util.Locale

@Composable
fun TodayScreen(
  viewModel: TodayViewModel,
  @DrawableRes heroBannerResId: Int,
  onOpenCalendar: () -> Unit,
  onOpenWeather: () -> Unit,
  onOpenReminders: () -> Unit,
  onQuickAddReminder: (GregorianDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWide = maxWidth >= 720.dp

    if (isWide) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        LazyColumn(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
          item {
            TodayBengaliHeroCard(
              state = state,
              heroBannerResId = heroBannerResId,
              onOpenCalendar = onOpenCalendar,
            )
          }
          item {
            TodayWeatherCard(
              state = state,
              onOpenWeather = onOpenWeather,
            )
          }
        }
        LazyColumn(
          modifier = Modifier.weight(1f),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            RemindersHeaderRow(
              onOpenReminders = onOpenReminders,
              onQuickAdd = { onQuickAddReminder(state.todayDetail.gregorian) },
            )
          }
          if (state.upcomingReminders.isEmpty()) {
            item { EmptyTodayRemindersCard { onQuickAddReminder(state.todayDetail.gregorian) } }
          } else {
            items(state.upcomingReminders, key = { it.id }) { reminder ->
              TodayReminderRow(
                reminder = reminder,
                rainStatus = state.rainStatusByReminderId[reminder.id],
                useBengaliNumerals = state.preferences.useBengaliNumerals,
                showWeatherIndicators = state.preferences.showWeatherIndicators,
                onToggleComplete = { checked -> viewModel.toggleReminderComplete(reminder.id, checked) },
                onSnooze = { opt -> viewModel.snoozeReminder(reminder.id, opt) },
              )
            }
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          TodayBengaliHeroCard(
            state = state,
            heroBannerResId = heroBannerResId,
            onOpenCalendar = onOpenCalendar,
          )
        }
        item {
          TodayWeatherCard(
            state = state,
            onOpenWeather = onOpenWeather,
          )
        }
        item {
          RemindersHeaderRow(
            onOpenReminders = onOpenReminders,
            onQuickAdd = { onQuickAddReminder(state.todayDetail.gregorian) },
          )
        }
        if (state.upcomingReminders.isEmpty()) {
          item { EmptyTodayRemindersCard { onQuickAddReminder(state.todayDetail.gregorian) } }
        } else {
          items(state.upcomingReminders, key = { it.id }) { reminder ->
            TodayReminderRow(
              reminder = reminder,
              rainStatus = state.rainStatusByReminderId[reminder.id],
              useBengaliNumerals = state.preferences.useBengaliNumerals,
              showWeatherIndicators = state.preferences.showWeatherIndicators,
              onToggleComplete = { checked -> viewModel.toggleReminderComplete(reminder.id, checked) },
              onSnooze = { opt -> viewModel.snoozeReminder(reminder.id, opt) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TodayBengaliHeroCard(
  state: TodayUiState,
  @DrawableRes heroBannerResId: Int,
  onOpenCalendar: () -> Unit,
) {
  val context = LocalContext.current
  val detail = state.todayDetail
  val bn = detail.bengali
  val prefs = state.preferences
  val useRegional = prefs.useBengaliNumerals
  val showBengali = prefs.showBengaliCalendarDetails
  val showEnglish = prefs.showGregorianDates || !showBengali
  val bengaliPrimary =
    showBengali && prefs.calendarDisplayFocus != CalendarDisplayFocus.ENGLISH

  val sunriseText =
    state.todayDailyForecast?.localizedSunrise(context)
      ?: CalendarLocalizer.formatDigits(context, detail.sunriseFormatted, useRegional)
  val sunsetText =
    state.todayDailyForecast?.localizedSunset(context)
      ?: CalendarLocalizer.formatDigits(context, detail.sunsetFormatted, useRegional)

  val todayFestival =
    if (prefs.showPujasAndFestivals) {
      BengaliFestivalsCatalog.eventsForDate(detail.gregorian, bn, detail.panchang).firstOrNull()
    } else null

  Card(
    shape = MaterialTheme.shapes.extraLarge,
    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenCalendar),
  ) {
    Box(modifier = Modifier.fillMaxWidth()) {
      Image(
        painter = painterResource(id = heroBannerResId),
        contentDescription = stringResource(LocR.string.today_horizon_cd),
        contentScale = ContentScale.Crop,
        modifier = Modifier.matchParentSize(),
      )
      Box(
        modifier =
          Modifier.matchParentSize()
            .background(
              Brush.verticalGradient(
                colors =
                  listOf(
                    MaterialTheme.colorScheme.scrim.copy(alpha = 0.55f),
                    MaterialTheme.colorScheme.scrim.copy(alpha = 0.80f),
                  )
              )
            )
      )
      Column(
        modifier = Modifier.fillMaxWidth().padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          if (showBengali) {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
              shape = MaterialTheme.shapes.small,
            ) {
              Text(
                text = bn.season.localizedName(context),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          } else {
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.92f),
              shape = MaterialTheme.shapes.small,
            ) {
              Text(
                text = detail.gregorian.localizedWeekdayName(context),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
              )
            }
          }
          Icon(
            Icons.Rounded.CalendarMonth,
            contentDescription = stringResource(LocR.string.cal_open_full_cd),
            tint = MaterialTheme.colorScheme.inverseOnSurface,
          )
        }

        if (bengaliPrimary) {
          Text(
            text = bn.localizedFull(context, useRegional),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.inverseOnSurface,
          )
          if (showEnglish) {
            Text(
              text = "${detail.gregorian.localizedReadable(context)} · ${detail.gregorian.localizedWeekdayName(context)}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.9f),
            )
          }
        } else {
          Text(
            text = "${detail.gregorian.localizedReadable(context)}",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.inverseOnSurface,
          )
          if (showBengali) {
            Text(
              text = "${bn.localizedFull(context, useRegional)} · ${detail.gregorian.localizedWeekdayName(context)}",
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.9f),
            )
          }
        }

        if (showBengali) {
          Text(
            text = detail.panchang.localizedLine(context),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.85f),
          )
        }

        Row(
          horizontalArrangement = Arrangement.spacedBy(16.dp),
          modifier = Modifier.padding(top = 2.dp),
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              Icons.Rounded.WbSunny,
              contentDescription = stringResource(LocR.string.cal_sunrise_label),
              modifier = Modifier.size(16.dp),
              tint = MaterialTheme.colorScheme.tertiaryContainer,
            )
            Text(
              text = stringResource(LocR.string.cal_sunrise_fmt, sunriseText),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.inverseOnSurface,
            )
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
          ) {
            Icon(
              Icons.Rounded.WbTwilight,
              contentDescription = stringResource(LocR.string.cal_sunset_label),
              modifier = Modifier.size(16.dp),
              tint = MaterialTheme.colorScheme.primaryContainer,
            )
            Text(
              text = stringResource(LocR.string.cal_sunset_fmt, sunsetText),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.inverseOnSurface,
            )
          }
        }

        todayFestival?.let { festival ->
          Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.92f),
            shape = MaterialTheme.shapes.small,
          ) {
            Text(
              text = festival.localizedTitle(context),
              style = MaterialTheme.typography.labelMedium,
              fontWeight = FontWeight.SemiBold,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            )
          }
        }
      }
    }
  }
}

@Composable
private fun TodayWeatherCard(
  state: TodayUiState,
  onOpenWeather: () -> Unit,
) {
  val context = LocalContext.current
  val weather = state.weather
  val useF = state.preferences.useFahrenheit

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    modifier = Modifier.fillMaxWidth().clickable(onClick = onOpenWeather),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      if (weather == null) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.SpaceBetween,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = stringResource(LocR.string.today_live_weather),
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = stringResource(LocR.string.today_tap_set_location),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          FilledTonalButton(onClick = onOpenWeather) {
            Text(stringResource(LocR.string.today_set_location))
          }
        }
      } else {
        val condLabel = weather.current.condition.localizedLabel(context)
        val sourceLabel = localizedProviderSource(context, weather.providerSource)
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Column(modifier = Modifier.weight(1f)) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Icon(
                Icons.Rounded.LocationOn,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary,
              )
              Text(
                text = weather.locationLabel,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
              )
            }
            Text(
              text =
                String.format(
                  Locale.US,
                  "%.2f°, %.2f° · %s · %s",
                  weather.latitude,
                  weather.longitude,
                  sourceLabel,
                  condLabel,
                ),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              imageVector = weatherIconFor(weather.current.condition, weather.current.isDay),
              contentDescription = condLabel,
              modifier = Modifier.size(30.dp),
              tint = MaterialTheme.colorScheme.primary,
            )
            Text(
              text = TemperatureFormatter.format(weather.current.temperatureCelsius, useF),
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.Bold,
            )
          }
        }

        HourlyWeatherTimelineStrip(
          hourly = weather.hourly.take(12),
          useFahrenheit = useF,
        )
      }
    }
  }
}

@Composable
private fun RemindersHeaderRow(
  onOpenReminders: () -> Unit,
  onQuickAdd: () -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(
      text = stringResource(LocR.string.today_upcoming_reminders),
      style = MaterialTheme.typography.titleMedium,
      fontWeight = FontWeight.Bold,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
      TextButton(onClick = onOpenReminders) { Text(stringResource(LocR.string.btn_view_all)) }
      FilledTonalButton(
        onClick = onQuickAdd,
        modifier = Modifier.testTag("today_quick_add_reminder"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(stringResource(LocR.string.btn_add))
      }
    }
  }
}

@Composable
private fun TodayReminderRow(
  reminder: ReminderItem,
  rainStatus: RainForecastStatus?,
  useBengaliNumerals: Boolean,
  showWeatherIndicators: Boolean,
  onToggleComplete: (Boolean) -> Unit,
  onSnooze: (SnoozeOption) -> Unit,
) {
  val context = LocalContext.current
  val bn = BengaliCalendarEngine.convert(reminder.date)

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(verticalAlignment = Alignment.CenterVertically) {
        Checkbox(checked = reminder.isCompleted, onCheckedChange = onToggleComplete)
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = reminder.title,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
          )
          Text(
            text =
              "${reminder.formattedTime(context, useBengaliNumerals)} · ${reminder.date.localizedShort(context)} (${bn.localizedDayMonth(context, useBengaliNumerals)})",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        AssistChip(
          onClick = { onSnooze(SnoozeOption.FIFTEEN_MINUTES) },
          label = { Text(stringResource(SnoozeOption.FIFTEEN_MINUTES.labelRes)) },
        )
      }
      if (showWeatherIndicators && rainStatus is RainForecastStatus.Available && rainStatus.summary.willRain) {
        val isConflict = reminder.isOutdoorOrTravelHint()
        Surface(
          color =
            if (isConflict) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.secondaryContainer,
          shape = MaterialTheme.shapes.small,
          modifier = Modifier.fillMaxWidth().padding(start = 48.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Icon(
              imageVector = if (isConflict) Icons.Rounded.WarningAmber else Icons.Rounded.Umbrella,
              contentDescription = stringResource(LocR.string.reminders_rain_alert_cd),
              modifier = Modifier.size(14.dp),
            )
            Text(
              text = rainStatus.summary.localizedSummaryText(context),
              style = MaterialTheme.typography.labelSmall,
            )
          }
        }
      }
    }
  }
}

@Composable
private fun EmptyTodayRemindersCard(onQuickAdd: () -> Unit) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    modifier = Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).clickable(onClick = onQuickAdd),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(18.dp),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.SpaceBetween,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = stringResource(LocR.string.today_schedule_clear),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
        )
        Text(
          text = stringResource(LocR.string.today_schedule_clear_sub),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      FilledTonalButton(onClick = onQuickAdd) { Text(stringResource(LocR.string.btn_add)) }
    }
  }
}
