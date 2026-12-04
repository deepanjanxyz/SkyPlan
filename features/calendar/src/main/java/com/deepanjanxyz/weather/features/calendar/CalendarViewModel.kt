package com.deepanjanxyz.weather.features.calendar

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.deepanjanxyz.weather.core.calendar.BengaliCalendarEngine
import com.deepanjanxyz.weather.core.calendar.BengaliCalendarMode
import com.deepanjanxyz.weather.core.calendar.BengaliDate
import com.deepanjanxyz.weather.core.calendar.CalendarDayDetail
import com.deepanjanxyz.weather.core.calendar.CalendarDisplayFocus
import com.deepanjanxyz.weather.core.calendar.CalendarEventType
import com.deepanjanxyz.weather.core.calendar.CalendarHighlightStyle
import com.deepanjanxyz.weather.core.calendar.CalendarLayoutMode
import com.deepanjanxyz.weather.core.calendar.CalendarMarkerEvent
import com.deepanjanxyz.weather.core.calendar.GregorianDate
import com.deepanjanxyz.weather.core.calendar.SolarTimesCalculator
import com.deepanjanxyz.weather.core.localization.AppLanguage
import com.deepanjanxyz.weather.core.reminders.CustomCalendarEvent
import com.deepanjanxyz.weather.core.reminders.ReminderItem
import com.deepanjanxyz.weather.core.reminders.ReminderRepository
import com.deepanjanxyz.weather.core.weather.AppPreferences
import com.deepanjanxyz.weather.core.weather.AppPreferencesRepository
import com.deepanjanxyz.weather.core.weather.DailyForecastItem
import com.deepanjanxyz.weather.core.weather.RainForecastStatus
import com.deepanjanxyz.weather.core.weather.WeatherRepository
import com.deepanjanxyz.weather.core.weather.WeatherSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class CalendarGridCell(
  val date: GregorianDate,
  val isCurrentMonth: Boolean,
  val isToday: Boolean,
  val isSelected: Boolean,
  val bengaliDate: BengaliDate,
  val reminderCount: Int,
  val hasFestivalOrEvent: Boolean,
  val hasRainRisk: Boolean = false,
)

data class CalendarAgendaDay(
  val date: GregorianDate,
  val bengaliDate: BengaliDate,
  val isToday: Boolean,
  val events: List<CalendarMarkerEvent>,
  val reminders: List<ReminderItem>,
  val rainProbabilityPercent: Int? = null,
)

data class CalendarUiState(
  val displayedMonth: GregorianDate = GregorianDate.today().withDayOfMonth(1),
  val selectedDate: GregorianDate = GregorianDate.today(),
  val layoutMode: CalendarLayoutMode = CalendarLayoutMode.MONTH_GRID,
  val displayFocus: CalendarDisplayFocus = CalendarDisplayFocus.COMBINED,
  val highlightStyle: CalendarHighlightStyle = CalendarHighlightStyle.TERRACOTTA,
  val language: AppLanguage = AppLanguage.DEFAULT,
  val useBengaliNumerals: Boolean = true,
  val calendarMode: BengaliCalendarMode = BengaliCalendarMode.DRIK_PANJIKA,
  val showBengaliDetails: Boolean = true,
  val showGregorianDates: Boolean = true,
  val showPujasAndFestivals: Boolean = true,
  val showUserEventsAndReminders: Boolean = true,
  val showWeatherIndicators: Boolean = true,
  val cells: List<CalendarGridCell> = emptyList(),
  val weekCells: List<CalendarGridCell> = emptyList(),
  val agendaDays: List<CalendarAgendaDay> = emptyList(),
  val firstCellBn: BengaliDate = BengaliCalendarEngine.convert(GregorianDate.today().withDayOfMonth(1)),
  val lastCellBn: BengaliDate = BengaliCalendarEngine.convert(GregorianDate.today()),
  val selectedDayDetail: CalendarDayDetail =
    BengaliCalendarEngine.getDayDetail(GregorianDate.today()),
  val selectedDayDailyForecast: DailyForecastItem? = null,
  val selectedDayReminders: List<ReminderItem> = emptyList(),
  val selectedDayCustomEvents: List<CustomCalendarEvent> = emptyList(),
  val selectedDayRainStatus: RainForecastStatus? = null,
  val weatherSnapshot: WeatherSnapshot? = null,
)

