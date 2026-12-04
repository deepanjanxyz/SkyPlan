package com.deepanjanxyz.weather.core.weather

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.deepanjanxyz.weather.core.calendar.BengaliCalendarMode
import com.deepanjanxyz.weather.core.calendar.CalendarDisplayFocus
import com.deepanjanxyz.weather.core.calendar.CalendarHighlightStyle
import com.deepanjanxyz.weather.core.calendar.CalendarLayoutMode
import com.deepanjanxyz.weather.core.calendar.WidgetRefreshSignals
import com.deepanjanxyz.weather.core.localization.AppLanguage
import com.deepanjanxyz.weather.core.localization.LanguageStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "bangadin_settings")

enum class LocationMode {
  LIVE_GPS,
  MANUAL_CITY,
}

data class AppPreferences(
  val language: AppLanguage = AppLanguage.DEFAULT,
  val useFahrenheit: Boolean = false,
  val distanceThresholdKm: Float = 2.0f,
  val refreshIntervalMinutes: Int = 15,
  val locationMode: LocationMode = LocationMode.LIVE_GPS,
  val manualCityName: String? = null,
  val manualLatitude: Double? = null,
  val manualLongitude: Double? = null,
  val useBengaliNumerals: Boolean = true,
  val calendarMode: BengaliCalendarMode = BengaliCalendarMode.DRIK_PANJIKA,
  val calendarDisplayFocus: CalendarDisplayFocus = CalendarDisplayFocus.COMBINED,
  val calendarLayoutMode: CalendarLayoutMode = CalendarLayoutMode.MONTH_GRID,
  val calendarHighlightStyle: CalendarHighlightStyle = CalendarHighlightStyle.TERRACOTTA,
  val showBengaliCalendarDetails: Boolean = true,
  val showGregorianDates: Boolean = true,
  val showPujasAndFestivals: Boolean = true,
  val showUserEventsAndReminders: Boolean = true,
  val showWeatherIndicators: Boolean = true,
  val useDynamicColor: Boolean = false,
)

class AppPreferencesRepository(private val context: Context) {

  private object Keys {
    val LANGUAGE_TAG = stringPreferencesKey("language_tag")
    val USE_FAHRENHEIT = booleanPreferencesKey("use_fahrenheit")
    val DISTANCE_THRESHOLD_KM = floatPreferencesKey("distance_threshold_km")
    val REFRESH_INTERVAL_MINUTES = intPreferencesKey("refresh_interval_minutes")
    val LOCATION_MODE = stringPreferencesKey("location_mode")
    val MANUAL_CITY_NAME = stringPreferencesKey("manual_city_name")
    val MANUAL_LAT = doublePreferencesKey("manual_lat")
    val MANUAL_LON = doublePreferencesKey("manual_lon")
    val USE_BENGALI_NUMERALS = booleanPreferencesKey("use_bengali_numerals")
    val CALENDAR_MODE = stringPreferencesKey("calendar_mode")
    val CALENDAR_DISPLAY_FOCUS = stringPreferencesKey("calendar_display_focus")
    val CALENDAR_LAYOUT_MODE = stringPreferencesKey("calendar_layout_mode")
    val CALENDAR_HIGHLIGHT_STYLE = stringPreferencesKey("calendar_highlight_style")
    val SHOW_BENGALI_DETAILS = booleanPreferencesKey("show_bengali_details")
    val SHOW_GREGORIAN_DATES = booleanPreferencesKey("show_gregorian_dates")
    val SHOW_PUJAS_FESTIVALS = booleanPreferencesKey("show_pujas_festivals")
    val SHOW_USER_EVENTS = booleanPreferencesKey("show_user_events")
    val SHOW_WEATHER_INDICATORS = booleanPreferencesKey("show_weather_indicators")
    val USE_DYNAMIC_COLOR = booleanPreferencesKey("use_dynamic_color")
  }

