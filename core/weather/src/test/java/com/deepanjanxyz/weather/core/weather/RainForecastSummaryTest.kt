package com.deepanjanxyz.weather.core.weather

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RainForecastSummaryTest {

  @Test
  fun rainForecastFor_detectsRainAndPeakHours() {
    val snapshot =
      WeatherSnapshot(
        latitude = 22.5726,
        longitude = 88.3639,
        locationLabel = "Kolkata",
        timezone = "Asia/Kolkata",
        current =
          CurrentWeather(
            timeIso = "2026-12-01T10:00",
            temperatureCelsius = 27.0,
            apparentTemperatureCelsius = 29.0,
            weatherCode = 2,
            windSpeedKmh = 12.0,
            precipitationProbability = 20,
            isDay = true,
          ),
        hourly = emptyList(),
        daily =
          listOf(
            DailyForecastItem(
              dateIso = "2026-12-01",
              weatherCode = 61,
              tempMaxCelsius = 29.0,
              tempMinCelsius = 19.0,
              sunriseIso = "2026-12-01T06:00",
              sunsetIso = "2026-12-01T16:52",
              precipitationProbabilityMax = 80,
              precipitationSumMm = 5.4,
              rainSumMm = 5.4,
            )
          ),
        allHourly =
          listOf(
            HourlyForecastItem("2026-12-01T10:00", 27.0, 15, 0.0, 0.0, 2, true),
            HourlyForecastItem("2026-12-01T14:00", 28.0, 75, 2.2, 2.2, 61, true),
            HourlyForecastItem("2026-12-01T16:00", 26.0, 80, 3.2, 3.2, 63, true),
          ),
        updatedAtMillis = 1_700_000_000_000L,
      )

    val status = snapshot.rainForecastFor("2026-12-01", targetHour = 14)
    assertTrue(status is RainForecastStatus.Available)
    val summary = (status as RainForecastStatus.Available).summary
    assertTrue(summary.willRain)
    assertEquals(75, summary.hourProbabilityPercent)
    assertEquals("2 PM – 4 PM", summary.peakRainHoursLabel)
    assertTrue(summary.notificationSummary.contains("Rain alert (Kolkata)"))
  }

  @Test
  fun rainForecastFor_returnsUnavailableBeyondRange() {
    val snapshot =
      WeatherSnapshot(
        latitude = 22.5726,
        longitude = 88.3639,
        locationLabel = "Kolkata",
        timezone = "Asia/Kolkata",
        current = CurrentWeather("2026-12-01T10:00", 27.0, 28.0, 0, 8.0, 5, 0.0, true),
        hourly = emptyList(),
        daily = emptyList(),
        allHourly = emptyList(),
        updatedAtMillis = 1_700_000_000_000L,
      )

    val status = snapshot.rainForecastFor("2026-12-20", targetHour = 9)
    assertFalse(status is RainForecastStatus.Available)
  }
}
