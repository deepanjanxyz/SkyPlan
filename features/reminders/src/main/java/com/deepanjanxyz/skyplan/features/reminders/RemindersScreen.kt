package com.deepanjanxyz.skyplan.features.reminders

import android.Manifest
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Snooze
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deepanjanxyz.skyplan.core.calendar.BengaliCalendarEngine
import com.deepanjanxyz.skyplan.core.calendar.BengaliCalendarMode
import com.deepanjanxyz.skyplan.core.calendar.GregorianDate
import com.deepanjanxyz.skyplan.core.calendar.localizedDayMonth
import com.deepanjanxyz.skyplan.core.calendar.localizedShort
import com.deepanjanxyz.skyplan.core.localization.R as LocR
import com.deepanjanxyz.skyplan.core.reminders.ReminderItem
import com.deepanjanxyz.skyplan.core.reminders.ReminderNotificationHelper
import com.deepanjanxyz.skyplan.core.reminders.SnoozeOption
import com.deepanjanxyz.skyplan.core.weather.RainForecastStatus
import com.deepanjanxyz.skyplan.core.weather.localizedSummaryText

@Composable
fun RemindersScreen(
  viewModel: RemindersViewModel,
  openEditorNonce: Int = 0,
  prefillDate: GregorianDate? = null,
  prefillHour: Int? = null,
  prefillMinute: Int? = null,
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val lifecycleOwner = LocalLifecycleOwner.current

  var hasNotificationPermission by remember {
    mutableStateOf(ReminderNotificationHelper.hasNotificationPermission(context))
  }

  val notifLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      hasNotificationPermission = granted || ReminderNotificationHelper.hasNotificationPermission(context)
    }

  DisposableEffect(lifecycleOwner) {
    val observer = LifecycleEventObserver { _, event ->
      if (event == Lifecycle.Event.ON_RESUME) {
        hasNotificationPermission = ReminderNotificationHelper.hasNotificationPermission(context)
        viewModel.refreshExactAlarmStatus()
      }
    }
    lifecycleOwner.lifecycle.addObserver(observer)
    onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
  }

  var showEditor by remember { mutableStateOf(false) }
  var editingReminder by remember { mutableStateOf<ReminderItem?>(null) }
  var lastHandledNonce by remember { mutableStateOf(0) }

  if (openEditorNonce > lastHandledNonce) {
    lastHandledNonce = openEditorNonce
    editingReminder = null
    showEditor = true
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    floatingActionButton = {
      FloatingActionButton(
        onClick = {
          editingReminder = null
          showEditor = true
        },
        modifier = Modifier.testTag("add_reminder_fab"),
      ) {
        Icon(Icons.Rounded.Add, contentDescription = stringResource(LocR.string.reminders_add_cd))
      }
    },
  ) { innerPadding ->
    LazyColumn(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
      verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      item {
        Text(
          text = stringResource(LocR.string.reminders_title),
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = stringResource(LocR.string.reminders_subtitle),
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }

      if (!hasNotificationPermission && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        item {
          PermissionBannerCard(
            title = stringResource(LocR.string.reminders_notif_perm_title),
            body = stringResource(LocR.string.reminders_notif_perm_body),
            buttonLabel = stringResource(LocR.string.reminders_enable_notif_btn),
            onClick = { notifLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
          )
        }
      }

      if (!state.canScheduleExactAlarms && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        item {
          PermissionBannerCard(
            title = stringResource(LocR.string.reminders_exact_perm_title),
            body = stringResource(LocR.string.reminders_exact_perm_body),
            buttonLabel = stringResource(LocR.string.reminders_allow_exact_btn),
            onClick = {
              val intent = Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM)
              context.startActivity(intent)
            },
          )
        }
      }

      item {
        LazyRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          items(ReminderFilter.entries) { filter ->
            val count =
              when (filter) {
                ReminderFilter.UPCOMING -> state.upcomingCount
                ReminderFilter.TODAY -> state.todayCount
                ReminderFilter.COMPLETED -> state.completedCount
                ReminderFilter.ALL -> state.allCount
              }
            FilterChip(
              selected = state.filter == filter,
              onClick = { viewModel.setFilter(filter) },
              label = { Text("${stringResource(filter.labelRes)} ($count)") },
              modifier = Modifier.testTag("filter_${filter.name.lowercase()}"),
            )
          }
        }
      }

      if (state.reminders.isEmpty()) {
        item {
          EmptyRemindersCard(
            filter = state.filter,
            onCreateClick = {
              editingReminder = null
              showEditor = true
            },
          )
        }
      } else {
        items(state.reminders, key = { it.id }) { reminder ->
          val rainStatus = state.rainStatusByReminderId[reminder.id]
          ReminderCard(
            reminder = reminder,
            rainStatus = rainStatus,
            calendarMode = state.calendarMode,
            useBengaliNumerals = state.useBengaliNumerals,
            onToggleComplete = { checked -> viewModel.toggleComplete(reminder.id, checked) },
            onEdit = {
              editingReminder = reminder
              showEditor = true
            },
            onSnooze = { option -> viewModel.snooze(reminder.id, option) },
            onDelete = { viewModel.delete(reminder.id) },
          )
        }
      }
    }
  }

  if (showEditor) {
    ReminderEditorSheet(
      initialReminder = editingReminder,
      initialDate = editingReminder?.date ?: prefillDate ?: GregorianDate.today(),
      initialHour = editingReminder?.hour ?: prefillHour ?: 9,
      initialMinute = editingReminder?.minute ?: prefillMinute ?: 0,
      weatherSnapshot = state.weatherSnapshot,
      calendarMode = state.calendarMode,
      useBengaliNumerals = state.useBengaliNumerals,
      onDismiss = { showEditor = false },
      onSave = viewModel::saveReminder,
    )
  }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReminderCard(
  reminder: ReminderItem,
  rainStatus: RainForecastStatus?,
  calendarMode: BengaliCalendarMode,
  useBengaliNumerals: Boolean,
  onToggleComplete: (Boolean) -> Unit,
  onEdit: () -> Unit,
  onSnooze: (SnoozeOption) -> Unit,
  onDelete: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val bengali = remember(reminder.date, calendarMode) {
    BengaliCalendarEngine.convert(reminder.date, calendarMode)
  }

  Card(
    modifier = modifier.fillMaxWidth().clickable(onClick = onEdit),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (reminder.isCompleted) MaterialTheme.colorScheme.surfaceContainerLow
          else MaterialTheme.colorScheme.surfaceContainer,
      ),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Checkbox(
          checked = reminder.isCompleted,
          onCheckedChange = onToggleComplete,
        )
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = reminder.title,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            textDecoration = if (reminder.isCompleted) TextDecoration.LineThrough else null,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
          )
          Text(
            text =
              "${reminder.formattedTime(context, useBengaliNumerals)} · ${reminder.date.localizedShort(context)} · ${bengali.localizedDayMonth(context, useBengaliNumerals)}",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Surface(
          color = MaterialTheme.colorScheme.secondaryContainer,
          shape = MaterialTheme.shapes.small,
        ) {
          Text(
            text = stringResource(reminder.category.labelRes),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
          )
        }
        IconButton(onClick = onDelete) {
          Icon(
            Icons.Rounded.DeleteOutline,
            contentDescription = stringResource(LocR.string.reminders_delete_cd),
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      if (reminder.notes.isNotBlank()) {
        Text(
          text = reminder.notes,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          modifier = Modifier.padding(start = 48.dp),
        )
      }

      if (rainStatus != null && !reminder.isCompleted) {
        when (rainStatus) {
          is RainForecastStatus.Available -> {
            val summary = rainStatus.summary
            val isConflict = summary.willRain && reminder.isOutdoorOrTravelHint()
            val summaryText = summary.localizedSummaryText(context)
            Surface(
              color =
                when {
                  isConflict -> MaterialTheme.colorScheme.errorContainer
                  summary.willRain -> MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.7f)
                  else -> MaterialTheme.colorScheme.surfaceContainerHigh
                },
              shape = MaterialTheme.shapes.small,
              modifier = Modifier.fillMaxWidth().padding(start = 48.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector =
                    when {
                      isConflict -> Icons.Rounded.WarningAmber
                      summary.willRain -> Icons.Rounded.Umbrella
                      else -> Icons.Rounded.WbSunny
                    },
                  contentDescription = stringResource(LocR.string.reminders_weather_forecast_cd),
                  modifier = Modifier.size(16.dp),
                  tint =
                    if (isConflict) MaterialTheme.colorScheme.onErrorContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                  text =
                    if (isConflict) stringResource(LocR.string.reminders_rain_conflict_fmt, summaryText)
                    else summaryText,
                  style = MaterialTheme.typography.labelMedium,
                  color =
                    if (isConflict) MaterialTheme.colorScheme.onErrorContainer
                    else MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
          }
          is RainForecastStatus.Unavailable -> Unit
        }
      }

      if (!reminder.isCompleted) {
        FlowRow(
          modifier = Modifier.padding(start = 48.dp),
          horizontalArrangement = Arrangement.spacedBy(6.dp),
          verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
          listOf(
            SnoozeOption.FIFTEEN_MINUTES,
            SnoozeOption.ONE_HOUR,
            SnoozeOption.TOMORROW_MORNING,
          ).forEach { option ->
            AssistChip(
              onClick = { onSnooze(option) },
              leadingIcon = {
                Icon(
                  Icons.Rounded.Snooze,
                  contentDescription = null,
                  modifier = Modifier.size(15.dp),
                )
              },
              label = { Text(stringResource(option.labelRes)) },
            )
          }
        }
      }
    }
  }
}

@Composable
private fun PermissionBannerCard(
  title: String,
  body: String,
  buttonLabel: String,
  onClick: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Column(
      modifier = Modifier.padding(14.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          Icons.Rounded.NotificationsOff,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.onTertiaryContainer,
        )
        Text(
          text = title,
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
          color = MaterialTheme.colorScheme.onTertiaryContainer,
        )
      }
      Text(
        text = body,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onTertiaryContainer,
      )
      FilledTonalButton(onClick = onClick) {
        Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(6.dp))
        Text(buttonLabel)
      }
    }
  }
}

@Composable
private fun EmptyRemindersCard(filter: ReminderFilter, onCreateClick: () -> Unit) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    modifier = Modifier.fillMaxWidth(),
  ) {
    Box(
      modifier = Modifier.fillMaxWidth().padding(28.dp),
      contentAlignment = Alignment.Center,
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Icon(
          Icons.Rounded.Alarm,
          contentDescription = null,
          modifier = Modifier.size(40.dp),
          tint = MaterialTheme.colorScheme.primary,
        )
        Text(
          text =
            when (filter) {
              ReminderFilter.TODAY -> stringResource(LocR.string.reminders_empty_today)
              ReminderFilter.COMPLETED -> stringResource(LocR.string.reminders_empty_completed)
              else -> stringResource(LocR.string.reminders_empty_upcoming)
            },
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Medium,
        )
        Text(
          text = stringResource(LocR.string.reminders_empty_sub),
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        FilledTonalButton(onClick = onCreateClick) {
          Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(LocR.string.reminders_create_btn))
        }
      }
    }
  }
}
