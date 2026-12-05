package com.deepanjanxyz.skyplan.features.widgets

import android.app.Activity
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.glance.appwidget.GlanceAppWidgetManager
import com.deepanjanxyz.skyplan.core.calendar.CalendarDisplayFocus
import com.deepanjanxyz.skyplan.core.calendar.CalendarHighlightStyle
import com.deepanjanxyz.skyplan.core.calendar.localizedLabel
import com.deepanjanxyz.skyplan.core.localization.R as LocR
import com.deepanjanxyz.skyplan.core.localization.localized
import kotlinx.coroutines.launch

class WidgetConfigureActivity : ComponentActivity() {

  override fun attachBaseContext(newBase: Context) {
    super.attachBaseContext(newBase.localized())
  }

  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()
    setResult(Activity.RESULT_CANCELED)

    val appWidgetId =
      intent?.extras?.getInt(AppWidgetManager.EXTRA_APPWIDGET_ID, AppWidgetManager.INVALID_APPWIDGET_ID)
        ?: AppWidgetManager.INVALID_APPWIDGET_ID

    if (appWidgetId == AppWidgetManager.INVALID_APPWIDGET_ID) {
      finish()
      return
    }

    val providerClass =
      AppWidgetManager.getInstance(this).getAppWidgetInfo(appWidgetId)?.provider?.className.orEmpty()
    val kind =
      when {
        providerClass.contains("WeatherWidgetReceiver") -> WidgetKind.WEATHER
        providerClass.contains("ClockDateWidgetReceiver") -> WidgetKind.CLOCK_DATE
        providerClass.contains("RemindersWidgetReceiver") -> WidgetKind.REMINDERS
        providerClass.contains("CalendarGridWidgetReceiver") -> WidgetKind.CALENDAR_GRID
        providerClass.contains("CalendarAgendaWidgetReceiver") -> WidgetKind.CALENDAR_AGENDA
        else -> WidgetKind.QUICK_SET
      }

    val store = WidgetConfigStore(this)

    setContent {
      val dark = isSystemInDarkTheme()
      val scheme =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          if (dark) dynamicDarkColorScheme(this) else dynamicLightColorScheme(this)
        } else {
          if (dark) darkColorScheme(primary = Color(0xFFFFB4A4))
          else lightColorScheme(primary = Color(0xFFB0381F))
        }

