package com.deepanjanxyz.skyplan.features.reminders

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.deepanjanxyz.skyplan.core.calendar.BengaliCalendarMode
import com.deepanjanxyz.skyplan.core.calendar.GregorianDate
import com.deepanjanxyz.skyplan.core.localization.R as LocR
import com.deepanjanxyz.skyplan.core.reminders.ReminderCategory
import com.deepanjanxyz.skyplan.core.reminders.ReminderItem
import com.deepanjanxyz.skyplan.core.reminders.ReminderRepository
import com.deepanjanxyz.skyplan.core.reminders.SnoozeOption
import com.deepanjanxyz.skyplan.core.weather.AppPreferencesRepository
import com.deepanjanxyz.skyplan.core.weather.RainForecastStatus
import com.deepanjanxyz.skyplan.core.weather.RainUnavailableReason
import com.deepanjanxyz.skyplan.core.weather.WeatherRepository
import com.deepanjanxyz.skyplan.core.weather.WeatherSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class ReminderFilter(@StringRes val labelRes: Int) {
  UPCOMING(LocR.string.filter_upcoming),
  TODAY(LocR.string.filter_today),
  COMPLETED(LocR.string.filter_completed),
  ALL(LocR.string.filter_all),
}

data class RemindersUiState(
  val filter: ReminderFilter = ReminderFilter.UPCOMING,
  val reminders: List<ReminderItem> = emptyList(),
  val allCount: Int = 0,
  val upcomingCount: Int = 0,
  val todayCount: Int = 0,
  val completedCount: Int = 0,
  val weatherSnapshot: WeatherSnapshot? = null,
  val rainStatusByReminderId: Map<Long, RainForecastStatus> = emptyMap(),
  val useBengaliNumerals: Boolean = true,
  val calendarMode: BengaliCalendarMode = BengaliCalendarMode.DRIK_PANJIKA,
  val canScheduleExactAlarms: Boolean = true,
)

class RemindersViewModel(
  private val reminderRepository: ReminderRepository,
  private val weatherRepository: WeatherRepository,
  preferencesRepository: AppPreferencesRepository,
) : ViewModel() {

  private val selectedFilter = MutableStateFlow(ReminderFilter.UPCOMING)
  private val exactAlarmRefreshTick = MutableStateFlow(0)

  val uiState: StateFlow<RemindersUiState> =
    combine(
        reminderRepository.observeAll(),
        weatherRepository.observeCachedWeather(),
        preferencesRepository.preferencesFlow,
        selectedFilter,
        exactAlarmRefreshTick,
      ) { allReminders, weather, prefs, filter, _ ->
        val today = GregorianDate.today()
        val upcoming = allReminders.filter { !it.isCompleted }
        val todayList = allReminders.filter { !it.isCompleted && it.date == today }
        val completed = allReminders.filter { it.isCompleted }

        val filtered =
          when (filter) {
            ReminderFilter.UPCOMING -> upcoming
            ReminderFilter.TODAY -> todayList
            ReminderFilter.COMPLETED -> completed
            ReminderFilter.ALL -> allReminders
          }

        val rainMap =
          filtered.associate { item ->
            val status =
              weather?.rainForecastFor(item.date.toIsoString(), item.hour)
                ?: RainForecastStatus.Unavailable(
                  reason = "",
                  reasonType = RainUnavailableReason.NO_WEATHER_LOADED,
                )
            item.id to status
          }

        RemindersUiState(
          filter = filter,
          reminders = filtered,
          allCount = allReminders.size,
          upcomingCount = upcoming.size,
          todayCount = todayList.size,
          completedCount = completed.size,
          weatherSnapshot = weather,
          rainStatusByReminderId = rainMap,
          useBengaliNumerals = prefs.useBengaliNumerals,
          calendarMode = prefs.calendarMode,
          canScheduleExactAlarms = reminderRepository.canScheduleExactAlarms(),
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = RemindersUiState(),
      )

  fun setFilter(filter: ReminderFilter) {
    selectedFilter.value = filter
  }

  fun refreshExactAlarmStatus() {
    exactAlarmRefreshTick.value++
  }

  fun saveReminder(
    existingId: Long?,
    title: String,
    notes: String,
    date: GregorianDate,
    hour: Int,
    minute: Int,
    category: ReminderCategory,
  ) {
    if (title.isBlank()) return
    viewModelScope.launch {
      reminderRepository.saveReminder(
        existingId = existingId,
        title = title,
        notes = notes,
        date = date,
        hour = hour,
        minute = minute,
        category = category,
      )
    }
  }

  fun toggleComplete(id: Long, completed: Boolean) {
    viewModelScope.launch { reminderRepository.setCompleted(id, completed) }
  }

  fun snooze(id: Long, option: SnoozeOption) {
    viewModelScope.launch { reminderRepository.snoozeReminder(id, option) }
  }

  fun delete(id: Long) {
    viewModelScope.launch { reminderRepository.deleteReminder(id) }
  }

  class Factory(
    private val reminderRepository: ReminderRepository,
    private val weatherRepository: WeatherRepository,
    private val preferencesRepository: AppPreferencesRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return RemindersViewModel(reminderRepository, weatherRepository, preferencesRepository) as T
    }
  }
}
