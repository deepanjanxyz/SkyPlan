package com.deepanjanxyz.skyplan.features.today

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.deepanjanxyz.skyplan.core.calendar.BengaliCalendarEngine
import com.deepanjanxyz.skyplan.core.calendar.CalendarDayDetail
import com.deepanjanxyz.skyplan.core.calendar.GregorianDate
import com.deepanjanxyz.skyplan.core.calendar.SolarTimesCalculator
import com.deepanjanxyz.skyplan.core.reminders.ReminderItem
import com.deepanjanxyz.skyplan.core.reminders.ReminderRepository
import com.deepanjanxyz.skyplan.core.reminders.SnoozeOption
import com.deepanjanxyz.skyplan.core.weather.AppPreferences
import com.deepanjanxyz.skyplan.core.weather.AppPreferencesRepository
import com.deepanjanxyz.skyplan.core.weather.DailyForecastItem
import com.deepanjanxyz.skyplan.core.weather.RainForecastStatus
import com.deepanjanxyz.skyplan.core.weather.RainUnavailableReason
import com.deepanjanxyz.skyplan.core.weather.WeatherRepository
import com.deepanjanxyz.skyplan.core.weather.WeatherSnapshot
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class TodayUiState(
  val todayDetail: CalendarDayDetail = BengaliCalendarEngine.getDayDetail(GregorianDate.today()),
  val todayDailyForecast: DailyForecastItem? = null,
  val weather: WeatherSnapshot? = null,
  val upcomingReminders: List<ReminderItem> = emptyList(),
  val rainStatusByReminderId: Map<Long, RainForecastStatus> = emptyMap(),
  val preferences: AppPreferences = AppPreferences(),
)

class TodayViewModel(
  private val reminderRepository: ReminderRepository,
  weatherRepository: WeatherRepository,
  preferencesRepository: AppPreferencesRepository,
) : ViewModel() {

  val uiState: StateFlow<TodayUiState> =
    combine(
        reminderRepository.observeAll(),
        weatherRepository.observeCachedWeather(),
        preferencesRepository.preferencesFlow,
      ) { reminders, weather, prefs ->
        val today = GregorianDate.today()
        val lat = weather?.latitude ?: prefs.manualLatitude ?: SolarTimesCalculator.KOLKATA_LAT
        val lon = weather?.longitude ?: prefs.manualLongitude ?: SolarTimesCalculator.KOLKATA_LON
        val todayDaily = weather?.daily?.firstOrNull { it.dateIso == today.toIsoString() }

        val detail =
          BengaliCalendarEngine.getDayDetail(
            date = today,
            mode = prefs.calendarMode,
            latitude = lat,
            longitude = lon,
            overrideSunrise = todayDaily?.formattedSunrise(),
            overrideSunset = todayDaily?.formattedSunset(),
          )

        val active = reminders.filter { !it.isCompleted }.take(5)
        val rainMap =
          active.associate { item ->
            val status =
              weather?.rainForecastFor(item.date.toIsoString(), item.hour)
                ?: RainForecastStatus.Unavailable("", RainUnavailableReason.NO_WEATHER_LOADED)
            item.id to status
          }

        TodayUiState(
          todayDetail = detail,
          todayDailyForecast = todayDaily,
          weather = weather,
          upcomingReminders = active,
          rainStatusByReminderId = rainMap,
          preferences = prefs,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = TodayUiState(),
      )

  fun toggleReminderComplete(id: Long, completed: Boolean) {
    viewModelScope.launch { reminderRepository.setCompleted(id, completed) }
  }

  fun snoozeReminder(id: Long, option: SnoozeOption) {
    viewModelScope.launch { reminderRepository.snoozeReminder(id, option) }
  }

  class Factory(
    private val reminderRepository: ReminderRepository,
    private val weatherRepository: WeatherRepository,
    private val preferencesRepository: AppPreferencesRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return TodayViewModel(reminderRepository, weatherRepository, preferencesRepository) as T
    }
  }
}
