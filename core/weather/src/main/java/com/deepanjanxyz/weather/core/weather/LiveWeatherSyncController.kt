package com.deepanjanxyz.weather.core.weather

import com.deepanjanxyz.weather.core.localization.R as LocR
import com.deepanjanxyz.weather.core.localization.UiText
import com.deepanjanxyz.weather.core.location.DeviceCoordinate
import com.deepanjanxyz.weather.core.location.LocationProviderSource
import com.deepanjanxyz.weather.core.location.LocationSignal
import com.deepanjanxyz.weather.core.location.LocationTracker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

// location -> Open-Meteo -> Room and widgets, on the app scope
class LiveWeatherSyncController(
  private val locationTracker: LocationTracker,
  private val weatherRepository: WeatherRepository,
  private val preferencesRepository: AppPreferencesRepository,
) {
  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

  private val _activeCoordinate = MutableStateFlow<DeviceCoordinate?>(null)
  val activeCoordinate: StateFlow<DeviceCoordinate?> = _activeCoordinate.asStateFlow()

  private val _hasLocationPermission = MutableStateFlow(locationTracker.hasLocationPermission())
  val hasLocationPermission: StateFlow<Boolean> = _hasLocationPermission.asStateFlow()

  private val _isSyncing = MutableStateFlow(false)
  val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

  private val _errorMessage = MutableStateFlow<UiText?>(null)
  val errorMessage: StateFlow<UiText?> = _errorMessage.asStateFlow()

  private val _locationStatusMessage = MutableStateFlow<UiText?>(null)
  val locationStatusMessage: StateFlow<UiText?> = _locationStatusMessage.asStateFlow()

  private var trackingJob: Job? = null

  fun startOrRefreshPipeline() {
    val granted = locationTracker.hasLocationPermission()
    _hasLocationPermission.value = granted

    trackingJob?.cancel()
    trackingJob =
      scope.launch {
        val prefs = preferencesRepository.preferencesFlow.first()
        val mLat = prefs.manualLatitude
        val mLon = prefs.manualLongitude

        if (prefs.locationMode == LocationMode.MANUAL_CITY && mLat != null && mLon != null) {
          _activeCoordinate.value =
            DeviceCoordinate(
              latitude = mLat,
              longitude = mLon,
              accuracyMeters = null,
              providerSource = LocationProviderSource.MANUAL,
            )
          _locationStatusMessage.value = null
          val shouldFetch =
            weatherRepository.shouldRefreshForLocation(
              latitude = mLat,
              longitude = mLon,
              distanceThresholdKm = prefs.distanceThresholdKm,
              refreshIntervalMinutes = prefs.refreshIntervalMinutes,
            )
          if (shouldFetch) {
            fetchAtCoordinates(
              latitude = mLat,
              longitude = mLon,
              explicitLabel = prefs.manualCityName,
              providerSource = LocationProviderSource.MANUAL,
              recordGpsHistory = false,
            )
          }
          return@launch
        }

        if (!granted) {
          _locationStatusMessage.value = UiText.Resource(LocR.string.weather_perm_missing_status)
          return@launch
        }

        _locationStatusMessage.value = null
        locationTracker
          .observeLocationUpdates(
            minDistanceMeters = (prefs.distanceThresholdKm * 1000f).coerceAtLeast(250f),
            intervalMs = prefs.refreshIntervalMinutes * 60_000L,
          )
          .collect { signal ->
            when (signal) {
              is LocationSignal.Coordinate -> {
                _activeCoordinate.value = signal.value
                _locationStatusMessage.value = null
                val currentPrefs = preferencesRepository.preferencesFlow.first()
                if (currentPrefs.locationMode == LocationMode.LIVE_GPS) {
                  val shouldRefresh =
                    weatherRepository.shouldRefreshForLocation(
                      latitude = signal.value.latitude,
                      longitude = signal.value.longitude,
                      distanceThresholdKm = currentPrefs.distanceThresholdKm,
                      refreshIntervalMinutes = currentPrefs.refreshIntervalMinutes,
                    )
                  if (shouldRefresh) {
                    fetchAtCoordinates(
                      latitude = signal.value.latitude,
                      longitude = signal.value.longitude,
                      explicitLabel = null,
                      providerSource = signal.value.providerSource,
                      recordGpsHistory = true,
                    )
                  }
                }
              }
              is LocationSignal.PermissionMissing -> {
                _hasLocationPermission.value = false
                _locationStatusMessage.value = UiText.Resource(LocR.string.weather_perm_req_status)
              }
              is LocationSignal.ProviderUnavailable -> {
                _locationStatusMessage.value = UiText.Resource(LocR.string.weather_providers_disabled)
              }
            }
          }
      }
  }

  suspend fun refreshNow() {
    val prefs = preferencesRepository.preferencesFlow.first()
    val mLat = prefs.manualLatitude
    val mLon = prefs.manualLongitude
    val active = _activeCoordinate.value
    val cached = weatherRepository.getCachedWeatherSync()

    when {
      prefs.locationMode == LocationMode.MANUAL_CITY && mLat != null && mLon != null -> {
        fetchAtCoordinates(
          latitude = mLat,
          longitude = mLon,
          explicitLabel = prefs.manualCityName,
          providerSource = LocationProviderSource.MANUAL,
          recordGpsHistory = false,
        )
      }
      active != null -> {
        fetchAtCoordinates(
          latitude = active.latitude,
          longitude = active.longitude,
          explicitLabel = null,
          providerSource = active.providerSource,
          recordGpsHistory = true,
        )
      }
      locationTracker.hasLocationPermission() -> {
        val fix = locationTracker.getBestLastKnownCoordinate()
        if (fix != null) {
          _activeCoordinate.value = fix
          fetchAtCoordinates(
            latitude = fix.latitude,
            longitude = fix.longitude,
            explicitLabel = null,
            providerSource = fix.providerSource,
            recordGpsHistory = true,
          )
        } else if (cached != null) {
          fetchAtCoordinates(
            latitude = cached.latitude,
            longitude = cached.longitude,
            explicitLabel = cached.locationLabel,
            providerSource = LocationProviderSource.NETWORK,
            recordGpsHistory = false,
          )
        } else {
          _errorMessage.value = UiText.Resource(LocR.string.weather_waiting_fix)
          startOrRefreshPipeline()
        }
      }
      cached != null -> {
        fetchAtCoordinates(
          latitude = cached.latitude,
          longitude = cached.longitude,
          explicitLabel = cached.locationLabel,
          providerSource = LocationProviderSource.MANUAL,
          recordGpsHistory = false,
        )
      }
      else -> {
        _errorMessage.value = UiText.Resource(LocR.string.weather_no_coords_err)
      }
    }
  }

  suspend fun fetchAtCoordinates(
    latitude: Double,
    longitude: Double,
    explicitLabel: String?,
    providerSource: LocationProviderSource,
    recordGpsHistory: Boolean,
  ) {
    _isSyncing.value = true
    _errorMessage.value = null
    when (
      val res =
        weatherRepository.fetchWeather(
          latitude = latitude,
          longitude = longitude,
          explicitLabel = explicitLabel,
          providerSource = providerSource,
          recordAsGpsHistory = recordGpsHistory,
        )
    ) {
      is WeatherFetchResult.Success -> {
        _errorMessage.value = null
      }
      is WeatherFetchResult.Error -> {
        _errorMessage.value = res.message
      }
    }
    _isSyncing.value = false
  }
}
