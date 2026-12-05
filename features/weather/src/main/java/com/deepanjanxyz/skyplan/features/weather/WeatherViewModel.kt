package com.deepanjanxyz.skyplan.features.weather

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.deepanjanxyz.skyplan.core.calendar.BengaliCalendarMode
import com.deepanjanxyz.skyplan.core.localization.AppLanguage
import com.deepanjanxyz.skyplan.core.localization.R as LocR
import com.deepanjanxyz.skyplan.core.localization.UiText
import com.deepanjanxyz.skyplan.core.location.DeviceCoordinate
import com.deepanjanxyz.skyplan.core.location.LocationProviderSource
import com.deepanjanxyz.skyplan.core.weather.AppPreferences
import com.deepanjanxyz.skyplan.core.weather.AppPreferencesRepository
import com.deepanjanxyz.skyplan.core.weather.CitySearchResult
import com.deepanjanxyz.skyplan.core.weather.LiveWeatherSyncController
import com.deepanjanxyz.skyplan.core.weather.SavedPlaceEntity
import com.deepanjanxyz.skyplan.core.weather.WeatherRepository
import com.deepanjanxyz.skyplan.core.weather.WeatherSnapshot
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class WeatherUiState(
  val snapshot: WeatherSnapshot? = null,
  val preferences: AppPreferences = AppPreferences(),
  val savedPlaces: List<SavedPlaceEntity> = emptyList(),
  val liveCoordinate: DeviceCoordinate? = null,
  val hasLocationPermission: Boolean = false,
  val isLoading: Boolean = false,
  val errorMessage: UiText? = null,
  val locationStatusMessage: UiText? = null,
  val citySearchQuery: String = "",
  val citySearchResults: List<CitySearchResult> = emptyList(),
  val isSearchingCities: Boolean = false,
  val citySearchError: UiText? = null,
)

