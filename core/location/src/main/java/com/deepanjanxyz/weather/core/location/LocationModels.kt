package com.deepanjanxyz.weather.core.location

import android.location.Location
import java.util.Locale

enum class LocationProviderSource(val displayName: String) {
  GPS("GPS"),
  NETWORK("Network"),
  MANUAL("Manual");

  companion object {
    fun fromAndroidProvider(provider: String?): LocationProviderSource =
      when (provider?.lowercase(Locale.US)) {
        "gps" -> GPS
        "network", "passive" -> NETWORK
        else -> NETWORK
      }
  }
}

data class DeviceCoordinate(
  val latitude: Double,
  val longitude: Double,
  val accuracyMeters: Float?,
  val providerSource: LocationProviderSource,
  val timestampMillis: Long = System.currentTimeMillis(),
)

sealed interface LocationSignal {
  data class Coordinate(val value: DeviceCoordinate) : LocationSignal
  data object PermissionMissing : LocationSignal
  data class ProviderUnavailable(val message: String) : LocationSignal
}

object LocationDistance {
  fun metersBetween(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
    val results = FloatArray(1)
    Location.distanceBetween(lat1, lon1, lat2, lon2, results)
    return results[0]
  }
}