  val preferencesFlow: Flow<AppPreferences> =
    context.settingsDataStore.data.map { prefs ->
      val storedTag = prefs[Keys.LANGUAGE_TAG]
      val lang =
        if (storedTag != null) AppLanguage.fromTag(storedTag)
        else LanguageStore.getLanguage(context)

      AppPreferences(
        language = lang,
        useFahrenheit = prefs[Keys.USE_FAHRENHEIT] ?: false,
        distanceThresholdKm = prefs[Keys.DISTANCE_THRESHOLD_KM] ?: 2.0f,
        refreshIntervalMinutes = prefs[Keys.REFRESH_INTERVAL_MINUTES] ?: 15,
        locationMode =
          runCatching {
            LocationMode.valueOf(prefs[Keys.LOCATION_MODE] ?: LocationMode.LIVE_GPS.name)
          }.getOrDefault(LocationMode.LIVE_GPS),
        manualCityName = prefs[Keys.MANUAL_CITY_NAME],
        manualLatitude = prefs[Keys.MANUAL_LAT],
        manualLongitude = prefs[Keys.MANUAL_LON],
        useBengaliNumerals = prefs[Keys.USE_BENGALI_NUMERALS] ?: true,
        calendarMode =
          runCatching {
            BengaliCalendarMode.valueOf(
              prefs[Keys.CALENDAR_MODE] ?: BengaliCalendarMode.DRIK_PANJIKA.name
            )
          }.getOrDefault(BengaliCalendarMode.DRIK_PANJIKA),
        calendarDisplayFocus =
          runCatching {
            CalendarDisplayFocus.valueOf(
              prefs[Keys.CALENDAR_DISPLAY_FOCUS] ?: CalendarDisplayFocus.COMBINED.name
            )
          }.getOrDefault(CalendarDisplayFocus.COMBINED),
        calendarLayoutMode =
          runCatching {
            CalendarLayoutMode.valueOf(
              prefs[Keys.CALENDAR_LAYOUT_MODE] ?: CalendarLayoutMode.MONTH_GRID.name
            )
          }.getOrDefault(CalendarLayoutMode.MONTH_GRID),
        calendarHighlightStyle =
          runCatching {
            CalendarHighlightStyle.valueOf(
              prefs[Keys.CALENDAR_HIGHLIGHT_STYLE] ?: CalendarHighlightStyle.TERRACOTTA.name
            )
          }.getOrDefault(CalendarHighlightStyle.TERRACOTTA),
        showBengaliCalendarDetails = prefs[Keys.SHOW_BENGALI_DETAILS] ?: true,
        showGregorianDates = prefs[Keys.SHOW_GREGORIAN_DATES] ?: true,
        showPujasAndFestivals = prefs[Keys.SHOW_PUJAS_FESTIVALS] ?: true,
        showUserEventsAndReminders = prefs[Keys.SHOW_USER_EVENTS] ?: true,
        showWeatherIndicators = prefs[Keys.SHOW_WEATHER_INDICATORS] ?: true,
        useDynamicColor = prefs[Keys.USE_DYNAMIC_COLOR] ?: false,
      )
    }

  suspend fun setLanguage(language: AppLanguage) {
    LanguageStore.setLanguage(context, language)
    context.settingsDataStore.edit { it[Keys.LANGUAGE_TAG] = language.tag }
    WidgetRefreshSignals.notify(context)
  }

  suspend fun setUseFahrenheit(useFahrenheit: Boolean) {
    context.settingsDataStore.edit { it[Keys.USE_FAHRENHEIT] = useFahrenheit }
    WidgetRefreshSignals.notify(context)
  }

  suspend fun setDistanceThresholdKm(km: Float) {
    context.settingsDataStore.edit { it[Keys.DISTANCE_THRESHOLD_KM] = km }
  }

  suspend fun setRefreshIntervalMinutes(minutes: Int) {
    context.settingsDataStore.edit { it[Keys.REFRESH_INTERVAL_MINUTES] = minutes }
  }

  suspend fun setManualCity(cityName: String, latitude: Double, longitude: Double) {
    context.settingsDataStore.edit {
      it[Keys.LOCATION_MODE] = LocationMode.MANUAL_CITY.name
      it[Keys.MANUAL_CITY_NAME] = cityName
      it[Keys.MANUAL_LAT] = latitude
      it[Keys.MANUAL_LON] = longitude
    }
  }

  suspend fun enableLiveGps() {
    context.settingsDataStore.edit { it[Keys.LOCATION_MODE] = LocationMode.LIVE_GPS.name }
  }

  suspend fun setUseBengaliNumerals(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.USE_BENGALI_NUMERALS] = enabled }
    WidgetRefreshSignals.notify(context)
  }

  suspend fun setCalendarMode(mode: BengaliCalendarMode) {
    context.settingsDataStore.edit { it[Keys.CALENDAR_MODE] = mode.name }
    WidgetRefreshSignals.notify(context)
  }

  suspend fun setCalendarDisplayFocus(focus: CalendarDisplayFocus) {
    context.settingsDataStore.edit { it[Keys.CALENDAR_DISPLAY_FOCUS] = focus.name }
    WidgetRefreshSignals.notify(context)
  }

  suspend fun setCalendarLayoutMode(layoutMode: CalendarLayoutMode) {
    context.settingsDataStore.edit { it[Keys.CALENDAR_LAYOUT_MODE] = layoutMode.name }
  }

  suspend fun setCalendarHighlightStyle(style: CalendarHighlightStyle) {
    context.settingsDataStore.edit { it[Keys.CALENDAR_HIGHLIGHT_STYLE] = style.name }
    WidgetRefreshSignals.notify(context)
  }

  suspend fun setShowBengaliCalendarDetails(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.SHOW_BENGALI_DETAILS] = enabled }
    WidgetRefreshSignals.notify(context)
  }

  suspend fun setShowGregorianDates(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.SHOW_GREGORIAN_DATES] = enabled }
    WidgetRefreshSignals.notify(context)
  }

  suspend fun setShowPujasAndFestivals(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.SHOW_PUJAS_FESTIVALS] = enabled }
    WidgetRefreshSignals.notify(context)
  }

  suspend fun setShowUserEventsAndReminders(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.SHOW_USER_EVENTS] = enabled }
    WidgetRefreshSignals.notify(context)
  }

  suspend fun setShowWeatherIndicators(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.SHOW_WEATHER_INDICATORS] = enabled }
  }

  suspend fun setUseDynamicColor(enabled: Boolean) {
    context.settingsDataStore.edit { it[Keys.USE_DYNAMIC_COLOR] = enabled }
  }
}
