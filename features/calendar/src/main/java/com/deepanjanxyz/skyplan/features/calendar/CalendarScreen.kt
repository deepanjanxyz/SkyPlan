package com.deepanjanxyz.skyplan.features.calendar

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.ChevronLeft
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Event
import androidx.compose.material.icons.rounded.Today
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.ViewAgenda
import androidx.compose.material.icons.rounded.ViewWeek
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.WbTwilight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deepanjanxyz.skyplan.core.calendar.CalendarDisplayFocus
import com.deepanjanxyz.skyplan.core.calendar.CalendarEventType
import com.deepanjanxyz.skyplan.core.calendar.CalendarHighlightStyle
import com.deepanjanxyz.skyplan.core.calendar.CalendarLayoutMode
import com.deepanjanxyz.skyplan.core.calendar.CalendarLocalizer
import com.deepanjanxyz.skyplan.core.calendar.GregorianDate
import com.deepanjanxyz.skyplan.core.calendar.localizedDayMonth
import com.deepanjanxyz.skyplan.core.calendar.localizedFull
import com.deepanjanxyz.skyplan.core.calendar.localizedLabel
import com.deepanjanxyz.skyplan.core.calendar.localizedLine
import com.deepanjanxyz.skyplan.core.calendar.localizedMonthName
import com.deepanjanxyz.skyplan.core.calendar.localizedName
import com.deepanjanxyz.skyplan.core.calendar.localizedReadable
import com.deepanjanxyz.skyplan.core.calendar.localizedShort
import com.deepanjanxyz.skyplan.core.calendar.localizedShortName
import com.deepanjanxyz.skyplan.core.calendar.localizedTitle
import com.deepanjanxyz.skyplan.core.calendar.localizedTypeBadge
import com.deepanjanxyz.skyplan.core.calendar.localizedWeekdayName
import com.deepanjanxyz.skyplan.core.localization.R as LocR
import com.deepanjanxyz.skyplan.core.weather.RainForecastStatus
import com.deepanjanxyz.skyplan.core.weather.localizedSummaryText
import com.deepanjanxyz.skyplan.core.weather.localizedSunrise
import com.deepanjanxyz.skyplan.core.weather.localizedSunset

