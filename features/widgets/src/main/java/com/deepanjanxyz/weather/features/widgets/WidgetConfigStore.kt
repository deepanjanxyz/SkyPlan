package com.deepanjanxyz.weather.features.widgets

import android.content.Context
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class WidgetConfigStore(context: Context) {
  private val prefs =
    context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
  private val json = Json { ignoreUnknownKeys = true }

  fun getWeatherConfig(appWidgetId: Int): WeatherWidgetConfig {
    val raw = prefs.getString("weather_$appWidgetId", null) ?: return WeatherWidgetConfig()
    return runCatching { json.decodeFromString<WeatherWidgetConfig>(raw) }
      .getOrDefault(WeatherWidgetConfig())
  }

  fun saveWeatherConfig(appWidgetId: Int, config: WeatherWidgetConfig) {
    prefs.edit().putString("weather_$appWidgetId", json.encodeToString(config)).apply()
  }

  fun getClockDateConfig(appWidgetId: Int): ClockDateWidgetConfig {
    val raw = prefs.getString("clock_$appWidgetId", null) ?: return ClockDateWidgetConfig()
    return runCatching { json.decodeFromString<ClockDateWidgetConfig>(raw) }
      .getOrDefault(ClockDateWidgetConfig())
  }

  fun saveClockDateConfig(appWidgetId: Int, config: ClockDateWidgetConfig) {
    prefs.edit().putString("clock_$appWidgetId", json.encodeToString(config)).apply()
  }

  fun getRemindersConfig(appWidgetId: Int): RemindersWidgetConfig {
    val raw = prefs.getString("reminders_$appWidgetId", null) ?: return RemindersWidgetConfig()
    return runCatching { json.decodeFromString<RemindersWidgetConfig>(raw) }
      .getOrDefault(RemindersWidgetConfig())
  }

  fun saveRemindersConfig(appWidgetId: Int, config: RemindersWidgetConfig) {
    prefs.edit().putString("reminders_$appWidgetId", json.encodeToString(config)).apply()
  }

  fun getQuickSetConfig(appWidgetId: Int): QuickSetWidgetConfig {
    val raw = prefs.getString("quickset_$appWidgetId", null) ?: return QuickSetWidgetConfig()
    return runCatching { json.decodeFromString<QuickSetWidgetConfig>(raw) }
      .getOrDefault(QuickSetWidgetConfig())
  }

  fun saveQuickSetConfig(appWidgetId: Int, config: QuickSetWidgetConfig) {
    prefs.edit().putString("quickset_$appWidgetId", json.encodeToString(config)).apply()
  }

  fun getCalendarGridConfig(appWidgetId: Int): CalendarGridWidgetConfig {
    val raw = prefs.getString("calgrid_$appWidgetId", null) ?: return CalendarGridWidgetConfig()
    return runCatching { json.decodeFromString<CalendarGridWidgetConfig>(raw) }
      .getOrDefault(CalendarGridWidgetConfig())
  }

  fun saveCalendarGridConfig(appWidgetId: Int, config: CalendarGridWidgetConfig) {
    prefs.edit().putString("calgrid_$appWidgetId", json.encodeToString(config)).apply()
  }

  fun getCalendarAgendaConfig(appWidgetId: Int): CalendarAgendaWidgetConfig {
    val raw = prefs.getString("calagenda_$appWidgetId", null) ?: return CalendarAgendaWidgetConfig()
    return runCatching { json.decodeFromString<CalendarAgendaWidgetConfig>(raw) }
      .getOrDefault(CalendarAgendaWidgetConfig())
  }

  fun saveCalendarAgendaConfig(appWidgetId: Int, config: CalendarAgendaWidgetConfig) {
    prefs.edit().putString("calagenda_$appWidgetId", json.encodeToString(config)).apply()
  }

  fun clearWidgetConfig(appWidgetId: Int) {
    prefs
      .edit()
      .remove("weather_$appWidgetId")
      .remove("clock_$appWidgetId")
      .remove("reminders_$appWidgetId")
      .remove("quickset_$appWidgetId")
      .remove("calgrid_$appWidgetId")
      .remove("calagenda_$appWidgetId")
      .apply()
  }

  private companion object {
    const val PREFS_NAME = "bangadin_widget_configs"
  }
}
