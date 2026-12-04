package com.deepanjanxyz.weather.core.weather

import java.util.Locale
import kotlinx.serialization.Serializable

enum class WeatherCondition(val label: String, val bengaliLabel: String) {
  CLEAR_SKY("Clear sky", "পরিষ্কার আকাশ"),
  PARTLY_CLOUDY("Partly cloudy", "আংশিক মেঘলা"),
  OVERCAST("Overcast", "মেঘাচ্ছন্ন"),
  FOG("Fog & mist", "কুয়াশা"),
  DRIZZLE("Drizzle", "গুঁড়ি গুঁড়ি বৃষ্টি"),
  RAIN("Rain", "বৃষ্টি"),
  HEAVY_RAIN("Heavy rain", "ভারী বৃষ্টি"),
  SNOW("Snow", "তুষারপাত"),
  THUNDERSTORM("Thunderstorm", "বজ্রসহ বৃষ্টি");

  val isRainy: Boolean
    get() = this == DRIZZLE || this == RAIN || this == HEAVY_RAIN || this == THUNDERSTORM

  companion object {
    fun fromWmoCode(code: Int): WeatherCondition =
      when (code) {
        0 -> CLEAR_SKY
        1, 2 -> PARTLY_CLOUDY
        3 -> OVERCAST
        45, 48 -> FOG
        51, 53, 55, 56, 57 -> DRIZZLE
        61, 63, 80, 81 -> RAIN
        65, 66, 67, 82 -> HEAVY_RAIN
        71, 73, 75, 77, 85, 86 -> SNOW
        95, 96, 99 -> THUNDERSTORM
        else -> PARTLY_CLOUDY
      }
  }
}

@Serializable
data class CurrentWeather(
  val timeIso: String,
  val temperatureCelsius: Double,
  val apparentTemperatureCelsius: Double,
  val weatherCode: Int,
  val windSpeedKmh: Double,
  val precipitationProbability: Int,
  val precipitationMm: Double = 0.0,
  val isDay: Boolean,
) {
  val condition: WeatherCondition
    get() = WeatherCondition.fromWmoCode(weatherCode)
}

@Serializable
data class HourlyForecastItem(
  val timeIso: String,
  val temperatureCelsius: Double,
  val precipitationProbability: Int,
  val precipitationMm: Double = 0.0,
  val rainMm: Double = 0.0,
  val weatherCode: Int,
  val isDay: Boolean,
) {
  val condition: WeatherCondition
    get() = WeatherCondition.fromWmoCode(weatherCode)

  fun hour24(): Int? = timeIso.substringAfter('T', "").substringBefore(':').toIntOrNull()

  fun formattedHour(): String {
    val hour24 = hour24() ?: return timeIso.substringAfter('T', timeIso)
    return formatHour24(hour24)
  }
}

@Serializable
data class DailyForecastItem(
  val dateIso: String,
  val weatherCode: Int,
  val tempMaxCelsius: Double,
  val tempMinCelsius: Double,
  val sunriseIso: String,
  val sunsetIso: String,
  val precipitationProbabilityMax: Int,
  val precipitationSumMm: Double = 0.0,
  val rainSumMm: Double = 0.0,
) {
  val condition: WeatherCondition
    get() = WeatherCondition.fromWmoCode(weatherCode)

  fun formattedSunrise(): String = formatSunTime(sunriseIso)

  fun formattedSunset(): String = formatSunTime(sunsetIso)

  private fun formatSunTime(iso: String): String {
    val timePart = iso.substringAfter('T', iso)
    val parts = timePart.split(":")
    if (parts.size < 2) return timePart
    val hour24 = parts[0].toIntOrNull() ?: return timePart
    val min = parts[1].toIntOrNull() ?: return timePart
    val amPm = if (hour24 < 12) "AM" else "PM"
    val h12 =
      when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
      }
    return String.format(Locale.US, "%d:%02d %s", h12, min, amPm)
  }
}

