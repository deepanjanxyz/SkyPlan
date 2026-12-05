package com.deepanjanxyz.skyplan.core.calendar

import java.util.Locale
import java.util.TimeZone
import kotlin.math.PI
import kotlin.math.acos
import kotlin.math.asin
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin
import kotlin.math.tan

data class SolarTimes(
  val sunriseFormatted: String,
  val sunsetFormatted: String,
)

object SolarTimesCalculator {
  const val KOLKATA_LAT = 22.5726
  const val KOLKATA_LON = 88.3639

  fun calculate(
    date: GregorianDate,
    latitude: Double = KOLKATA_LAT,
    longitude: Double = KOLKATA_LON,
    timeZoneOffsetHours: Double = defaultTimeZoneOffsetHours(date),
  ): SolarTimes {
    val dayOfYear = dayOfYear(date)
    val gamma = (2.0 * PI / 365.0) * (dayOfYear - 1)
    val eqTime =
      229.18 *
        (0.000075 +
          0.001868 * cos(gamma) -
          0.032077 * sin(gamma) -
          0.014615 * cos(2.0 * gamma) -
          0.040849 * sin(2.0 * gamma))
    val decl =
      0.006918 -
        0.399912 * cos(gamma) +
        0.070257 * sin(gamma) -
        0.006758 * cos(2.0 * gamma) +
        0.000907 * sin(2.0 * gamma) -
        0.002697 * cos(3.0 * gamma) +
        0.00148 * sin(3.0 * gamma)

    val latRad = Math.toRadians(latitude)
    val zenith = Math.toRadians(90.833)
    val cosHa =
      (cos(zenith) / (cos(latRad) * cos(decl))) - (tan(latRad) * tan(decl))
    val clampedCosHa = cosHa.coerceIn(-1.0, 1.0)
    val haDeg = Math.toDegrees(acos(clampedCosHa))

    val sunriseMinutes = 720.0 - 4.0 * (longitude + haDeg) - eqTime + timeZoneOffsetHours * 60.0
    val sunsetMinutes = 720.0 - 4.0 * (longitude - haDeg) - eqTime + timeZoneOffsetHours * 60.0

    return SolarTimes(
      sunriseFormatted = formatMinutes(sunriseMinutes),
      sunsetFormatted = formatMinutes(sunsetMinutes),
    )
  }

  private fun formatMinutes(rawMinutes: Double): String {
    val total = ((floor(rawMinutes).toInt() % 1440) + 1440) % 1440
    val hour24 = total / 60
    val minute = total % 60
    val amPm = if (hour24 < 12) "AM" else "PM"
    val hour12 =
      when {
        hour24 == 0 -> 12
        hour24 > 12 -> hour24 - 12
        else -> hour24
      }
    return String.format(Locale.US, "%d:%02d %s", hour12, minute, amPm)
  }

  private fun dayOfYear(date: GregorianDate): Int {
    val jan1 = GregorianDate(date.year, 1, 1).toJulianDayNumber()
    return (date.toJulianDayNumber() - jan1) + 1
  }

  private fun defaultTimeZoneOffsetHours(date: GregorianDate): Double {
    val tz = TimeZone.getDefault()
    val millis = date.toEpochMillisAt(12, 0)
    return tz.getOffset(millis) / 3_600_000.0
  }
}
