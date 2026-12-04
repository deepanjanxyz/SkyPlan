package com.deepanjanxyz.weather.core.weather

import android.content.Context
import com.deepanjanxyz.weather.core.calendar.WidgetRefreshSignals
import com.deepanjanxyz.weather.core.localization.R as LocR
import com.deepanjanxyz.weather.core.localization.UiText
import com.deepanjanxyz.weather.core.location.LocationDistance
import com.deepanjanxyz.weather.core.location.LocationProviderSource
import com.deepanjanxyz.weather.core.location.LocationTracker
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory

sealed interface WeatherFetchResult {
  data class Success(val snapshot: WeatherSnapshot, val fromCache: Boolean) : WeatherFetchResult
  data class Error(val message: UiText, val cachedSnapshot: WeatherSnapshot? = null) : WeatherFetchResult
}

class WeatherRepository(
  private val appContext: Context,
  private val forecastApi: OpenMeteoForecastApi,
  private val geocodingApi: OpenMeteoGeocodingApi,
  private val cacheDao: WeatherCacheDao,
  private val savedPlaceDao: SavedPlaceDao,
  private val locationTracker: LocationTracker,
) {
  private val json = Json { ignoreUnknownKeys = true }

  fun observeCachedWeather(): Flow<WeatherSnapshot?> =
    cacheDao.observeCached().map { entity ->
      entity?.let { runCatching { json.decodeFromString<WeatherSnapshot>(it.payloadJson) }.getOrNull() }
    }

  fun observeSavedPlaces(): Flow<List<SavedPlaceEntity>> = savedPlaceDao.observeAll()

  suspend fun getSavedPlacesSync(): List<SavedPlaceEntity> = savedPlaceDao.getAllSync()

  suspend fun savePlace(
    name: String,
    latitude: Double,
    longitude: Double,
    isPinned: Boolean = true,
    isGpsHistory: Boolean = false,
  ) {
    val existing = savedPlaceDao.getAllSync()
    val nearby =
      existing.firstOrNull {
        LocationDistance.metersBetween(it.latitude, it.longitude, latitude, longitude) < 2500f
      }
    if (nearby != null) {
      savedPlaceDao.insert(
        nearby.copy(
          name = name.ifBlank { nearby.name },
          latitude = latitude,
          longitude = longitude,
          isPinned = nearby.isPinned || isPinned,
          isGpsHistory = nearby.isGpsHistory || isGpsHistory,
          lastUsedMillis = System.currentTimeMillis(),
        )
      )
    } else {
      savedPlaceDao.insert(
        SavedPlaceEntity(
          name = name.ifBlank { String.format(Locale.US, "%.2f°, %.2f°", latitude, longitude) },
          latitude = latitude,
          longitude = longitude,
          isPinned = isPinned,
          isGpsHistory = isGpsHistory,
          lastUsedMillis = System.currentTimeMillis(),
        )
      )
    }
  }

  suspend fun togglePinPlace(id: Long, pinned: Boolean) {
    savedPlaceDao.setPinned(id, pinned)
  }

  suspend fun deleteSavedPlace(id: Long) {
    savedPlaceDao.deleteById(id)
  }

  suspend fun replaceSavedPlaces(places: List<SavedPlaceEntity>) {
    savedPlaceDao.deleteAll()
    places.forEach { savedPlaceDao.insert(it.copy(id = 0L)) }
  }

  suspend fun getCachedWeatherSync(): WeatherSnapshot? {
    val entity = cacheDao.getCachedSync() ?: return null
    return runCatching { json.decodeFromString<WeatherSnapshot>(entity.payloadJson) }.getOrNull()
  }

  suspend fun getRainForecastForReminder(dateIso: String, hour: Int?): RainForecastStatus {
    val cached = getCachedWeatherSync()
      ?: return RainForecastStatus.Unavailable(
        reason = "",
        reasonType = RainUnavailableReason.NO_WEATHER_LOADED,
      )
    return cached.rainForecastFor(dateIso, hour)
  }

  suspend fun shouldRefreshForLocation(
    latitude: Double,
    longitude: Double,
    distanceThresholdKm: Float,
    refreshIntervalMinutes: Int,
  ): Boolean {
    val cached = cacheDao.getCachedSync() ?: return true
    val distanceMeters =
      LocationDistance.metersBetween(cached.latitude, cached.longitude, latitude, longitude)
    if (distanceMeters >= distanceThresholdKm * 1000f) return true
    val ageMillis = System.currentTimeMillis() - cached.updatedAtMillis
    return ageMillis >= refreshIntervalMinutes * 60_000L
  }

  suspend fun fetchWeather(
    latitude: Double,
    longitude: Double,
    explicitLabel: String? = null,
    providerSource: LocationProviderSource = LocationProviderSource.MANUAL,
    recordAsGpsHistory: Boolean = false,
  ): WeatherFetchResult {
    return try {
      val response = forecastApi.getForecast(latitude = latitude, longitude = longitude)
      val resolvedLabel =
        explicitLabel
          ?: locationTracker.reverseGeocodeCity(latitude, longitude)
          ?: String.format(Locale.US, "%.2f°, %.2f°", latitude, longitude)

      val snapshot = mapResponseToSnapshot(response, resolvedLabel, providerSource.displayName)
      val payload = json.encodeToString(snapshot)
      cacheDao.save(
        WeatherCacheEntity(
          id = 1,
          payloadJson = payload,
          latitude = response.latitude,
          longitude = response.longitude,
          updatedAtMillis = snapshot.updatedAtMillis,
        )
      )
      if (recordAsGpsHistory) {
        savePlace(
          name = resolvedLabel,
          latitude = latitude,
          longitude = longitude,
          isPinned = false,
          isGpsHistory = true,
        )
      }
      WidgetRefreshSignals.notify(appContext)
      WeatherFetchResult.Success(snapshot = snapshot, fromCache = false)
    } catch (e: Exception) {
      val cached = getCachedWeatherSync()
      val msg =
        e.localizedMessage?.takeIf { it.isNotBlank() }?.let { UiText.Dynamic(it) }
          ?: UiText.Resource(LocR.string.weather_unreachable_err)
      WeatherFetchResult.Error(
        message = msg,
        cachedSnapshot = cached,
      )
    }
  }

  suspend fun searchCities(query: String): Result<List<CitySearchResult>> {
    val trimmed = query.trim()
    if (trimmed.length < 2) return Result.success(emptyList())
    return runCatching {
      val res = geocodingApi.searchCities(query = trimmed)
      (res.results ?: emptyList()).map { dto ->
        CitySearchResult(
          id = dto.id,
          name = dto.name,
          region = dto.admin1.orEmpty(),
          country = dto.country.orEmpty(),
          latitude = dto.latitude,
          longitude = dto.longitude,
        )
      }
    }
  }

  private fun mapResponseToSnapshot(
    dto: OpenMeteoForecastResponse,
    locationLabel: String,
    providerSource: String,
  ): WeatherSnapshot {
    val currentDto = dto.current
    val current =
      if (currentDto != null) {
        CurrentWeather(
          timeIso = currentDto.time,
          temperatureCelsius = currentDto.temperature2m,
          apparentTemperatureCelsius = currentDto.apparentTemperature,
          weatherCode = currentDto.weatherCode,
          windSpeedKmh = currentDto.windSpeed10m,
          precipitationProbability = currentDto.precipitationProbability ?: 0,
          precipitationMm = currentDto.precipitation ?: currentDto.rain ?: 0.0,
          isDay = currentDto.isDay == 1,
        )
      } else {
        CurrentWeather(
          timeIso = "",
          temperatureCelsius = 0.0,
          apparentTemperatureCelsius = 0.0,
          weatherCode = 0,
          windSpeedKmh = 0.0,
          precipitationProbability = 0,
          precipitationMm = 0.0,
          isDay = true,
        )
      }

    val hourlyDto = dto.hourly
    val allHourly =
      if (hourlyDto != null) {
        val count = minOf(hourlyDto.time.size, hourlyDto.temperature2m.size)
        (0 until count).map { idx ->
          HourlyForecastItem(
            timeIso = hourlyDto.time[idx],
            temperatureCelsius = hourlyDto.temperature2m[idx],
            precipitationProbability = hourlyDto.precipitationProbability.getOrNull(idx) ?: 0,
            precipitationMm = hourlyDto.precipitation.getOrNull(idx) ?: 0.0,
            rainMm = hourlyDto.rain.getOrNull(idx) ?: 0.0,
            weatherCode = hourlyDto.weatherCode.getOrNull(idx) ?: 0,
            isDay = (hourlyDto.isDay.getOrNull(idx) ?: 1) == 1,
          )
        }
      } else {
        emptyList()
      }

    val currentHourPrefix = currentDto?.time?.take(13) ?: ""
    val startIndex =
      if (currentHourPrefix.isNotEmpty()) {
        allHourly.indexOfFirst { it.timeIso >= currentHourPrefix }.coerceAtLeast(0)
      } else {
        0
      }
    val next24Hours = allHourly.drop(startIndex).take(24)

    val dailyDto = dto.daily
    val dailyList =
      if (dailyDto != null) {
        val count =
          minOf(
            dailyDto.time.size,
            dailyDto.temperature2mMax.size,
            dailyDto.temperature2mMin.size,
          )
        (0 until count).map { idx ->
          DailyForecastItem(
            dateIso = dailyDto.time[idx],
            weatherCode = dailyDto.weatherCode.getOrNull(idx) ?: 0,
            tempMaxCelsius = dailyDto.temperature2mMax[idx],
            tempMinCelsius = dailyDto.temperature2mMin[idx],
            sunriseIso = dailyDto.sunrise.getOrNull(idx).orEmpty(),
            sunsetIso = dailyDto.sunset.getOrNull(idx).orEmpty(),
            precipitationProbabilityMax =
              dailyDto.precipitationProbabilityMax.getOrNull(idx) ?: 0,
            precipitationSumMm = dailyDto.precipitationSum.getOrNull(idx) ?: 0.0,
            rainSumMm = dailyDto.rainSum.getOrNull(idx) ?: 0.0,
          )
        }
      } else {
        emptyList()
      }

    return WeatherSnapshot(
      latitude = dto.latitude,
      longitude = dto.longitude,
      locationLabel = locationLabel,
      providerSource = providerSource,
      timezone = dto.timezone ?: "auto",
      current = current,
      hourly = next24Hours,
      daily = dailyList,
      allHourly = allHourly,
      updatedAtMillis = System.currentTimeMillis(),
    )
  }

  companion object {
    fun create(context: Context, locationTracker: LocationTracker): WeatherRepository {
      val appCtx = context.applicationContext
      val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
      val logging =
        HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC }
      val client =
        OkHttpClient.Builder()
          .connectTimeout(15, TimeUnit.SECONDS)
          .readTimeout(15, TimeUnit.SECONDS)
          .addInterceptor(logging)
          .build()

      val forecastRetrofit =
        Retrofit.Builder()
          .baseUrl("https://api.open-meteo.com/")
          .client(client)
          .addConverterFactory(MoshiConverterFactory.create(moshi))
          .build()

      val geocodingRetrofit =
        Retrofit.Builder()
          .baseUrl("https://geocoding-api.open-meteo.com/")
          .client(client)
          .addConverterFactory(MoshiConverterFactory.create(moshi))
          .build()

      val db = WeatherDatabase.getInstance(appCtx)
      return WeatherRepository(
        appContext = appCtx,
        forecastApi = forecastRetrofit.create(OpenMeteoForecastApi::class.java),
        geocodingApi = geocodingRetrofit.create(OpenMeteoGeocodingApi::class.java),
        cacheDao = db.weatherCacheDao(),
        savedPlaceDao = db.savedPlaceDao(),
        locationTracker = locationTracker,
      )
    }
  }
}