@Serializable
data class WeatherSnapshot(
  val latitude: Double,
  val longitude: Double,
  val locationLabel: String,
  val providerSource: String = "Manual",
  val timezone: String,
  val current: CurrentWeather,
  val hourly: List<HourlyForecastItem>,
  val daily: List<DailyForecastItem>,
  val allHourly: List<HourlyForecastItem> = hourly,
  val updatedAtMillis: Long,
) {
  fun rainForecastFor(dateIso: String, targetHour: Int? = null): RainForecastStatus {
    val dayMatch = daily.firstOrNull { it.dateIso == dateIso }
    val dayHours =
      (if (allHourly.isNotEmpty()) allHourly else hourly).filter {
        it.timeIso.startsWith(dateIso)
      }

    if (dayMatch == null && dayHours.isEmpty()) {
      return RainForecastStatus.Unavailable(
        reason = "No forecast for $dateIso (beyond 7-day Open-Meteo range)",
        reasonType = RainUnavailableReason.BEYOND_7_DAY_RANGE,
        dateIso = dateIso,
      )
    }

    val targetHourItem =
      if (targetHour != null) {
        dayHours.firstOrNull { it.hour24() == targetHour }
      } else {
        null
      }

    val maxProb =
      maxOf(
        dayMatch?.precipitationProbabilityMax ?: 0,
        dayHours.maxOfOrNull { it.precipitationProbability } ?: 0,
      )
    val totalRainMm =
      maxOf(
        dayMatch?.rainSumMm ?: 0.0,
        dayMatch?.precipitationSumMm ?: 0.0,
        dayHours.sumOf { maxOf(it.rainMm, it.precipitationMm) },
      )
    val hourProb = targetHourItem?.precipitationProbability
    val hourRainMm = targetHourItem?.let { maxOf(it.rainMm, it.precipitationMm) } ?: 0.0

    val rainyHours =
      dayHours.filter {
        it.precipitationProbability >= 35 ||
          maxOf(it.rainMm, it.precipitationMm) >= 0.2 ||
          it.condition.isRainy
      }
    val peakHoursLabel =
      when {
        rainyHours.isEmpty() -> null
        rainyHours.size == 1 -> rainyHours.first().formattedHour()
        else -> {
          val firstH = rainyHours.first().formattedHour()
          val lastH = rainyHours.last().formattedHour()
          if (firstH == lastH) firstH else "$firstH – $lastH"
        }
      }

    val isRainExpected =
      maxProb >= 35 ||
        totalRainMm >= 0.2 ||
        (hourProb != null && hourProb >= 35) ||
        (dayMatch?.condition?.isRainy == true) ||
        (targetHourItem?.condition?.isRainy == true)

    val summaryText =
      if (isRainExpected) {
        buildString {
          append("Rain expected (")
          if (hourProb != null) {
            append("${hourProb}% at ${formatHour24(targetHour!!)}")
            if (maxProb > hourProb) append(", up to $maxProb% day max")
          } else {
            append("$maxProb% chance")
          }
          if (totalRainMm >= 0.1) {
            append(String.format(Locale.US, ", ~%.1f mm", totalRainMm))
          }
          if (peakHoursLabel != null) {
            append(" · peak $peakHoursLabel")
          }
          append(")")
        }
      } else {
        val displayProb = hourProb ?: maxProb
        "Dry & clear ($displayProb% rain chance)"
      }

    val notificationSummary =
      if (isRainExpected) {
        buildString {
          append("Rain alert (${locationLabel}): ")
          append("${hourProb ?: maxProb}% chance")
          if (totalRainMm >= 0.1) {
            append(String.format(Locale.US, ", ~%.1f mm", totalRainMm))
          }
          if (peakHoursLabel != null) {
            append(" ($peakHoursLabel)")
          }
        }
      } else {
        "Weather (${locationLabel}): Dry, ${hourProb ?: maxProb}% rain chance"
      }

    return RainForecastStatus.Available(
      RainForecastSummary(
        dateIso = dateIso,
        locationLabel = locationLabel,
        willRain = isRainExpected,
        maxProbabilityPercent = maxProb,
        hourProbabilityPercent = hourProb,
        expectedRainMm = totalRainMm,
        hourRainMm = hourRainMm,
        peakRainHoursLabel = peakHoursLabel,
        summaryText = summaryText,
        notificationSummary = notificationSummary,
        targetHour = targetHour,
        peakStartHour = rainyHours.firstOrNull()?.hour24(),
        peakEndHour = rainyHours.lastOrNull()?.hour24(),
      )
    )
  }
}

enum class RainUnavailableReason {
  BEYOND_7_DAY_RANGE,
  NO_WEATHER_LOADED,
}

data class RainForecastSummary(
  val dateIso: String,
  val locationLabel: String,
  val willRain: Boolean,
  val maxProbabilityPercent: Int,
  val hourProbabilityPercent: Int?,
  val expectedRainMm: Double,
  val hourRainMm: Double,
  val peakRainHoursLabel: String?,
  val summaryText: String,
  val notificationSummary: String,
  val targetHour: Int? = null,
  val peakStartHour: Int? = null,
  val peakEndHour: Int? = null,
)

sealed interface RainForecastStatus {
  data class Available(val summary: RainForecastSummary) : RainForecastStatus
  data class Unavailable(
    val reason: String,
    val reasonType: RainUnavailableReason = RainUnavailableReason.BEYOND_7_DAY_RANGE,
    val dateIso: String? = null,
  ) : RainForecastStatus
}

data class CitySearchResult(
  val id: Long,
  val name: String,
  val region: String,
  val country: String,
  val latitude: Double,
  val longitude: Double,
) {
  val displayLabel: String
    get() = listOf(name, region, country).filter { it.isNotBlank() }.joinToString(", ")
}

object TemperatureFormatter {
  fun format(celsius: Double, useFahrenheit: Boolean): String {
    val value = if (useFahrenheit) (celsius * 9.0 / 5.0) + 32.0 else celsius
    val unit = if (useFahrenheit) "°F" else "°C"
    return "${kotlin.math.round(value).toInt()}$unit"
  }

  fun formatValueOnly(celsius: Double, useFahrenheit: Boolean): String {
    val value = if (useFahrenheit) (celsius * 9.0 / 5.0) + 32.0 else celsius
    return "${kotlin.math.round(value).toInt()}°"
  }
}

internal fun formatHour24(hour24: Int): String =
  when {
    hour24 == 0 -> "12 AM"
    hour24 < 12 -> "$hour24 AM"
    hour24 == 12 -> "12 PM"
    else -> "${hour24 - 12} PM"
  }
