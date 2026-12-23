package com.deepanjanxyz.skyplan.features.reminders

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.deepanjanxyz.skyplan.core.calendar.BengaliCalendarEngine
import com.deepanjanxyz.skyplan.core.calendar.BengaliCalendarMode
import com.deepanjanxyz.skyplan.core.calendar.GregorianDate
import com.deepanjanxyz.skyplan.core.calendar.localizedDayMonth
import com.deepanjanxyz.skyplan.core.calendar.localizedName
import com.deepanjanxyz.skyplan.core.calendar.localizedReadable
import com.deepanjanxyz.skyplan.core.calendar.localizedShort
import com.deepanjanxyz.skyplan.core.calendar.localizedWeekdayName
import com.deepanjanxyz.skyplan.core.calendar.CalendarLocalizer
import com.deepanjanxyz.skyplan.core.localization.LocalizedNumerals
import com.deepanjanxyz.skyplan.core.localization.R as LocR
import com.deepanjanxyz.skyplan.core.reminders.ReminderCategory
import com.deepanjanxyz.skyplan.core.reminders.ReminderItem
import com.deepanjanxyz.skyplan.core.weather.RainForecastStatus
import com.deepanjanxyz.skyplan.core.weather.RainUnavailableReason
import com.deepanjanxyz.skyplan.core.weather.WeatherSnapshot
import com.deepanjanxyz.skyplan.core.weather.localizedSummaryText
import com.deepanjanxyz.skyplan.core.weather.localizedText
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun ReminderEditorSheet(
  initialReminder: ReminderItem? = null,
  initialDate: GregorianDate = GregorianDate.today(),
  initialHour: Int = 9,
  initialMinute: Int = 0,
  weatherSnapshot: WeatherSnapshot?,
  calendarMode: BengaliCalendarMode,
  useBengaliNumerals: Boolean,
  onDismiss: () -> Unit,
  onSave: (
    existingId: Long?,
    title: String,
    notes: String,
    date: GregorianDate,
    hour: Int,
    minute: Int,
    category: ReminderCategory,
  ) -> Unit,
) {
  val context = LocalContext.current
  val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
  var title by remember(initialReminder) { mutableStateOf(initialReminder?.title.orEmpty()) }
  var notes by remember(initialReminder) { mutableStateOf(initialReminder?.notes.orEmpty()) }
  var selectedDate by remember(initialReminder, initialDate) {
    mutableStateOf(initialReminder?.date ?: initialDate)
  }
  var selectedHour by remember(initialReminder, initialHour) {
    mutableIntStateOf(initialReminder?.hour ?: initialHour)
  }
  var selectedMinute by remember(initialReminder, initialMinute) {
    mutableIntStateOf(initialReminder?.minute ?: initialMinute)
  }
  var selectedCategory by remember(initialReminder) {
    mutableStateOf(initialReminder?.category ?: ReminderCategory.PERSONAL)
  }

  var showDatePicker by remember { mutableStateOf(false) }
  var showTimePicker by remember { mutableStateOf(false) }

  val bengaliDate = remember(selectedDate, calendarMode) {
    BengaliCalendarEngine.convert(selectedDate, calendarMode)
  }

  val rainStatus = remember(weatherSnapshot, selectedDate, selectedHour) {
    weatherSnapshot?.rainForecastFor(selectedDate.toIsoString(), selectedHour)
      ?: RainForecastStatus.Unavailable("", RainUnavailableReason.NO_WEATHER_LOADED)
  }

  val isOutdoorHint = remember(selectedCategory, title, notes) {
    if (selectedCategory.isOutdoorSensitive) true
    else {
      val combined = "$title $notes".lowercase(Locale.US)
      listOf("travel", "commute", "walk", "trip", "flight", "train", "outdoor", "picnic", "market", "puja", "drive")
        .any { combined.contains(it) }
    }
  }

  ModalBottomSheet(
    onDismissRequest = onDismiss,
    sheetState = sheetState,
  ) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text =
          if (initialReminder != null) stringResource(LocR.string.editor_edit_title)
          else stringResource(LocR.string.editor_new_title),
        style = MaterialTheme.typography.headlineSmall,
        fontWeight = FontWeight.Bold,
      )

      // live Bengali + Gregorian pill
      Surface(
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(modifier = Modifier.padding(12.dp)) {
          Text(
            text = "${selectedDate.localizedReadable(context)} · ${selectedDate.localizedWeekdayName(context)}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          val bengaliYear = CalendarLocalizer.formatInt(context, bengaliDate.year, useBengaliNumerals)
          Text(
            text =
              "${bengaliDate.localizedDayMonth(context, useBengaliNumerals)} $bengaliYear · ${bengaliDate.season.localizedName(context)}",
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = FontWeight.Medium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
        }
      }

      OutlinedTextField(
        value = title,
        onValueChange = { title = it },
        label = { Text(stringResource(LocR.string.editor_title_label)) },
        placeholder = { Text(stringResource(LocR.string.editor_title_hint)) },
        singleLine = true,
        modifier = Modifier.fillMaxWidth().testTag("reminder_title_input"),
      )

      OutlinedTextField(
        value = notes,
        onValueChange = { notes = it },
        label = { Text(stringResource(LocR.string.editor_notes_label)) },
        minLines = 2,
        maxLines = 3,
        modifier = Modifier.fillMaxWidth().testTag("reminder_notes_input"),
      )

      // date and time
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = { showDatePicker = true },
          modifier = Modifier.weight(1f).testTag("pick_date_button"),
        ) {
          Icon(Icons.Rounded.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(selectedDate.localizedShort(context))
        }
        OutlinedButton(
          onClick = { showTimePicker = true },
          modifier = Modifier.weight(1f).testTag("pick_time_button"),
        ) {
          Icon(Icons.Rounded.Schedule, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(
            LocalizedNumerals.formatHourMinute(
              context,
              selectedHour,
              selectedMinute,
              CalendarLocalizer.effectiveScript(context, useBengaliNumerals),
            )
          )
        }
      }

      // quick presets
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        listOf(8 to 0, 12 to 0, 17 to 0, 20 to 0).forEach { (h, m) ->
          FilterChip(
            selected = selectedHour == h && selectedMinute == m,
            onClick = {
              selectedHour = h
              selectedMinute = m
            },
            label = {
              Text(
                LocalizedNumerals.formatHourMinute(
                  context,
                  h,
                  m,
                  CalendarLocalizer.effectiveScript(context, useBengaliNumerals),
                )
              )
            },
          )
        }
      }

      // category chips
      Text(
        text = stringResource(LocR.string.editor_category_label),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )
      FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
      ) {
        ReminderCategory.entries.forEach { category ->
          FilterChip(
            selected = selectedCategory == category,
            onClick = { selectedCategory = category },
            label = { Text(stringResource(category.labelRes)) },
          )
        }
      }

      // rain and weather conflict
      when (rainStatus) {
        is RainForecastStatus.Available -> {
          val summary = rainStatus.summary
          val isConflict = summary.willRain && isOutdoorHint
          val containerColor =
            when {
              isConflict -> MaterialTheme.colorScheme.errorContainer
              summary.willRain -> MaterialTheme.colorScheme.secondaryContainer
              else -> MaterialTheme.colorScheme.surfaceContainerHigh
            }
          val contentColor =
            when {
              isConflict -> MaterialTheme.colorScheme.onErrorContainer
              summary.willRain -> MaterialTheme.colorScheme.onSecondaryContainer
              else -> MaterialTheme.colorScheme.onSurface
            }
          Surface(
            color = containerColor,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Row(
              modifier = Modifier.padding(12.dp),
              verticalAlignment = Alignment.Top,
              horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Icon(
                imageVector =
                  when {
                    isConflict -> Icons.Rounded.WarningAmber
                    summary.willRain -> Icons.Rounded.Umbrella
                    else -> Icons.Rounded.WbSunny
                  },
                contentDescription = stringResource(LocR.string.reminders_weather_forecast_cd),
                tint = contentColor,
              )
              Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                  text =
                    when {
                      isConflict -> stringResource(LocR.string.editor_rain_conflict_title)
                      summary.willRain -> stringResource(LocR.string.editor_rain_forecast_title_fmt, summary.locationLabel)
                      else -> stringResource(LocR.string.editor_weather_outlook_title_fmt, summary.locationLabel)
                    },
                  style = MaterialTheme.typography.labelLarge,
                  fontWeight = FontWeight.SemiBold,
                  color = contentColor,
                )
                Text(
                  text = summary.localizedSummaryText(context),
                  style = MaterialTheme.typography.bodySmall,
                  color = contentColor,
                )
              }
            }
          }
        }
        is RainForecastStatus.Unavailable -> {
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            shape = MaterialTheme.shapes.medium,
            modifier = Modifier.fillMaxWidth(),
          ) {
            Text(
              text = rainStatus.localizedText(context, previewHint = true),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
              modifier = Modifier.padding(12.dp),
            )
          }
        }
      }

      Spacer(Modifier.height(4.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onDismiss,
          modifier = Modifier.weight(1f),
        ) {
          Text(stringResource(LocR.string.btn_cancel))
        }
        Button(
          onClick = {
            if (title.isNotBlank()) {
              onSave(
                initialReminder?.id,
                title,
                notes,
                selectedDate,
                selectedHour,
                selectedMinute,
                selectedCategory,
              )
              onDismiss()
            }
          },
          enabled = title.isNotBlank(),
          modifier = Modifier.weight(1f).testTag("save_reminder_button"),
        ) {
          Text(
            if (initialReminder != null) stringResource(LocR.string.editor_update_btn)
            else stringResource(LocR.string.editor_save_btn)
          )
        }
      }
    }
  }

  if (showDatePicker) {
    val initialUtcMillis = remember(selectedDate) {
      Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
        set(selectedDate.year, selectedDate.month - 1, selectedDate.dayOfMonth, 0, 0, 0)
        set(Calendar.MILLISECOND, 0)
      }.timeInMillis
    }
    val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialUtcMillis)
    DatePickerDialog(
      onDismissRequest = { showDatePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            datePickerState.selectedDateMillis?.let { utcMillis ->
              val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                timeInMillis = utcMillis
              }
              selectedDate =
                GregorianDate(
                  year = cal.get(Calendar.YEAR),
                  month = cal.get(Calendar.MONTH) + 1,
                  dayOfMonth = cal.get(Calendar.DAY_OF_MONTH),
                )
            }
            showDatePicker = false
          }
        ) {
          Text(stringResource(LocR.string.btn_ok))
        }
      },
      dismissButton = {
        TextButton(onClick = { showDatePicker = false }) { Text(stringResource(LocR.string.btn_cancel)) }
      },
    ) {
      DatePicker(state = datePickerState)
    }
  }

  if (showTimePicker) {
    val timeState =
      rememberTimePickerState(
        initialHour = selectedHour,
        initialMinute = selectedMinute,
        is24Hour = false,
      )
    AlertDialog(
      onDismissRequest = { showTimePicker = false },
      confirmButton = {
        TextButton(
          onClick = {
            selectedHour = timeState.hour
            selectedMinute = timeState.minute
            showTimePicker = false
          }
        ) {
          Text(stringResource(LocR.string.btn_ok))
        }
      },
      dismissButton = {
        TextButton(onClick = { showTimePicker = false }) { Text(stringResource(LocR.string.btn_cancel)) }
      },
      text = { TimePicker(state = timeState) },
    )
  }
}