      MaterialTheme(colorScheme = scheme) {
        WidgetConfigureScreen(
          appWidgetId = appWidgetId,
          kind = kind,
          store = store,
          onCancel = { finish() },
          onDone = {
            val resultValue =
              Intent().apply { putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId) }
            setResult(Activity.RESULT_OK, resultValue)
            finish()
          },
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun WidgetConfigureScreen(
  appWidgetId: Int,
  kind: WidgetKind,
  store: WidgetConfigStore,
  onCancel: () -> Unit,
  onDone: () -> Unit,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()

  var weatherConfig by remember { mutableStateOf(store.getWeatherConfig(appWidgetId)) }
  var clockConfig by remember { mutableStateOf(store.getClockDateConfig(appWidgetId)) }
  var remindersConfig by remember { mutableStateOf(store.getRemindersConfig(appWidgetId)) }
  var quickSetConfig by remember { mutableStateOf(store.getQuickSetConfig(appWidgetId)) }
  var calGridConfig by remember { mutableStateOf(store.getCalendarGridConfig(appWidgetId)) }
  var calAgendaConfig by remember { mutableStateOf(store.getCalendarAgendaConfig(appWidgetId)) }

  val selectedTheme =
    when (kind) {
      WidgetKind.WEATHER -> weatherConfig.themeStyle
      WidgetKind.CLOCK_DATE -> clockConfig.themeStyle
      WidgetKind.REMINDERS -> remindersConfig.themeStyle
      WidgetKind.QUICK_SET -> quickSetConfig.themeStyle
      WidgetKind.CALENDAR_GRID -> calGridConfig.themeStyle
      WidgetKind.CALENDAR_AGENDA -> calAgendaConfig.themeStyle
    }

  fun updateTheme(style: WidgetThemeStyle) {
    when (kind) {
      WidgetKind.WEATHER -> weatherConfig = weatherConfig.copy(themeStyle = style)
      WidgetKind.CLOCK_DATE -> clockConfig = clockConfig.copy(themeStyle = style)
      WidgetKind.REMINDERS -> remindersConfig = remindersConfig.copy(themeStyle = style)
      WidgetKind.QUICK_SET -> quickSetConfig = quickSetConfig.copy(themeStyle = style)
      WidgetKind.CALENDAR_GRID -> calGridConfig = calGridConfig.copy(themeStyle = style)
      WidgetKind.CALENDAR_AGENDA -> calAgendaConfig = calAgendaConfig.copy(themeStyle = style)
    }
  }

  Scaffold(
    contentWindowInsets = WindowInsets.safeDrawing,
    topBar = {
      TopAppBar(
        title = {
          Column {
            Text(stringResource(LocR.string.widget_customize_title), fontWeight = FontWeight.Bold)
            Text(
              stringResource(kind.titleRes),
              style = MaterialTheme.typography.labelMedium,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }
      )
    },
  ) { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
      Text(
        stringResource(LocR.string.widget_appearance_title),
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.SemiBold,
      )
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        WidgetThemeStyle.entries.forEach { style ->
          FilterChip(
            selected = selectedTheme == style,
            onClick = { updateTheme(style) },
            label = { Text(stringResource(style.labelRes)) },
          )
        }
      }

      when (kind) {
        WidgetKind.WEATHER -> {
          Text(
            stringResource(LocR.string.widget_temp_unit_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WidgetUnitOverride.entries.forEach { unit ->
              FilterChip(
                selected = weatherConfig.unitOverride == unit,
                onClick = { weatherConfig = weatherConfig.copy(unitOverride = unit) },
                label = { Text(stringResource(unit.labelRes)) },
              )
            }
          }
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_feels_like),
            checked = weatherConfig.showFeelsLike,
            onCheckedChange = { weatherConfig = weatherConfig.copy(showFeelsLike = it) },
          )
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_rain_forecast),
            checked = weatherConfig.showRainForecast,
            onCheckedChange = { weatherConfig = weatherConfig.copy(showRainForecast = it) },
          )
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_wind_sun),
            checked = weatherConfig.showWindAndSun,
            onCheckedChange = { weatherConfig = weatherConfig.copy(showWindAndSun = it) },
          )
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_coords),
            checked = weatherConfig.showCoordinates,
            onCheckedChange = { weatherConfig = weatherConfig.copy(showCoordinates = it) },
          )
        }
        WidgetKind.CLOCK_DATE -> {
          Text(
            stringResource(LocR.string.widget_numerals_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WidgetNumeralOverride.entries.forEach { num ->
              FilterChip(
                selected = clockConfig.numeralOverride == num,
                onClick = { clockConfig = clockConfig.copy(numeralOverride = num) },
                label = { Text(stringResource(num.labelRes)) },
              )
            }
          }
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_live_clock),
            checked = clockConfig.showClock,
            onCheckedChange = { clockConfig = clockConfig.copy(showClock = it) },
          )
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_bengali_date),
            checked = clockConfig.showBengaliDate,
            onCheckedChange = { clockConfig = clockConfig.copy(showBengaliDate = it) },
          )
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_season),
            checked = clockConfig.showSeason,
            onCheckedChange = { clockConfig = clockConfig.copy(showSeason = it) },
          )
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_gregorian_date),
            checked = clockConfig.showGregorianDate,
            onCheckedChange = { clockConfig = clockConfig.copy(showGregorianDate = it) },
          )
        }
        WidgetKind.REMINDERS -> {
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_rain_badge),
            checked = remindersConfig.showRainBadge,
            onCheckedChange = { remindersConfig = remindersConfig.copy(showRainBadge = it) },
          )
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_bengali_header),
            checked = remindersConfig.showBengaliDate,
            onCheckedChange = { remindersConfig = remindersConfig.copy(showBengaliDate = it) },
          )
        }
        WidgetKind.QUICK_SET -> {
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_live_temp),
            checked = quickSetConfig.showWeather,
            onCheckedChange = { quickSetConfig = quickSetConfig.copy(showWeather = it) },
          )
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_season),
            checked = quickSetConfig.showBengaliDate,
            onCheckedChange = { quickSetConfig = quickSetConfig.copy(showBengaliDate = it) },
          )
        }
        WidgetKind.CALENDAR_GRID -> {
          Text(
            stringResource(LocR.string.cal_primary_focus_label),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalendarDisplayFocus.entries.forEach { focus ->
              FilterChip(
                selected = calGridConfig.displayFocus == focus,
                onClick = { calGridConfig = calGridConfig.copy(displayFocus = focus) },
                label = { Text(focus.localizedLabel(context)) },
              )
            }
          }
          Text(
            stringResource(LocR.string.widget_cfg_highlight_style),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalendarHighlightStyle.entries.forEach { style ->
              FilterChip(
                selected = calGridConfig.highlightStyle == style,
                onClick = { calGridConfig = calGridConfig.copy(highlightStyle = style) },
                label = { Text(style.localizedLabel(context)) },
              )
            }
          }
          Text(
            stringResource(LocR.string.widget_numerals_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WidgetNumeralOverride.entries.forEach { num ->
              FilterChip(
                selected = calGridConfig.numeralOverride == num,
                onClick = { calGridConfig = calGridConfig.copy(numeralOverride = num) },
                label = { Text(stringResource(num.labelRes)) },
              )
            }
          }
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_show_tithi),
            checked = calGridConfig.showTithiAndSeason,
            onCheckedChange = { calGridConfig = calGridConfig.copy(showTithiAndSeason = it) },
          )
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_show_festivals),
            checked = calGridConfig.showEventDots,
            onCheckedChange = { calGridConfig = calGridConfig.copy(showEventDots = it) },
          )
        }
        WidgetKind.CALENDAR_AGENDA -> {
          Text(
            stringResource(LocR.string.cal_primary_focus_label),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CalendarDisplayFocus.entries.forEach { focus ->
              FilterChip(
                selected = calAgendaConfig.displayFocus == focus,
                onClick = { calAgendaConfig = calAgendaConfig.copy(displayFocus = focus) },
                label = { Text(focus.localizedLabel(context)) },
              )
            }
          }
          Text(
            stringResource(LocR.string.widget_numerals_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
          )
          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            WidgetNumeralOverride.entries.forEach { num ->
              FilterChip(
                selected = calAgendaConfig.numeralOverride == num,
                onClick = { calAgendaConfig = calAgendaConfig.copy(numeralOverride = num) },
                label = { Text(stringResource(num.labelRes)) },
              )
            }
          }
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_show_festivals),
            checked = calAgendaConfig.showFestivals,
            onCheckedChange = { calAgendaConfig = calAgendaConfig.copy(showFestivals = it) },
          )
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_show_reminders),
            checked = calAgendaConfig.showReminders,
            onCheckedChange = { calAgendaConfig = calAgendaConfig.copy(showReminders = it) },
          )
          ConfigToggleRow(
            title = stringResource(LocR.string.widget_cfg_rain_forecast),
            checked = calAgendaConfig.showRainAlerts,
            onCheckedChange = { calAgendaConfig = calAgendaConfig.copy(showRainAlerts = it) },
          )
        }
      }

      Spacer(Modifier.height(8.dp))

      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        OutlinedButton(
          onClick = onCancel,
          modifier = Modifier.weight(1f),
        ) {
          Text(stringResource(LocR.string.btn_cancel))
        }
        Button(
          onClick = {
            when (kind) {
              WidgetKind.WEATHER -> store.saveWeatherConfig(appWidgetId, weatherConfig)
              WidgetKind.CLOCK_DATE -> store.saveClockDateConfig(appWidgetId, clockConfig)
              WidgetKind.REMINDERS -> store.saveRemindersConfig(appWidgetId, remindersConfig)
              WidgetKind.QUICK_SET -> store.saveQuickSetConfig(appWidgetId, quickSetConfig)
              WidgetKind.CALENDAR_GRID -> store.saveCalendarGridConfig(appWidgetId, calGridConfig)
              WidgetKind.CALENDAR_AGENDA -> store.saveCalendarAgendaConfig(appWidgetId, calAgendaConfig)
            }
            scope.launch {
              val manager = GlanceAppWidgetManager(context)
              runCatching {
                val glanceId = manager.getGlanceIdBy(appWidgetId)
                when (kind) {
                  WidgetKind.WEATHER -> WeatherGlanceWidget().update(context, glanceId)
                  WidgetKind.CLOCK_DATE -> ClockDateGlanceWidget().update(context, glanceId)
                  WidgetKind.REMINDERS -> RemindersGlanceWidget().update(context, glanceId)
                  WidgetKind.QUICK_SET -> QuickSetGlanceWidget().update(context, glanceId)
                  WidgetKind.CALENDAR_GRID -> CalendarGridGlanceWidget().update(context, glanceId)
                  WidgetKind.CALENDAR_AGENDA -> CalendarAgendaGlanceWidget().update(context, glanceId)
                }
              }
              WidgetUpdateCoordinator.updateAllWidgets(context)
              onDone()
            }
          },
          modifier = Modifier.weight(1f),
        ) {
          Text(stringResource(LocR.string.widget_apply_btn))
        }
      }
    }
  }
}

@Composable
private fun ConfigToggleRow(
  title: String,
  checked: Boolean,
  onCheckedChange: (Boolean) -> Unit,
) {
  Row(
    modifier = Modifier.fillMaxWidth(),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.SpaceBetween,
  ) {
    Text(text = title, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
    Switch(checked = checked, onCheckedChange = onCheckedChange)
  }
}
