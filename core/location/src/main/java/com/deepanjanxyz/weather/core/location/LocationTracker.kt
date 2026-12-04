package com.deepanjanxyz.weather.core.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Build
import android.os.Bundle
import android.os.Looper
import androidx.core.content.ContextCompat
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

// LocationManager only (no Play Services): GPS first, network as fallback
class LocationTracker(private val context: Context) {

  private val locationManager: LocationManager
    get() = context.applicationContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager

  fun hasLocationPermission(): Boolean {
    val fine =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    val coarse =
      ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) ==
        PackageManager.PERMISSION_GRANTED
    return fine || coarse
  }

  fun hasFineLocationPermission(): Boolean {
    return ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
      PackageManager.PERMISSION_GRANTED
  }

  fun isAnyProviderEnabled(): Boolean {
    val gps = runCatching { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
    val net = runCatching { locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)
    return gps || net
  }

  @SuppressLint("MissingPermission")
  fun getBestLastKnownCoordinate(): DeviceCoordinate? {
    if (!hasLocationPermission()) return null
    val candidates = mutableListOf<Location>()
    if (hasFineLocationPermission()) {
      runCatching { locationManager.getLastKnownLocation(LocationManager.GPS_PROVIDER) }
        .getOrNull()
        ?.let { candidates += it }
    }
    runCatching { locationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER) }
      .getOrNull()
      ?.let { candidates += it }
    runCatching { locationManager.getLastKnownLocation(LocationManager.PASSIVE_PROVIDER) }
      .getOrNull()
      ?.let { candidates += it }

    val best =
      candidates
        .sortedWith(
          compareByDescending<Location> { it.provider == LocationManager.GPS_PROVIDER }
            .thenByDescending { it.time }
        )
        .firstOrNull() ?: return null

    return best.toDeviceCoordinate()
  }

  @SuppressLint("MissingPermission")
  fun observeLocationUpdates(
    minDistanceMeters: Float = 250f,
    intervalMs: Long = 60_000L,
  ): Flow<LocationSignal> = callbackFlow {
    if (!hasLocationPermission()) {
      trySend(LocationSignal.PermissionMissing)
      close()
      return@callbackFlow
    }

    val gpsEnabled =
      hasFineLocationPermission() &&
        runCatching { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) }.getOrDefault(false)
    val networkEnabled =
      runCatching { locationManager.isProviderEnabled(LocationManager.NETWORK_PROVIDER) }.getOrDefault(false)

    if (!gpsEnabled && !networkEnabled) {
      trySend(
        LocationSignal.ProviderUnavailable(
          "GPS and Network location providers are disabled in device settings."
        )
      )
      close()
      return@callbackFlow
    }

    // send the last known fix while waiting for live updates
    getBestLastKnownCoordinate()?.let { trySend(LocationSignal.Coordinate(it)) }

    var lastGpsFixMillis = 0L

    val gpsListener =
      object : LocationListener {
        override fun onLocationChanged(location: Location) {
          lastGpsFixMillis = System.currentTimeMillis()
          trySend(LocationSignal.Coordinate(location.toDeviceCoordinate(LocationProviderSource.GPS)))
        }

        @Deprecated("Deprecated in Android API 29")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
      }

    val networkListener =
      object : LocationListener {
        override fun onLocationChanged(location: Location) {
          // prefer GPS when the last fix is recent
          val gpsRecentlyActive =
            gpsEnabled && (System.currentTimeMillis() - lastGpsFixMillis) < intervalMs.coerceAtLeast(120_000L)
          if (!gpsRecentlyActive) {
            trySend(
              LocationSignal.Coordinate(
                location.toDeviceCoordinate(LocationProviderSource.NETWORK)
              )
            )
          }
        }

        @Deprecated("Deprecated in Android API 29")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
      }

    if (gpsEnabled) {
      runCatching {
        locationManager.requestLocationUpdates(
          LocationManager.GPS_PROVIDER,
          intervalMs,
          minDistanceMeters,
          gpsListener,
          Looper.getMainLooper(),
        )
      }
    }

    if (networkEnabled) {
      runCatching {
        locationManager.requestLocationUpdates(
          LocationManager.NETWORK_PROVIDER,
          intervalMs,
          minDistanceMeters,
          networkListener,
          Looper.getMainLooper(),
        )
      }
    }

    awaitClose {
      runCatching { locationManager.removeUpdates(gpsListener) }
      runCatching { locationManager.removeUpdates(networkListener) }
    }
  }

  suspend fun reverseGeocodeCity(latitude: Double, longitude: Double): String? =
    withContext(Dispatchers.IO) {
      if (!Geocoder.isPresent()) return@withContext null
      runCatching {
        val geocoder = Geocoder(context, Locale.getDefault())
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
          suspendCancellableCoroutine { cont ->
            geocoder.getFromLocation(latitude, longitude, 1) { list ->
              val addr = list.firstOrNull()
              val name =
                listOfNotNull(addr?.locality ?: addr?.subAdminArea, addr?.adminArea, addr?.countryCode)
                  .distinct()
                  .take(2)
                  .joinToString(", ")
                  .ifBlank { null }
              if (cont.isActive) cont.resume(name)
            }
          }
        } else {
          @Suppress("DEPRECATION")
          val addr = geocoder.getFromLocation(latitude, longitude, 1)?.firstOrNull()
          listOfNotNull(addr?.locality ?: addr?.subAdminArea, addr?.adminArea, addr?.countryCode)
            .distinct()
            .take(2)
            .joinToString(", ")
            .ifBlank { null }
        }
      }.getOrNull()
    }

  private fun Location.toDeviceCoordinate(
    forcedSource: LocationProviderSource? = null,
  ): DeviceCoordinate {
    return DeviceCoordinate(
      latitude = latitude,
      longitude = longitude,
      accuracyMeters = if (hasAccuracy()) accuracy else null,
      providerSource = forcedSource ?: LocationProviderSource.fromAndroidProvider(provider),
      timestampMillis = if (time > 0L) time else System.currentTimeMillis(),
    )
  }
}