@Composable
fun CalendarScreen(
  viewModel: CalendarViewModel,
  onAddReminderForDate: (GregorianDate) -> Unit,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  var showAddEventDialog by remember { mutableStateOf(false) }
  var showCustomizeSheet by remember { mutableStateOf(false) }

  BoxWithConstraints(modifier = modifier.fillMaxSize()) {
    val isWideScreen = maxWidth >= 720.dp

    if (isWideScreen) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        LazyColumn(
          modifier = Modifier.weight(1.15f).fillMaxHeight(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            CalendarHeaderCard(
              state = state,
              onPrevMonth = viewModel::previousMonth,
              onNextMonth = viewModel::nextMonth,
              onJumpToday = viewModel::jumpToToday,
              onToggleNumerals = viewModel::toggleBengaliNumerals,
              onLayoutModeChange = viewModel::setLayoutMode,
              onOpenCustomize = { showCustomizeSheet = true },
            )
          }
          item {
            CalendarPrimaryView(
              state = state,
              onSelectDate = viewModel::selectDate,
            )
          }
        }
        LazyColumn(
          modifier = Modifier.weight(0.95f).fillMaxHeight(),
          verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          item {
            DayDetailSection(
              state = state,
              onAddReminder = { onAddReminderForDate(state.selectedDate) },
              onToggleReminder = viewModel::toggleReminderComplete,
              onOpenAddEvent = { showAddEventDialog = true },
              onDeleteCustomEvent = viewModel::deleteCustomEvent,
            )
          }
        }
      }
    } else {
      LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          CalendarHeaderCard(
            state = state,
            onPrevMonth = viewModel::previousMonth,
            onNextMonth = viewModel::nextMonth,
            onJumpToday = viewModel::jumpToToday,
            onToggleNumerals = viewModel::toggleBengaliNumerals,
            onLayoutModeChange = viewModel::setLayoutMode,
            onOpenCustomize = { showCustomizeSheet = true },
          )
        }

        item {
          CalendarPrimaryView(
            state = state,
            onSelectDate = viewModel::selectDate,
          )
        }

        item {
          DayDetailSection(
            state = state,
            onAddReminder = { onAddReminderForDate(state.selectedDate) },
            onToggleReminder = viewModel::toggleReminderComplete,
            onOpenAddEvent = { showAddEventDialog = true },
            onDeleteCustomEvent = viewModel::deleteCustomEvent,
          )
        }
      }
    }
  }

  if (showAddEventDialog) {
    AddCustomEventDialog(
      selectedDate = state.selectedDate,
      onDismiss = { showAddEventDialog = false },
      onSave = { title, note, repeat ->
        viewModel.addCustomEvent(title, note, repeat)
        showAddEventDialog = false
      },
    )
  }

  if (showCustomizeSheet) {
    CalendarCustomizationSheet(
      state = state,
      onLayoutModeChange = viewModel::setLayoutMode,
      onDisplayFocusChange = viewModel::setDisplayFocus,
      onHighlightStyleChange = viewModel::setHighlightStyle,
      onCalendarModeChange = viewModel::setCalendarMode,
      onLanguageChange = viewModel::setLanguage,
      onToggleNumerals = viewModel::toggleBengaliNumerals,
      onToggleBengaliDetails = viewModel::setShowBengaliDetails,
      onToggleGregorianDates = viewModel::setShowGregorianDates,
      onTogglePujasAndFestivals = viewModel::setShowPujasAndFestivals,
      onToggleUserEventsAndReminders = viewModel::setShowUserEventsAndReminders,
      onToggleWeatherIndicators = viewModel::setShowWeatherIndicators,
      onDismiss = { showCustomizeSheet = false },
    )
  }
}