class WeatherViewModel(
  private val weatherRepository: WeatherRepository,
  private val liveWeatherSyncController: LiveWeatherSyncController,
  private val preferencesRepository: AppPreferencesRepository,
) : ViewModel() {

  private val citySearchQuery = MutableStateFlow("")
  private val citySearchResults = MutableStateFlow<List<CitySearchResult>>(emptyList())
  private val isSearchingCities = MutableStateFlow(false)
  private val citySearchError = MutableStateFlow<UiText?>(null)

  val uiState: StateFlow<WeatherUiState> =
    combine(
        weatherRepository.observeCachedWeather(),
        preferencesRepository.preferencesFlow,
        weatherRepository.observeSavedPlaces(),
        liveWeatherSyncController.activeCoordinate,
        liveWeatherSyncController.hasLocationPermission,
        liveWeatherSyncController.isSyncing,
        liveWeatherSyncController.errorMessage,
        liveWeatherSyncController.locationStatusMessage,
        citySearchQuery,
        citySearchResults,
        isSearchingCities,
        citySearchError,
      ) { args ->
        @Suppress("UNCHECKED_CAST")
        WeatherUiState(
          snapshot = args[0] as WeatherSnapshot?,
          preferences = args[1] as AppPreferences,
          savedPlaces = args[2] as List<SavedPlaceEntity>,
          liveCoordinate = args[3] as DeviceCoordinate?,
          hasLocationPermission = args[4] as Boolean,
          isLoading = args[5] as Boolean,
          errorMessage = args[6] as UiText?,
          locationStatusMessage = args[7] as UiText?,
          citySearchQuery = args[8] as String,
          citySearchResults = args[9] as List<CitySearchResult>,
          isSearchingCities = args[10] as Boolean,
          citySearchError = args[11] as UiText?,
        )
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue =
          WeatherUiState(
            hasLocationPermission = liveWeatherSyncController.hasLocationPermission.value
          ),
      )

  init {
    liveWeatherSyncController.startOrRefreshPipeline()
  }

  fun refreshPermissionAndStartTracking() {
    liveWeatherSyncController.startOrRefreshPipeline()
  }

  fun manualRefresh() {
    viewModelScope.launch { liveWeatherSyncController.refreshNow() }
  }

  fun updateCityQuery(query: String) {
    citySearchQuery.value = query
    if (query.trim().length < 2) {
      citySearchResults.value = emptyList()
      citySearchError.value = null
      return
    }
    viewModelScope.launch {
      isSearchingCities.value = true
      citySearchError.value = null
      weatherRepository
        .searchCities(query)
        .onSuccess { results -> citySearchResults.value = results }
        .onFailure { err ->
          citySearchError.value =
            err.localizedMessage?.takeIf { it.isNotBlank() }?.let { UiText.Dynamic(it) }
              ?: UiText.Resource(LocR.string.weather_search_failed)
        }
      isSearchingCities.value = false
    }
  }

  fun selectCity(city: CitySearchResult) {
    viewModelScope.launch {
      preferencesRepository.setManualCity(city.displayLabel, city.latitude, city.longitude)
      weatherRepository.savePlace(
        name = city.displayLabel,
        latitude = city.latitude,
        longitude = city.longitude,
        isPinned = true,
        isGpsHistory = false,
      )
      citySearchQuery.value = ""
      citySearchResults.value = emptyList()
      liveWeatherSyncController.fetchAtCoordinates(
        latitude = city.latitude,
        longitude = city.longitude,
        explicitLabel = city.displayLabel,
        providerSource = LocationProviderSource.MANUAL,
        recordGpsHistory = false,
      )
      liveWeatherSyncController.startOrRefreshPipeline()
    }
  }

  fun selectSavedPlace(place: SavedPlaceEntity) {
    viewModelScope.launch {
      preferencesRepository.setManualCity(place.name, place.latitude, place.longitude)
      weatherRepository.savePlace(
        name = place.name,
        latitude = place.latitude,
        longitude = place.longitude,
        isPinned = place.isPinned,
        isGpsHistory = place.isGpsHistory,
      )
      liveWeatherSyncController.fetchAtCoordinates(
        latitude = place.latitude,
        longitude = place.longitude,
        explicitLabel = place.name,
        providerSource = LocationProviderSource.MANUAL,
        recordGpsHistory = false,
      )
      liveWeatherSyncController.startOrRefreshPipeline()
    }
  }

  fun setManualCoordinates(label: String, latitude: Double, longitude: Double) {
    viewModelScope.launch {
      val cleanLabel = label.trim()
      preferencesRepository.setManualCity(cleanLabel, latitude, longitude)
      weatherRepository.savePlace(
        name = cleanLabel,
        latitude = latitude,
        longitude = longitude,
        isPinned = true,
        isGpsHistory = false,
      )
      liveWeatherSyncController.fetchAtCoordinates(
        latitude = latitude,
        longitude = longitude,
        explicitLabel = cleanLabel.ifBlank { null },
        providerSource = LocationProviderSource.MANUAL,
        recordGpsHistory = false,
      )
      liveWeatherSyncController.startOrRefreshPipeline()
    }
  }

  fun switchToLiveGps() {
    viewModelScope.launch {
      preferencesRepository.enableLiveGps()
      liveWeatherSyncController.startOrRefreshPipeline()
    }
  }

  fun togglePinPlace(place: SavedPlaceEntity) {
    viewModelScope.launch { weatherRepository.togglePinPlace(place.id, !place.isPinned) }
  }

  fun deletePlace(place: SavedPlaceEntity) {
    viewModelScope.launch { weatherRepository.deleteSavedPlace(place.id) }
  }

  fun setLanguage(language: AppLanguage) {
    viewModelScope.launch { preferencesRepository.setLanguage(language) }
  }

  fun setUseFahrenheit(useFahrenheit: Boolean) {
    viewModelScope.launch { preferencesRepository.setUseFahrenheit(useFahrenheit) }
  }

  fun setDistanceThresholdKm(km: Float) {
    viewModelScope.launch {
      preferencesRepository.setDistanceThresholdKm(km)
      liveWeatherSyncController.startOrRefreshPipeline()
    }
  }

  fun setRefreshIntervalMinutes(minutes: Int) {
    viewModelScope.launch {
      preferencesRepository.setRefreshIntervalMinutes(minutes)
      liveWeatherSyncController.startOrRefreshPipeline()
    }
  }

  fun setCalendarMode(mode: BengaliCalendarMode) {
    viewModelScope.launch { preferencesRepository.setCalendarMode(mode) }
  }

  fun setUseBengaliNumerals(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setUseBengaliNumerals(enabled) }
  }

  fun setUseDynamicColor(enabled: Boolean) {
    viewModelScope.launch { preferencesRepository.setUseDynamicColor(enabled) }
  }

  class Factory(
    private val weatherRepository: WeatherRepository,
    private val liveWeatherSyncController: LiveWeatherSyncController,
    private val preferencesRepository: AppPreferencesRepository,
  ) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      return WeatherViewModel(weatherRepository, liveWeatherSyncController, preferencesRepository) as T
    }
  }
}