class CalendarViewModel(
  private val reminderRepository: ReminderRepository,
  private val weatherRepository: WeatherRepository,
  private val preferencesRepository: AppPreferencesRepository,
) : ViewModel() {

  private val displayedMonth = MutableStateFlow(GregorianDate.today().withDayOfMonth(1))
  private val selectedDate = MutableStateFlow(GregorianDate.today())

  val uiState: StateFlow<CalendarUiState> =
    combine(
        displayedMonth,
        selectedDate,
        reminderRepository.observeAll(),
        reminderRepository.observeCustomEvents(),
        weatherRepository.observeCachedWeather(),
        preferencesRepository.preferencesFlow,
      ) { args ->
        val monthAnchor = args[0] as GregorianDate
        val selected = args[1] as GregorianDate
        @Suppress("UNCHECKED_CAST")
        val allReminders = args[2] as List<ReminderItem>
        @Suppress("UNCHECKED_CAST")
        val customEvents = args[3] as List<CustomCalendarEvent>
        val weather = args[4] as WeatherSnapshot?
        val prefs = args[5] as AppPreferences

        val today = GregorianDate.today()
        val calMode = prefs.calendarMode

        val activeRemindersByDate =
          allReminders.filter { !it.isCompleted }.groupBy { it.date.toIsoString() }
        val rainDailyByIso = weather?.daily?.associateBy { it.dateIso }.orEmpty()

        fun matchingCustomEvents(d: GregorianDate): List<CustomCalendarEvent> {
          if (!prefs.showUserEventsAndReminders) return emptyList()
          return customEvents.filter { evt ->
            if (evt.repeatAnnually) {
              evt.date.month == d.month && evt.date.dayOfMonth == d.dayOfMonth
            } else {
              evt.date == d
            }
          }
        }

        fun buildCell(date: GregorianDate): CalendarGridCell {
          val detail = BengaliCalendarEngine.getDayDetail(date, calMode)
          val customForDay = matchingCustomEvents(date)
          val hasFestival =
            (prefs.showPujasAndFestivals && detail.events.isNotEmpty()) || customForDay.isNotEmpty()
          val remCount =
            if (prefs.showUserEventsAndReminders) activeRemindersByDate[date.toIsoString()]?.size ?: 0
            else 0
          val daily = rainDailyByIso[date.toIsoString()]
          val hasRain =
            prefs.showWeatherIndicators &&
              daily != null &&
              (daily.precipitationProbabilityMax >= 40 || daily.precipitationSumMm >= 0.5)

          return CalendarGridCell(
            date = date,
            isCurrentMonth = date.month == monthAnchor.month && date.year == monthAnchor.year,
            isToday = date == today,
            isSelected = date == selected,
            bengaliDate = detail.bengali,
            reminderCount = remCount,
            hasFestivalOrEvent = hasFestival,
            hasRainRisk = hasRain,
          )
        }

        // 42-cell (or 35-cell) grid, Sunday first
        val firstOfMonth = monthAnchor.withDayOfMonth(1)
        val leadingDays = firstOfMonth.dayOfWeekSundayZero
        val totalDaysInMonth = monthAnchor.lengthOfMonth()
        val totalCells = if (leadingDays + totalDaysInMonth > 35) 42 else 35
        val gridStart = firstOfMonth.plusDays(-leadingDays)
        val cells = (0 until totalCells).map { offset -> buildCell(gridStart.plusDays(offset)) }

        // 7-day strip around the selected day
        val weekStart = selected.plusDays(-selected.dayOfWeekSundayZero)
        val weekCells = (0 until 7).map { offset -> buildCell(weekStart.plusDays(offset)) }

        // next 60 days
        val agendaBase = if (today.month == monthAnchor.month && today.year == monthAnchor.year) today else firstOfMonth
        val agendaDays =
          (0 until 60).mapNotNull { offset ->
            val date = agendaBase.plusDays(offset)
            val detail = BengaliCalendarEngine.getDayDetail(date, calMode)
            val baseEvents = if (prefs.showPujasAndFestivals) detail.events else emptyList()
            val customForDay =
              matchingCustomEvents(date).map {
                CalendarMarkerEvent(
                  title = it.title,
                  bengaliTitle = it.note.takeIf { n -> n.isNotBlank() },
                  type = CalendarEventType.CUSTOM_EVENT,
                )
              }
            val combined = baseEvents + customForDay
            val dayReminders =
              if (prefs.showUserEventsAndReminders) activeRemindersByDate[date.toIsoString()].orEmpty()
              else emptyList()
            if (combined.isEmpty() && dayReminders.isEmpty() && date != today) {
              null
            } else {
              val rainProb =
                if (prefs.showWeatherIndicators) {
                  rainDailyByIso[date.toIsoString()]?.precipitationProbabilityMax?.takeIf { it >= 30 }
                } else null
              CalendarAgendaDay(
                date = date,
                bengaliDate = detail.bengali,
                isToday = date == today,
                events = combined,
                reminders = dayReminders,
                rainProbabilityPercent = rainProb,
              )
            }
          }

        val firstCellBn = BengaliCalendarEngine.convert(firstOfMonth, calMode)
        val lastCellBn =
          BengaliCalendarEngine.convert(firstOfMonth.withDayOfMonth(totalDaysInMonth), calMode)

        val lat = weather?.latitude ?: prefs.manualLatitude ?: SolarTimesCalculator.KOLKATA_LAT
        val lon = weather?.longitude ?: prefs.manualLongitude ?: SolarTimesCalculator.KOLKATA_LON
        val weatherDailyForSelected = rainDailyByIso[selected.toIsoString()]

        val selectedDetail =
          BengaliCalendarEngine.getDayDetail(
            date = selected,
            mode = calMode,
            latitude = lat,
            longitude = lon,
            overrideSunrise = weatherDailyForSelected?.formattedSunrise(),
            overrideSunset = weatherDailyForSelected?.formattedSunset(),
          )

        val selectedCustom = matchingCustomEvents(selected)
        val baseSelectedEvents = if (prefs.showPujasAndFestivals) selectedDetail.events else emptyList()
        val combinedEvents =
          baseSelectedEvents +
            selectedCustom.map {
              CalendarMarkerEvent(
                title = it.title,
                bengaliTitle = if (it.note.isNotBlank()) it.note else null,
                type = CalendarEventType.CUSTOM_EVENT,
              )
            }

        CalendarUiState(
          displayedMonth = monthAnchor,
          selectedDate = selected,
          layoutMode = prefs.calendarLayoutMode,
          displayFocus = prefs.calendarDisplayFocus,
          highlightStyle = prefs.calendarHighlightStyle,
          language = prefs.language,
          useBengaliNumerals = prefs.useBengaliNumerals,
          calendarMode = calMode,
          showBengaliDetails = prefs.showBengaliCalendarDetails,
          showGregorianDates = prefs.showGregorianDates,
          showPujasAndFestivals = prefs.showPujasAndFestivals,
          showUserEventsAndReminders = prefs.showUserEventsAndReminders,
          showWeatherIndicators = prefs.showWeatherIndicators,
          cells = cells,
          weekCells = weekCells,
          agendaDays = agendaDays,
          firstCellBn = firstCellBn,
          lastCellBn = lastCellBn,
          selectedDayDetail = selectedDetail.copy(events = combinedEvents),
          selectedDayDailyForecast = weatherDailyForSelected,
          selectedDayReminders =
            if (prefs.showUserEventsAndReminders) allReminders.filter { it.date == selected }
            else emptyList(),
          selectedDayCustomEvents = selectedCustom,
          selectedDayRainStatus =
            if (prefs.showWeatherIndicators) weather?.rainForecastFor(selected.toIsoString()) else null,
          weatherSnapshot = weather,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = CalendarUiState(),
      )

  fun previousMonth() {
    displayedMonth.value = displayedMonth.value.plusMonths(-1).withDayOfMonth(1)
  }

  fun nextMonth() {
    displayedMonth.value = displayedMonth.value.plusMonths(1).withDayOfMonth(1)
  }

  fun jumpToToday() {
    val today = GregorianDate.today()
    displayedMonth.value = today.withDayOfMonth(1)
    selectedDate.value = today
  }

  fun selectDate(date: GregorianDate) {
    selectedDate.value = date
    if (date.month != displayedMonth.value.month || date.year != displayedMonth.value.year) {
      displayedMonth.value = date.withDayOfMonth(1)
    }
  }

  fun setLayoutMode(layoutMode: CalendarLayoutMode) {
    viewModelScope.launch { preferencesRepository.setCalendarLayoutMode(layoutMode) }
  }

  fun setDisplayFocus(focus: CalendarDisplayFocus) {
    viewModelScope.launch { preferencesRepository.setCalendarDisplayFocus(focus) }
  }

  fun setHighlightStyle(style: CalendarHighlightStyle) {
    viewModelScope.launch { preferencesRepository.setCalendarHighlightStyle(style) }
  }

  fun setCalendarMode(mode: BengaliCalendarMode) {
    viewModelScope.launch { preferencesRepository.setCalendarMode(mode) }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { preferencesRepository.setLanguage(language) }
  }

  fun setShowBengaliDetails(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowBengaliCalendarDetails(enabled) }
  }

  fun setShowGregorianDates(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowGregorianDates(enabled) }
  }

  fun setShowPujasAndFestivals(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowPujasAndFestivals(enabled) }
  }

  fun setShowUserEventsAndReminders(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowUserEventsAndReminders(enabled) }
  }

  fun setShowWeatherIndicators(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setShowWeatherIndicators(enabled) }
  }

  fun toggleBengaliNumerals() {
    viewModelScope.launch {
      preferencesRepository.setUseBengaliNumerals(!uiState.value.useBengaliNumerals)
    }
  }

  fun toggleReminderComplete(id: Long, completed: Boolean) {
    viewModelScope.launch { reminderRepository.setCompleted(id, completed) }
  }

  fun addCustomEvent(title: String, note: String, repeatAnnually: Boolean) {
    if (title.isBlank()) return
    viewModelScope.launch {
      reminderRepository.addCustomEvent(
        title = title,
        date = selectedDate.value,
        note = note,
        repeatAnnually = repeatAnnually,
      )
    }
  }

  fun deleteCustomEvent(id: Long) {
    viewModelScope.launch { reminderRepository.deleteCustomEvent(id) }
  }

  class Factory(
    private val reminderRepository: ReminderRepository,
    private val weatherRepository: WeatherRepository,
    private val preferencesRepository: AppPreferencesRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return CalendarViewModel(reminderRepository, weatherRepository, preferencesRepository) as T
    }
  }
}