@Composable
private fun CalendarPrimaryView(
  state: CalendarUiState,
  onSelectDate: (GregorianDate) -> Unit,
) {
  when (state.layoutMode) {
    CalendarLayoutMode.MONTH_GRID ->
      MonthGridCard(
        cells = state.cells,
        displayFocus = state.displayFocus,
        highlightStyle = state.highlightStyle,
        useRegionalNumerals = state.useBengaliNumerals,
        showBengaliDetails = state.showBengaliDetails,
        showGregorianDates = state.showGregorianDates,
        showPujasAndFestivals = state.showPujasAndFestivals,
        showUserEventsAndReminders = state.showUserEventsAndReminders,
        showWeatherIndicators = state.showWeatherIndicators,
        onSelectDate = onSelectDate,
      )
    CalendarLayoutMode.WEEK_STRIP ->
      WeekStripCard(
        weekCells = state.weekCells,
        displayFocus = state.displayFocus,
        highlightStyle = state.highlightStyle,
        useRegionalNumerals = state.useBengaliNumerals,
        showBengaliDetails = state.showBengaliDetails,
        showGregorianDates = state.showGregorianDates,
        onSelectDate = onSelectDate,
      )
    CalendarLayoutMode.AGENDA ->
      AgendaTimelineCard(
        agendaDays = state.agendaDays,
        selectedDate = state.selectedDate,
        highlightStyle = state.highlightStyle,
        useRegionalNumerals = state.useBengaliNumerals,
        showBengaliDetails = state.showBengaliDetails,
        showGregorianDates = state.showGregorianDates,
        onSelectDate = onSelectDate,
      )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CalendarHeaderCard(
  state: CalendarUiState,
  onPrevMonth: () -> Unit,
  onNextMonth: () -> Unit,
  onJumpToday: () -> Unit,
  onToggleNumerals: () -> Unit,
  onLayoutModeChange: (CalendarLayoutMode) -> Unit,
  onOpenCustomize: () -> Unit,
) {
  val context = LocalContext.current
  val showBengali = state.showBengaliDetails
  val showEnglish = state.showGregorianDates || !showBengali

  val engYear = CalendarLocalizer.formatInt(context, state.displayedMonth.year, false)
  val englishMonthHeader = "${state.displayedMonth.localizedMonthName(context)} $engYear"

  val bnFirst = state.firstCellBn
  val bnLast = state.lastCellBn
  val bnYearStr = CalendarLocalizer.formatInt(context, bnFirst.year, state.useBengaliNumerals)
  val bnMonthHeader =
    if (bnFirst.month == bnLast.month) {
      "${bnFirst.month.localizedName(context)} $bnYearStr"
    } else {
      "${bnFirst.month.localizedName(context)} – ${bnLast.month.localizedName(context)} $bnYearStr"
    }
  val bnSeasonHeader =
    if (bnFirst.season == bnLast.season) bnFirst.season.localizedName(context)
    else "${bnFirst.season.localizedName(context)} – ${bnLast.season.localizedName(context)}"

  val bengaliPrimary =
    showBengali && state.displayFocus == CalendarDisplayFocus.BENGALI

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          if (bengaliPrimary) {
            Text(
              text = bnMonthHeader,
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
            )
            if (showEnglish) {
              Text(
                text = englishMonthHeader,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
              )
            }
          } else {
            if (showEnglish) {
              Text(
                text = englishMonthHeader,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
              )
            }
            if (showBengali) {
              Text(
                text = bnMonthHeader,
                style =
                  if (showEnglish) MaterialTheme.typography.bodyMedium
                  else MaterialTheme.typography.headlineSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = if (showEnglish) FontWeight.SemiBold else FontWeight.Bold,
              )
            }
          }
          if (showBengali) {
            Text(
              text = bnSeasonHeader,
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
        IconButton(onClick = onPrevMonth, modifier = Modifier.testTag("prev_month_button")) {
          Icon(Icons.Rounded.ChevronLeft, contentDescription = stringResource(LocR.string.cal_prev_month))
        }
        IconButton(onClick = onNextMonth, modifier = Modifier.testTag("next_month_button")) {
          Icon(Icons.Rounded.ChevronRight, contentDescription = stringResource(LocR.string.cal_next_month))
        }
        IconButton(
          onClick = onOpenCustomize,
          modifier = Modifier.testTag("customize_calendar_button"),
        ) {
          Icon(Icons.Rounded.Tune, contentDescription = stringResource(LocR.string.cal_customize_cd))
        }
      }

      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        FilledTonalButton(
          onClick = onJumpToday,
          modifier = Modifier.testTag("today_jump_button"),
        ) {
          Icon(Icons.Rounded.Today, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(LocR.string.cal_today))
        }

        FilterChip(
          selected = state.useBengaliNumerals,
          onClick = onToggleNumerals,
          leadingIcon = {
            Icon(Icons.Rounded.Translate, contentDescription = null, modifier = Modifier.size(16.dp))
          },
          label = { Text(CalendarLocalizer.numeralsChipLabel(context, state.useBengaliNumerals)) },
          modifier = Modifier.testTag("toggle_bengali_numerals"),
        )
      }

      SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
        CalendarLayoutMode.entries.forEachIndexed { idx, mode ->
          val icon =
            when (mode) {
              CalendarLayoutMode.MONTH_GRID -> Icons.Rounded.CalendarMonth
              CalendarLayoutMode.WEEK_STRIP -> Icons.Rounded.ViewWeek
              CalendarLayoutMode.AGENDA -> Icons.Rounded.ViewAgenda
            }
          SegmentedButton(
            selected = state.layoutMode == mode,
            onClick = { onLayoutModeChange(mode) },
            shape = SegmentedButtonDefaults.itemShape(index = idx, count = CalendarLayoutMode.entries.size),
            icon = { Icon(icon, contentDescription = null, modifier = Modifier.size(16.dp)) },
          ) {
            Text(mode.localizedLabel(context), maxLines = 1, overflow = TextOverflow.Ellipsis)
          }
        }
      }
    }
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MonthGridCard(
  cells: List<CalendarGridCell>,
  displayFocus: CalendarDisplayFocus,
  highlightStyle: CalendarHighlightStyle,
  useRegionalNumerals: Boolean,
  showBengaliDetails: Boolean,
  showGregorianDates: Boolean,
  showPujasAndFestivals: Boolean,
  showUserEventsAndReminders: Boolean,
  showWeatherIndicators: Boolean,
  onSelectDate: (GregorianDate) -> Unit,
) {
  val context = LocalContext.current
  val weekdays = CalendarLocalizer.weekdaysShort(context)
  val todayAccent = Color(highlightStyle.todayAccentArgb)
  val todayContainer = Color(highlightStyle.todayContainerArgb)
  val effectiveShowEnglish = showGregorianDates || !showBengaliDetails
  val bengaliPrimary =
    showBengaliDetails && displayFocus == CalendarDisplayFocus.BENGALI

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(10.dp),
      verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
      Row(modifier = Modifier.fillMaxWidth()) {
        weekdays.forEachIndexed { idx, label ->
          Box(
            modifier = Modifier.weight(1f),
            contentAlignment = Alignment.Center,
          ) {
            Text(
              text = label,
              style = MaterialTheme.typography.labelSmall,
              color =
                if (idx == 0) todayAccent
                else MaterialTheme.colorScheme.onSurfaceVariant,
              fontWeight = FontWeight.SemiBold,
            )
          }
        }
      }

      val rows = cells.chunked(7)
      rows.forEach { week ->
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          week.forEach { cell ->
            val containerColor =
              when {
                cell.isToday -> todayContainer
                cell.isSelected -> MaterialTheme.colorScheme.primaryContainer
                cell.isCurrentMonth -> MaterialTheme.colorScheme.surface
                else -> MaterialTheme.colorScheme.surfaceContainerLowest.copy(alpha = 0.5f)
              }
            val border =
              when {
                cell.isToday && cell.isSelected -> BorderStroke(2.dp, todayAccent)
                cell.isToday -> BorderStroke(1.5.dp, todayAccent)
                cell.isSelected -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                else -> null
              }

            val engDay = CalendarLocalizer.formatInt(context, cell.date.dayOfMonth, false)
            val bnDayText =
              CalendarLocalizer.formatInt(context, cell.bengaliDate.dayOfMonth, useRegionalNumerals)
            val bnCellLabel =
              if (cell.bengaliDate.dayOfMonth == 1)
                "$bnDayText ${cell.bengaliDate.month.localizedShortName(context)}"
              else bnDayText

            Surface(
              modifier =
                Modifier.weight(1f)
                  .aspectRatio(0.84f)
                  .clip(MaterialTheme.shapes.small)
                  .clickable { onSelectDate(cell.date) },
              color = containerColor,
              border = border,
              shape = MaterialTheme.shapes.small,
            ) {
              Column(
                modifier = Modifier.fillMaxSize().padding(3.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween,
              ) {
                if (bengaliPrimary) {
                  Text(
                    text = bnCellLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (cell.isToday || cell.isSelected) FontWeight.Bold else FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Clip,
                    color =
                      when {
                        cell.isToday -> todayAccent
                        !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                        cell.date.dayOfWeekSundayZero == 0 -> todayAccent
                        else -> MaterialTheme.colorScheme.onSurface
                      },
                  )
                  if (effectiveShowEnglish) {
                    Text(
                      text = engDay,
                      style = MaterialTheme.typography.labelSmall,
                      maxLines = 1,
                      color =
                        if (cell.isCurrentMonth) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    )
                  }
                } else {
                  if (effectiveShowEnglish) {
                    Text(
                      text = engDay,
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = if (cell.isToday || cell.isSelected) FontWeight.Bold else FontWeight.Medium,
                      color =
                        when {
                          cell.isToday -> todayAccent
                          !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f)
                          cell.date.dayOfWeekSundayZero == 0 -> todayAccent
                          else -> MaterialTheme.colorScheme.onSurface
                        },
                    )
                  }
                  if (showBengaliDetails) {
                    Text(
                      text = bnCellLabel,
                      style = MaterialTheme.typography.labelSmall,
                      maxLines = 1,
                      overflow = TextOverflow.Clip,
                      color =
                        if (cell.isCurrentMonth) MaterialTheme.colorScheme.secondary
                        else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f),
                    )
                  }
                }

                Row(
                  horizontalArrangement = Arrangement.spacedBy(3.dp),
                  modifier = Modifier.height(6.dp),
                ) {
                  if (showUserEventsAndReminders && cell.reminderCount > 0) {
                    Box(
                      modifier =
                        Modifier.size(5.dp)
                          .clip(CircleShape)
                          .background(MaterialTheme.colorScheme.primary)
                    )
                  }
                  if (showPujasAndFestivals && cell.hasFestivalOrEvent) {
                    Box(
                      modifier =
                        Modifier.size(5.dp)
                          .clip(CircleShape)
                          .background(MaterialTheme.colorScheme.tertiary)
                    )
                  }
                  if (showWeatherIndicators && cell.hasRainRisk) {
                    Box(
                      modifier =
                        Modifier.size(5.dp)
                          .clip(CircleShape)
                          .background(todayAccent)
                    )
                  }
                }
              }
            }
          }
        }
      }

      FlowRow(
        modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        LegendDot(color = todayAccent, label = stringResource(LocR.string.cal_legend_today))
        if (showUserEventsAndReminders) {
          LegendDot(color = MaterialTheme.colorScheme.primary, label = stringResource(LocR.string.cal_legend_reminder))
        }
        if (showPujasAndFestivals) {
          LegendDot(color = MaterialTheme.colorScheme.tertiary, label = stringResource(LocR.string.cal_legend_festival))
        }
      }
    }
  }
}

