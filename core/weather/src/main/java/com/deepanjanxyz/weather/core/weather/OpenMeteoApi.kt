package com.deepanjanxyz.weather.core.weather

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import retrofit2.http.GET
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class OpenMeteoForecastResponse(
  val latitude: Double,
  val longitude: Double,
  val timezone: String? = null,
  @Json(name = "timezone_abbreviation") val timezoneAbbreviation: String? = null,
  val current: CurrentWeatherDto? = null,
  val hourly: HourlyWeatherDto? = null,
  val daily: DailyWeatherDto? = null,
)

@JsonClass(generateAdapter = true)
data class CurrentWeatherDto(
  val time: String,
  @Json(name = "temperature_2m") val temperature2m: Double,
  @Json(name = "apparent_temperature") val apparentTemperature: Double,
  @Json(name = "weather_code") val weatherCode: Int,
  @Json(name = "wind_speed_10m") val windSpeed10m: Double,
  @Json(name = "precipitation_probability") val precipitationProbability: Int? = null,
  val precipitation: Double? = null,
  val rain: Double? = null,
  @Json(name = "is_day") val isDay: Int = 1,
)

@JsonClass(generateAdapter = true)
data class HourlyWeatherDto(
  val time: List<String> = emptyList(),
  @Json(name = "temperature_2m") val temperature2m: List<Double> = emptyList(),
  @Json(name = "precipitation_probability") val precipitationProbability: List<Int?> = emptyList(),
  val precipitation: List<Double?> = emptyList(),
  val rain: List<Double?> = emptyList(),
  @Json(name = "weather_code") val weatherCode: List<Int> = emptyList(),
  @Json(name = "is_day") val isDay: List<Int> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class DailyWeatherDto(
  val time: List<String> = emptyList(),
  @Json(name = "weather_code") val weatherCode: List<Int> = emptyList(),
  @Json(name = "temperature_2m_max") val temperature2mMax: List<Double> = emptyList(),
  @Json(name = "temperature_2m_min") val temperature2mMin: List<Double> = emptyList(),
  val sunrise: List<String> = emptyList(),
  val sunset: List<String> = emptyList(),
  @Json(name = "precipitation_probability_max") val precipitationProbabilityMax: List<Int?> = emptyList(),
  @Json(name = "precipitation_sum") val precipitationSum: List<Double?> = emptyList(),
  @Json(name = "rain_sum") val rainSum: List<Double?> = emptyList(),
)

@JsonClass(generateAdapter = true)
data class OpenMeteoGeocodingResponse(
  val results: List<GeocodingCityDto>? = null,
)

@JsonClass(generateAdapter = true)
data class GeocodingCityDto(
  val id: Long,
  val name: String,
  val latitude: Double,
  val longitude: Double,
  val country: String? = null,
  val admin1: String? = null,
)

interface OpenMeteoForecastApi {
  @GET("v1/forecast")
  suspend fun getForecast(
    @Query("latitude") latitude: Double,
    @Query("longitude") longitude: Double,
    @Query("current")
    current: String =
      "temperature_2m,apparent_temperature,weather_code,wind_speed_10m,precipitation_probability,precipitation,rain,is_day",
    @Query("hourly")
    hourly: String = "temperature_2m,precipitation_probability,precipitation,rain,weather_code,is_day",
    @Query("daily")
    daily: String =
      "weather_code,temperature_2m_max,temperature_2m_min,sunrise,sunset,precipitation_probability_max,precipitation_sum,rain_sum",
    @Query("timezone") timezone: String = "auto",
    @Query("forecast_days") forecastDays: Int = 7,
  ): OpenMeteoForecastResponse
}

interface OpenMeteoGeocodingApi {
  @GET("v1/search")
  suspend fun searchCities(
    @Query("name") query: String,
    @Query("count") count: Int = 10,
    @Query("language") language: String = "en",
    @Query("format") format: String = "json",
  ): OpenMeteoGeocodingResponse
}
