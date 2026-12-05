package com.deepanjanxyz.skyplan.core.weather

import android.content.Context
import com.deepanjanxyz.skyplan.core.localization.LocalizedNumerals
import com.deepanjanxyz.skyplan.core.localization.R as LocR
import java.util.Locale

fun WeatherCondition.localizedLabel(context: Context): String =
  when (this) {
    WeatherCondition.CLEAR_SKY -> context.getString(LocR.string.weather_cond_clear)
    WeatherCondition.PARTLY_CLOUDY -> context.getString(LocR.string.weather_cond_partly_cloudy)
    WeatherCondition.OVERCAST -> context.getString(LocR.string.weather_cond_overcast)
    WeatherCondition.FOG -> context.getString(LocR.string.weather_cond_fog)
    WeatherCondition.DRIZZLE -> context.getString(LocR.string.weather_cond_drizzle)
    WeatherCondition.RAIN -> context.getString(LocR.string.weather_cond_rain)
    WeatherCondition.HEAVY_RAIN -> context.getString(LocR.string.weather_cond_heavy_rain)
    WeatherCondition.SNOW -> context.getString(LocR.string.weather_cond_snow)
    WeatherCondition.THUNDERSTORM -> context.getString(LocR.string.weather_cond_thunderstorm)
  }

fun localizedProviderSource(context: Context, rawSource: String): String =
  when (rawSource.trim().lowercase(Locale.US)) {
    "gps" -> context.getString(LocR.string.weather_provider_gps)
    "network" -> context.getString(LocR.string.weather_provider_network)
    "manual" -> context.getString(LocR.string.weather_provider_manual)
    else -> rawSource
  }

fun HourlyForecastItem.localizedHour(context: Context): String {
  val h = hour24() ?: return timeIso.substringAfter('T', timeIso)
  return LocalizedNumerals.formatHour24(context, h)
}

fun DailyForecastItem.localizedSunrise(context: Context): String =
  localizeSunTime(context, sunriseIso) ?: formattedSunrise()

fun DailyForecastItem.localizedSunset(context: Context): String =
  localizeSunTime(context, sunsetIso) ?: formattedSunset()

private fun localizeSunTime(context: Context, iso: String): String? {
  val timePart = iso.substringAfter('T', iso)
  val parts = timePart.split(":")
  if (parts.size < 2) return null
  val hour24 = parts[0].toIntOrNull() ?: return null
  val min = parts[1].toIntOrNull() ?: return null
  return LocalizedNumerals.formatHourMinute(context, hour24, min)
}

fun RainForecastSummary.localizedSummaryText(context: Context): String {
  if (!willRain) {
    val displayProb = hourProbabilityPercent ?: maxProbabilityPercent
    return context.getString(LocR.string.rain_dry_clear_fmt, displayProb)
  }
  val details = buildString {
    val h = targetHour
    val hp = hourProbabilityPercent
    if (hp != null && h != null) {
      append(context.getString(LocR.string.rain_chance_at_hour_fmt, hp, LocalizedNumerals.formatHour24(context, h)))
      if (maxProbabilityPercent > hp) {
        append(context.getString(LocR.string.rain_up_to_day_max_fmt, maxProbabilityPercent))
      }
    } else {
      append(context.getString(LocR.string.rain_chance_only_fmt, maxProbabilityPercent))
    }
    if (expectedRainMm >= 0.1) {
      append(context.getString(LocR.string.rain_mm_suffix_fmt, expectedRainMm))
    }
    val peakStr = localizedPeakWindow(context)
    if (peakStr != null) {
      append(context.getString(LocR.string.rain_peak_suffix_fmt, peakStr))
    }
  }
  return context.getString(LocR.string.rain_expected_fmt, details)
}

fun RainForecastSummary.localizedNotificationSummary(context: Context): String {
  val prob = hourProbabilityPercent ?: maxProbabilityPercent
  if (!willRain) {
    return context.getString(LocR.string.rain_notif_dry_fmt, locationLabel, prob)
  }
  val mmPart =
    if (expectedRainMm >= 0.1) context.getString(LocR.string.rain_mm_suffix_fmt, expectedRainMm)
    else ""
  val peakStr = localizedPeakWindow(context)
  val peakPart = if (peakStr != null) " ($peakStr)" else ""
  return context.getString(LocR.string.rain_notif_alert_fmt, locationLabel, prob, mmPart, peakPart)
}

private fun RainForecastSummary.localizedPeakWindow(context: Context): String? {
  val start = peakStartHour
  val end = peakEndHour
  return when {
    start != null && end != null -> {
      val s = LocalizedNumerals.formatHour24(context, start)
      val e = LocalizedNumerals.formatHour24(context, end)
      if (s == e) s else "$s – $e"
    }
    else -> peakRainHoursLabel
  }
}

fun RainForecastStatus.localizedText(context: Context, previewHint: Boolean = false): String =
  when (this) {
    is RainForecastStatus.Available -> summary.localizedSummaryText(context)
    is RainForecastStatus.Unavailable ->
      when (reasonType) {
        RainUnavailableReason.BEYOND_7_DAY_RANGE ->
          context.getString(LocR.string.rain_unavailable_beyond_fmt, dateIso.orEmpty())
        RainUnavailableReason.NO_WEATHER_LOADED ->
          if (previewHint) context.getString(LocR.string.rain_unavailable_preview)
          else context.getString(LocR.string.rain_unavailable_not_loaded)
      }
  }