@Composable
private fun WeekStripCard(
  weekCells: List<CalendarGridCell>,
  displayFocus: CalendarDisplayFocus,
  highlightStyle: CalendarHighlightStyle,
  useRegionalNumerals: Boolean,
  showBengaliDetails: Boolean,
  showGregorianDates: Boolean,
  onSelectDate: (GregorianDate) -> Unit,
) {
  val context = LocalContext.current
  val weekdays = CalendarLocalizer.weekdaysShort(context)
  val todayAccent = Color(highlightStyle.todayAccentArgb)
  val todayContainer = Color(highlightStyle.todayContainerArgb)
  val effectiveShowEnglish = showGregorianDates || !showBengaliDetails

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(10.dp),
      horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
      weekCells.forEachIndexed { idx, cell ->
        val containerColor =
          when {
            cell.isToday -> todayContainer
            cell.isSelected -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surface
          }
        val border =
          when {
            cell.isToday -> BorderStroke(1.5.dp, todayAccent)
            cell.isSelected -> BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
            else -> null
          }
        val engDay = CalendarLocalizer.formatInt(context, cell.date.dayOfMonth, false)
        val bnDay = CalendarLocalizer.formatInt(context, cell.bengaliDate.dayOfMonth, useRegionalNumerals)

        Surface(
          modifier =
            Modifier.weight(1f)
              .clip(MaterialTheme.shapes.small)
              .clickable { onSelectDate(cell.date) },
          color = containerColor,
          border = border,
          shape = MaterialTheme.shapes.small,
        ) {
          Column(
            modifier = Modifier.padding(vertical = 8.dp, horizontal = 2.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(3.dp),
          ) {
            Text(
              text = weekdays[idx],
              style = MaterialTheme.typography.labelSmall,
              color = if (idx == 0) todayAccent else MaterialTheme.colorScheme.onSurfaceVariant,
            )
            if (displayFocus == CalendarDisplayFocus.BENGALI && showBengaliDetails) {
              Text(
                text = bnDay,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
                color = if (cell.isToday) todayAccent else MaterialTheme.colorScheme.onSurface,
              )
              if (effectiveShowEnglish) {
                Text(text = engDay, style = MaterialTheme.typography.labelSmall)
              }
            } else {
              if (effectiveShowEnglish) {
                Text(
                  text = engDay,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = if (cell.isToday) todayAccent else MaterialTheme.colorScheme.onSurface,
                )
              }
              if (showBengaliDetails) {
                Text(
                  text = bnDay,
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.secondary,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AgendaTimelineCard(
  agendaDays: List<CalendarAgendaDay>,
  selectedDate: GregorianDate,
  highlightStyle: CalendarHighlightStyle,
  useRegionalNumerals: Boolean,
  showBengaliDetails: Boolean,
  showGregorianDates: Boolean,
  onSelectDate: (GregorianDate) -> Unit,
) {
  val context = LocalContext.current
  val todayAccent = Color(highlightStyle.todayAccentArgb)
  val todayContainer = Color(highlightStyle.todayContainerArgb)
  val effectiveShowEnglish = showGregorianDates || !showBengaliDetails

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(12.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Text(
        text = stringResource(LocR.string.cal_agenda_upcoming_title),
        style = MaterialTheme.typography.titleSmall,
        fontWeight = FontWeight.Bold,
      )
      if (agendaDays.isEmpty()) {
        Text(
          text = stringResource(LocR.string.cal_agenda_no_items),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      } else {
        agendaDays.take(15).forEach { day ->
          val isSelected = day.date == selectedDate
          Surface(
            color =
              when {
                day.isToday -> todayContainer
                isSelected -> MaterialTheme.colorScheme.primaryContainer
                else -> MaterialTheme.colorScheme.surface
              },
            border =
              when {
                day.isToday -> BorderStroke(1.dp, todayAccent)
                isSelected -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary)
                else -> null
              },
            shape = MaterialTheme.shapes.small,
            modifier =
              Modifier.fillMaxWidth()
                .clip(MaterialTheme.shapes.small)
                .clickable { onSelectDate(day.date) },
          ) {
            Column(
              modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
              verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                val titleDate =
                  buildString {
                    if (showBengaliDetails) {
                      append(day.bengaliDate.localizedDayMonth(context, useRegionalNumerals))
                      if (effectiveShowEnglish) append(" · ")
                    }
                    if (effectiveShowEnglish) {
                      append(day.date.localizedShort(context))
                    }
                  }
                Text(
                  text = titleDate,
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  color = if (day.isToday) todayAccent else MaterialTheme.colorScheme.onSurface,
                )
                if (day.isToday) {
                  Text(
                    text = stringResource(LocR.string.cal_legend_today),
                    style = MaterialTheme.typography.labelSmall,
                    color = todayAccent,
                    fontWeight = FontWeight.Bold,
                  )
                } else if (day.rainProbabilityPercent != null) {
                  Text(
                    text = stringResource(LocR.string.weather_rain_pct_fmt, day.rainProbabilityPercent),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                  )
                }
              }
              day.events.forEach { evt ->
                Text(
                  text = "• ${evt.localizedTitle(context)} (${evt.localizedTypeBadge(context)})",
                  style = MaterialTheme.typography.bodySmall,
                )
              }
              day.reminders.forEach { rem ->
                Text(
                  text = "• ${rem.formattedTime(context)} — ${rem.title}",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.primary,
                )
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun LegendDot(color: Color, label: String) {
  Row(
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(5.dp),
  ) {
    Box(modifier = Modifier.size(7.dp).clip(CircleShape).background(color))
    Text(
      text = label,
      style = MaterialTheme.typography.labelSmall,
      color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
  }
}

@Composable
private fun DayDetailSection(
  state: CalendarUiState,
  onAddReminder: () -> Unit,
  onToggleReminder: (Long, Boolean) -> Unit,
  onOpenAddEvent: () -> Unit,
  onDeleteCustomEvent: (Long) -> Unit,
) {
  val context = LocalContext.current
  val detail = state.selectedDayDetail
  val bn = detail.bengali
  val showBengali = state.showBengaliDetails
  val effectiveShowEnglish = state.showGregorianDates || !showBengali

  val sunriseText =
    state.selectedDayDailyForecast?.localizedSunrise(context)
      ?: CalendarLocalizer.formatDigits(context, detail.sunriseFormatted, state.useBengaliNumerals)
  val sunsetText =
    state.selectedDayDailyForecast?.localizedSunset(context)
      ?: CalendarLocalizer.formatDigits(context, detail.sunsetFormatted, state.useBengaliNumerals)

  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(16.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Column(modifier = Modifier.fillMaxWidth()) {
        if (effectiveShowEnglish) {
          Text(
            text = "${detail.gregorian.localizedWeekdayName(context)}, ${detail.gregorian.localizedReadable(context)}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }
        if (showBengali) {
          Text(
            text = bn.localizedFull(context, state.useBengaliNumerals),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "${bn.season.localizedName(context)} · ${detail.gregorian.localizedWeekdayName(context)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (showBengali) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = stringResource(LocR.string.cal_panchang_solar),
              style = MaterialTheme.typography.labelLarge,
              fontWeight = FontWeight.SemiBold,
            )
            Text(
              text = detail.panchang.localizedLine(context),
              style = MaterialTheme.typography.bodyMedium,
            )
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  Icons.Rounded.WbSunny,
                  contentDescription = stringResource(LocR.string.cal_sunrise_label),
                  modifier = Modifier.size(16.dp),
                  tint = MaterialTheme.colorScheme.tertiary,
                )
                Text(
                  text = stringResource(LocR.string.cal_sunrise_fmt, sunriseText),
                  style = MaterialTheme.typography.labelMedium,
                )
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
              ) {
                Icon(
                  Icons.Rounded.WbTwilight,
                  contentDescription = stringResource(LocR.string.cal_sunset_label),
                  modifier = Modifier.size(16.dp),
                  tint = MaterialTheme.colorScheme.primary,
                )
                Text(
                  text = stringResource(LocR.string.cal_sunset_fmt, sunsetText),
                  style = MaterialTheme.typography.labelMedium,
                )
              }
            }
          }
        }
      }

      if (state.showWeatherIndicators && state.selectedDayRainStatus is RainForecastStatus.Available) {
        val summary = state.selectedDayRainStatus.summary
        Surface(
          color =
            if (summary.willRain) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.surfaceContainerLow,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Icon(
              Icons.Rounded.Umbrella,
              contentDescription = stringResource(LocR.string.reminders_weather_forecast_cd),
              modifier = Modifier.size(18.dp),
            )
            Text(
              text = "${summary.locationLabel}: ${summary.localizedSummaryText(context)}",
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }
      }

      if (state.showPujasAndFestivals || state.showUserEventsAndReminders) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(LocR.string.cal_festivals_events),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
          )
          if (state.showUserEventsAndReminders) {
            TextButton(onClick = onOpenAddEvent) {
              Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
              Spacer(Modifier.width(4.dp))
              Text(stringResource(LocR.string.cal_add_event))
            }
          }
        }

        if (detail.events.isEmpty()) {
          Text(
            text = stringResource(LocR.string.cal_no_events),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          detail.events.forEach { evt ->
            val customMatch =
              if (evt.type == CalendarEventType.CUSTOM_EVENT) {
                state.selectedDayCustomEvents.firstOrNull { it.title == evt.title }
              } else null

            Surface(
              color =
                when (evt.type) {
                  CalendarEventType.BENGALI_FESTIVAL -> MaterialTheme.colorScheme.tertiaryContainer
                  CalendarEventType.SANKRANTI -> MaterialTheme.colorScheme.primaryContainer
                  CalendarEventType.PUBLIC_HOLIDAY -> MaterialTheme.colorScheme.secondaryContainer
                  CalendarEventType.CUSTOM_EVENT -> MaterialTheme.colorScheme.surfaceContainerHigh
                },
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(Icons.Rounded.Event, contentDescription = null, modifier = Modifier.size(18.dp))
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = evt.localizedTitle(context),
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                  )
                  Text(
                    text = evt.bengaliTitle ?: evt.localizedTypeBadge(context),
                    style = MaterialTheme.typography.bodySmall,
                  )
                }
                if (customMatch != null) {
                  IconButton(onClick = { onDeleteCustomEvent(customMatch.id) }) {
                    Icon(
                      Icons.Rounded.DeleteOutline,
                      contentDescription = stringResource(LocR.string.cal_delete_event_cd),
                    )
                  }
                }
              }
            }
          }
        }
      }

      if (state.showUserEventsAndReminders) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = stringResource(LocR.string.cal_reminders_count, state.selectedDayReminders.size),
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.SemiBold,
          )
          Button(
            onClick = onAddReminder,
            modifier = Modifier.testTag("calendar_add_reminder_button"),
          ) {
            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(stringResource(LocR.string.cal_add_reminder))
          }
        }

        if (state.selectedDayReminders.isEmpty()) {
          Text(
            text = stringResource(LocR.string.cal_no_reminders_day),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        } else {
          state.selectedDayReminders.forEach { reminder ->
            Surface(
              color = MaterialTheme.colorScheme.surface,
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.fillMaxWidth(),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Checkbox(
                  checked = reminder.isCompleted,
                  onCheckedChange = { checked -> onToggleReminder(reminder.id, checked) },
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = reminder.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                    textDecoration = if (reminder.isCompleted) TextDecoration.LineThrough else null,
                  )
                  Text(
                    text =
                      "${reminder.formattedTime(context)} · ${stringResource(reminder.category.labelRes)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                  )
                }
              }
            }
          }
        }
      }
    }
  }
}

@Composable
private fun AddCustomEventDialog(
  selectedDate: GregorianDate,
  onDismiss: () -> Unit,
  onSave: (title: String, note: String, repeatAnnually: Boolean) -> Unit,
) {
  val context = LocalContext.current
  var title by remember { mutableStateOf("") }
  var note by remember { mutableStateOf("") }
  var repeatAnnually by remember { mutableStateOf(true) }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(LocR.string.cal_add_event_title)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
          text = stringResource(LocR.string.cal_event_date_fmt, selectedDate.localizedReadable(context)),
          style = MaterialTheme.typography.labelMedium,
          color = MaterialTheme.colorScheme.primary,
        )
        OutlinedTextField(
          value = title,
          onValueChange = { title = it },
          label = { Text(stringResource(LocR.string.cal_event_title_label)) },
          placeholder = { Text(stringResource(LocR.string.cal_event_title_hint)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = note,
          onValueChange = { note = it },
          label = { Text(stringResource(LocR.string.cal_event_note_label)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
          Checkbox(checked = repeatAnnually, onCheckedChange = { repeatAnnually = it })
          Text(stringResource(LocR.string.cal_repeat_annually), style = MaterialTheme.typography.bodyMedium)
        }
      }
    },
    confirmButton = {
      Button(
        onClick = { if (title.isNotBlank()) onSave(title, note, repeatAnnually) },
        enabled = title.isNotBlank(),
      ) {
        Text(stringResource(LocR.string.btn_save))
      }
    },
    dismissButton = {
      OutlinedButton(onClick = onDismiss) { Text(stringResource(LocR.string.btn_cancel)) }
    },
  )
}
