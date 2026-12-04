package com.deepanjanxyz.weather.features.weather

import android.Manifest
import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.LocationOff
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.deepanjanxyz.weather.core.calendar.BengaliCalendarEngine
import com.deepanjanxyz.weather.core.calendar.BengaliCalendarMode
import com.deepanjanxyz.weather.core.calendar.GregorianDate
import com.deepanjanxyz.weather.core.calendar.localizedDayMonth
import com.deepanjanxyz.weather.core.calendar.localizedName
import com.deepanjanxyz.weather.core.calendar.localizedShort
import com.deepanjanxyz.weather.core.calendar.localizedShortWeekdayName
import com.deepanjanxyz.weather.core.localization.AppLanguage
import com.deepanjanxyz.weather.core.localization.R as LocR
import com.deepanjanxyz.weather.core.weather.LocationMode
import com.deepanjanxyz.weather.core.weather.SavedPlaceEntity
import com.deepanjanxyz.weather.core.weather.TemperatureFormatter
import com.deepanjanxyz.weather.core.weather.localizedLabel
import com.deepanjanxyz.weather.core.weather.localizedProviderSource
import com.deepanjanxyz.weather.core.weather.localizedSunrise
import com.deepanjanxyz.weather.core.weather.localizedSunset
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun WeatherScreen(
  viewModel: WeatherViewModel,
  backupStatusMessage: String? = null,
  onExportBackup: () -> Unit = {},
  onImportBackup: () -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val state by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current

  val locationLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
      viewModel.refreshPermissionAndStartTracking()
    }

  var showCitySearchSheet by remember { mutableStateOf(false) }
  var showManualCoordsDialog by remember { mutableStateOf(false) }
  var showSettingsSheet by remember { mutableStateOf(false) }

  LazyColumn(
    modifier = modifier.fillMaxSize(),
    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 28.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = stringResource(LocR.string.weather_title),
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = stringResource(LocR.string.weather_subtitle),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        IconButton(
          onClick = { showCitySearchSheet = true },
          modifier = Modifier.testTag("search_city_button"),
        ) {
          Icon(Icons.Rounded.Search, contentDescription = stringResource(LocR.string.weather_search_city_cd))
        }
        IconButton(
          onClick = { showSettingsSheet = true },
          modifier = Modifier.testTag("weather_settings_button"),
        ) {
          Icon(Icons.Rounded.Settings, contentDescription = stringResource(LocR.string.weather_settings_cd))
        }
        IconButton(
          onClick = viewModel::manualRefresh,
          modifier = Modifier.testTag("refresh_weather_button"),
        ) {
          if (state.isLoading) {
            CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
          } else {
            Icon(Icons.Rounded.Refresh, contentDescription = stringResource(LocR.string.weather_refresh_cd))
          }
        }
      }
    }

    if (!state.hasLocationPermission && state.preferences.locationMode == LocationMode.LIVE_GPS) {
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Icon(
                Icons.Rounded.LocationOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onTertiaryContainer,
              )
              Text(
                text = stringResource(LocR.string.weather_perm_title),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
              )
            }
            Text(
              text = stringResource(LocR.string.weather_perm_body),
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onTertiaryContainer,
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
              FilledTonalButton(
                onClick = {
                  locationLauncher.launch(
                    arrayOf(
                      Manifest.permission.ACCESS_COARSE_LOCATION,
                      Manifest.permission.ACCESS_FINE_LOCATION,
                    )
                  )
                },
                modifier = Modifier.testTag("grant_location_button"),
              ) {
                Icon(Icons.Rounded.MyLocation, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text(stringResource(LocR.string.weather_allow_location))
              }
              OutlinedButton(onClick = { showCitySearchSheet = true }) {
                Text(stringResource(LocR.string.weather_search_city_btn))
              }
              OutlinedButton(onClick = { showManualCoordsDialog = true }) {
                Text(stringResource(LocR.string.weather_set_coords_btn))
              }
            }
          }
        }
      }
    }

    state.errorMessage?.let { err ->
      item {
        val cachedSuffix = if (state.snapshot != null) stringResource(LocR.string.weather_cached_suffix) else ""
        Surface(
          color = MaterialTheme.colorScheme.errorContainer,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = err.resolve(context) + cachedSuffix,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onErrorContainer,
            modifier = Modifier.padding(12.dp),
          )
        }
      }
    }

    val locStatus = state.locationStatusMessage
    if (locStatus != null && state.hasLocationPermission) {
      item {
        Surface(
          color = MaterialTheme.colorScheme.surfaceContainerHigh,
          shape = MaterialTheme.shapes.medium,
          modifier = Modifier.fillMaxWidth(),
        ) {
          Text(
            text = locStatus.resolve(context),
            style = MaterialTheme.typography.bodySmall,
            modifier = Modifier.padding(12.dp),
          )
        }
      }
    }

    // coordinates and mode bar
    item {
      val lat =
        state.liveCoordinate?.latitude
          ?: state.snapshot?.latitude
          ?: state.preferences.manualLatitude
      val lon =
        state.liveCoordinate?.longitude
          ?: state.snapshot?.longitude
          ?: state.preferences.manualLongitude
      val rawSource =
        if (state.preferences.locationMode == LocationMode.MANUAL_CITY) "Manual"
        else state.liveCoordinate?.providerSource?.displayName ?: state.snapshot?.providerSource ?: "GPS"
      val sourceLabel = localizedProviderSource(context, rawSource)
      val accuracyText =
        state.liveCoordinate?.accuracyMeters?.let { " · ±${stringResource(LocR.string.fmt_meters, it.toInt())}" }.orEmpty()

      Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Column(
          modifier = Modifier.padding(12.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            Row(
              verticalAlignment = Alignment.CenterVertically,
              horizontalArrangement = Arrangement.spacedBy(6.dp),
              modifier = Modifier.weight(1f),
            ) {
              Icon(
                Icons.Rounded.GpsFixed,
                contentDescription = stringResource(LocR.string.weather_active_coords_cd),
                modifier = Modifier.size(16.dp),
                tint = MaterialTheme.colorScheme.primary,
              )
              Text(
                text =
                  if (lat != null && lon != null)
                    stringResource(LocR.string.weather_coords_fmt, lat, lon, accuracyText)
                  else stringResource(LocR.string.weather_coords_waiting),
                style = MaterialTheme.typography.labelLarge,
              )
            }
            Surface(
              color = MaterialTheme.colorScheme.secondaryContainer,
              shape = MaterialTheme.shapes.small,
            ) {
              Text(
                text = sourceLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
              )
            }
          }

          FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (state.preferences.locationMode == LocationMode.MANUAL_CITY) {
              AssistModeChip(
                label = stringResource(LocR.string.weather_use_live_gps),
                onClick = viewModel::switchToLiveGps,
              )
            }
            AssistModeChip(
              label = stringResource(LocR.string.weather_search_city_btn),
              onClick = { showCitySearchSheet = true },
            )
            AssistModeChip(
              label = stringResource(LocR.string.weather_manual_lat_lon),
              onClick = { showManualCoordsDialog = true },
            )
          }
        }
      }
    }

    val snapshot = state.snapshot
    if (snapshot == null) {
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainer),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            if (state.isLoading) {
              CircularProgressIndicator()
              Text(stringResource(LocR.string.weather_fetching), style = MaterialTheme.typography.bodyMedium)
            } else {
              Text(
                text = stringResource(LocR.string.weather_no_cache_title),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = stringResource(LocR.string.weather_no_cache_body),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Button(onClick = { showCitySearchSheet = true }) {
                Text(stringResource(LocR.string.weather_choose_city))
              }
            }
          }
        }
      }
    } else {
      val useF = state.preferences.useFahrenheit
      item {
        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text(
                  text = snapshot.locationLabel,
                  style = MaterialTheme.typography.titleLarge,
                  fontWeight = FontWeight.Bold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                val updatedRel =
                  DateUtils.getRelativeTimeSpanString(
                    snapshot.updatedAtMillis,
                    System.currentTimeMillis(),
                    DateUtils.MINUTE_IN_MILLIS,
                  )
                Text(
                  text =
                    stringResource(
                      LocR.string.weather_updated_fmt,
                      updatedRel,
                      localizedProviderSource(context, snapshot.providerSource),
                    ),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                )
              }
              Icon(
                imageVector = weatherIconFor(snapshot.current.condition, snapshot.current.isDay),
                contentDescription = snapshot.current.condition.localizedLabel(context),
                modifier = Modifier.size(44.dp),
                tint = MaterialTheme.colorScheme.onPrimaryContainer,
              )
            }

            Row(
              verticalAlignment = Alignment.Bottom,
              horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                text = TemperatureFormatter.format(snapshot.current.temperatureCelsius, useF),
                style = MaterialTheme.typography.displayMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
              )
              Column(modifier = Modifier.padding(bottom = 6.dp)) {
                Text(
                  text = snapshot.current.condition.localizedLabel(context),
                  style = MaterialTheme.typography.bodyMedium,
                  fontWeight = FontWeight.SemiBold,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text =
                    stringResource(
                      LocR.string.weather_feels_like_fmt,
                      TemperatureFormatter.format(snapshot.current.apparentTemperatureCelsius, useF),
                    ),
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f),
                )
              }
            }

            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Rounded.WaterDrop, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(
                  text = stringResource(LocR.string.weather_rain_pct_fmt, snapshot.current.precipitationProbability),
                  style = MaterialTheme.typography.labelMedium,
                )
              }
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
              ) {
                Icon(Icons.Rounded.Air, contentDescription = null, modifier = Modifier.size(16.dp))
                Text(
                  text = stringResource(LocR.string.weather_wind_kmh_fmt, snapshot.current.windSpeedKmh),
                  style = MaterialTheme.typography.labelMedium,
                )
              }
              snapshot.daily.firstOrNull()?.let { todayDaily ->
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Icon(Icons.Rounded.WbSunny, contentDescription = null, modifier = Modifier.size(16.dp))
                  Text(
                    text = todayDaily.localizedSunrise(context),
                    style = MaterialTheme.typography.labelMedium,
                  )
                }
              }
            }
          }
        }
      }

      item {
        Text(
          text = stringResource(LocR.string.weather_hourly_title),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
        )
        Spacer(Modifier.height(6.dp))
        HourlyWeatherTimelineStrip(
          hourly = snapshot.hourly,
          useFahrenheit = useF,
        )
      }

      item {
        Text(
          text = stringResource(LocR.string.weather_seven_day_title),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
        )
      }

      items(snapshot.daily, key = { it.dateIso }) { day ->
        val greg = remember(day.dateIso) { GregorianDate.parseIso(day.dateIso) }
        val bn = remember(greg, state.preferences.calendarMode) {
          BengaliCalendarEngine.convert(greg, state.preferences.calendarMode)
        }
        val bnDayLabel = bn.localizedDayMonth(context, state.preferences.useBengaliNumerals)

        Card(
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
          modifier = Modifier.fillMaxWidth(),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Icon(
              imageVector = weatherIconFor(day.condition, true),
              contentDescription = day.condition.localizedLabel(context),
              modifier = Modifier.size(26.dp),
              tint = MaterialTheme.colorScheme.primary,
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = "${greg.localizedShortWeekdayName(context)}, ${greg.localizedShort(context)} · $bnDayLabel",
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
              )
              Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = stringResource(LocR.string.weather_rain_pct_fmt, day.precipitationProbabilityMax),
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.secondary,
                )
                Text(
                  text = "↑ ${day.localizedSunrise(context)}  ↓ ${day.localizedSunset(context)}",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Text(
              text =
                "${TemperatureFormatter.formatValueOnly(day.tempMaxCelsius, useF)} / ${TemperatureFormatter.formatValueOnly(day.tempMinCelsius, useF)}",
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
          }
        }
      }
    }

    // saved and recent places
    if (state.savedPlaces.isNotEmpty()) {
      item {
        Text(
          text = stringResource(LocR.string.weather_saved_places_title),
          style = MaterialTheme.typography.titleSmall,
          fontWeight = FontWeight.SemiBold,
        )
      }
      items(state.savedPlaces, key = { it.id }) { place ->
        SavedPlaceRow(
          place = place,
          onSelect = { viewModel.selectSavedPlace(place) },
          onTogglePin = { viewModel.togglePinPlace(place) },
          onDelete = { viewModel.deletePlace(place) },
        )
      }
    }
  }

  if (showCitySearchSheet) {
    ModalBottomSheet(onDismissRequest = { showCitySearchSheet = false }) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Text(
          text = stringResource(LocR.string.weather_search_sheet_title),
          style = MaterialTheme.typography.titleLarge,
          fontWeight = FontWeight.Bold,
        )
        OutlinedTextField(
          value = state.citySearchQuery,
          onValueChange = viewModel::updateCityQuery,
          label = { Text(stringResource(LocR.string.weather_city_label)) },
          placeholder = { Text(stringResource(LocR.string.weather_city_hint)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth().testTag("city_search_input"),
        )
        if (state.isSearchingCities) {
          CircularProgressIndicator(modifier = Modifier.size(24.dp))
        }
        state.citySearchError?.let { err ->
          Text(err.resolve(context), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
        }
        state.citySearchResults.forEach { city ->
          Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            shape = MaterialTheme.shapes.small,
            modifier =
              Modifier.fillMaxWidth().clickable {
                viewModel.selectCity(city)
                showCitySearchSheet = false
              },
          ) {
            Column(modifier = Modifier.padding(12.dp)) {
              Text(
                text = city.displayLabel,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
              )
              Text(
                text = String.format(Locale.US, "%.4f°, %.4f°", city.latitude, city.longitude),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }
      }
    }
  }

  if (showManualCoordsDialog) {
    ManualCoordinatesDialog(
      initialLat = state.snapshot?.latitude ?: 22.5726,
      initialLon = state.snapshot?.longitude ?: 88.3639,
      onDismiss = { showManualCoordsDialog = false },
      onApply = { label, lat, lon ->
        viewModel.setManualCoordinates(label, lat, lon)
        showManualCoordsDialog = false
      },
    )
  }

  if (showSettingsSheet) {
    WeatherAndAppSettingsSheet(
      state = state,
      backupStatusMessage = backupStatusMessage,
      onDismiss = { showSettingsSheet = false },
      onLanguageChange = viewModel::setLanguage,
      onToggleFahrenheit = viewModel::setUseFahrenheit,
      onDistanceThresholdChange = viewModel::setDistanceThresholdKm,
      onRefreshIntervalChange = viewModel::setRefreshIntervalMinutes,
      onCalendarModeChange = viewModel::setCalendarMode,
      onToggleNumerals = viewModel::setUseBengaliNumerals,
      onToggleDynamicColor = viewModel::setUseDynamicColor,
      onExportBackup = onExportBackup,
      onImportBackup = onImportBackup,
    )
  }
}

@Composable
private fun AssistModeChip(label: String, onClick: () -> Unit) {
  Surface(
    color = MaterialTheme.colorScheme.secondaryContainer,
    shape = MaterialTheme.shapes.small,
    modifier = Modifier.clickable(onClick = onClick),
  ) {
    Text(
      text = label,
      style = MaterialTheme.typography.labelMedium,
      color = MaterialTheme.colorScheme.onSecondaryContainer,
      modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
    )
  }
}

@Composable
private fun SavedPlaceRow(
  place: SavedPlaceEntity,
  onSelect: () -> Unit,
  onTogglePin: () -> Unit,
  onDelete: () -> Unit,
) {
  Card(
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
    modifier = Modifier.fillMaxWidth().clickable(onClick = onSelect),
  ) {
    Row(
      modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      Column(modifier = Modifier.weight(1f)) {
        Text(
          text = place.name,
          style = MaterialTheme.typography.bodyMedium,
          fontWeight = FontWeight.Medium,
        )
        val tag =
          if (place.isGpsHistory) stringResource(LocR.string.weather_gps_history_tag)
          else stringResource(LocR.string.weather_saved_place_tag)
        Text(
          text = String.format(Locale.US, "%.4f°, %.4f° · %s", place.latitude, place.longitude, tag),
          style = MaterialTheme.typography.labelSmall,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      IconButton(onClick = onTogglePin) {
        Icon(
          Icons.Rounded.PushPin,
          contentDescription =
            if (place.isPinned) stringResource(LocR.string.weather_unpin_place_cd)
            else stringResource(LocR.string.weather_pin_place_cd),
          tint =
            if (place.isPinned) MaterialTheme.colorScheme.primary
            else MaterialTheme.colorScheme.onSurfaceVariant,
        )
      }
      IconButton(onClick = onDelete) {
        Icon(Icons.Rounded.DeleteOutline, contentDescription = stringResource(LocR.string.weather_delete_place_cd))
      }
    }
  }
}

@Composable
private fun ManualCoordinatesDialog(
  initialLat: Double,
  initialLon: Double,
  onDismiss: () -> Unit,
  onApply: (label: String, lat: Double, lon: Double) -> Unit,
) {
  var label by remember { mutableStateOf("") }
  var latText by remember { mutableStateOf(String.format(Locale.US, "%.4f", initialLat)) }
  var lonText by remember { mutableStateOf(String.format(Locale.US, "%.4f", initialLon)) }

  val parsedLat = latText.toDoubleOrNull()?.takeIf { it in -90.0..90.0 }
  val parsedLon = lonText.toDoubleOrNull()?.takeIf { it in -180.0..180.0 }
  val customFallback =
    if (parsedLat != null && parsedLon != null) {
      stringResource(LocR.string.weather_custom_place_fmt, parsedLat, parsedLon)
    } else ""

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text(stringResource(LocR.string.weather_manual_dialog_title)) },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = label,
          onValueChange = { label = it },
          label = { Text(stringResource(LocR.string.weather_place_label_opt)) },
          placeholder = { Text(stringResource(LocR.string.weather_place_hint)) },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = latText,
          onValueChange = { latText = it },
          label = { Text(stringResource(LocR.string.weather_lat_label)) },
          singleLine = true,
          isError = parsedLat == null,
          modifier = Modifier.fillMaxWidth(),
        )
        OutlinedTextField(
          value = lonText,
          onValueChange = { lonText = it },
          label = { Text(stringResource(LocR.string.weather_lon_label)) },
          singleLine = true,
          isError = parsedLon == null,
          modifier = Modifier.fillMaxWidth(),
        )
      }
    },
    confirmButton = {
      Button(
        onClick = {
          if (parsedLat != null && parsedLon != null) {
            val chosenLabel = label.trim().ifBlank { customFallback }
            onApply(chosenLabel, parsedLat, parsedLon)
          }
        },
        enabled = parsedLat != null && parsedLon != null,
      ) {
        Text(stringResource(LocR.string.weather_fetch_btn))
      }
    },
    dismissButton = {
      OutlinedButton(onClick = onDismiss) { Text(stringResource(LocR.string.btn_cancel)) }
    },
  )
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun WeatherAndAppSettingsSheet(
  state: WeatherUiState,
  backupStatusMessage: String?,
  onDismiss: () -> Unit,
  onLanguageChange: (AppLanguage) -> Unit,
  onToggleFahrenheit: (Boolean) -> Unit,
  onDistanceThresholdChange: (Float) -> Unit,
  onRefreshIntervalChange: (Int) -> Unit,
  onCalendarModeChange: (BengaliCalendarMode) -> Unit,
  onToggleNumerals: (Boolean) -> Unit,
  onToggleDynamicColor: (Boolean) -> Unit,
  onExportBackup: () -> Unit,
  onImportBackup: () -> Unit,
) {
  val prefs = state.preferences
  val context = LocalContext.current

  ModalBottomSheet(onDismissRequest = onDismiss) {
    Column(
      modifier =
        Modifier.fillMaxWidth()
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp)
          .padding(bottom = 28.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      Text(
        text = stringResource(LocR.string.settings_title),
        style = MaterialTheme.typography.titleLarge,
        fontWeight = FontWeight.Bold,
      )

      // language switcher
      Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
      ) {
        Icon(
          Icons.Rounded.Translate,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.primary,
          modifier = Modifier.size(18.dp),
        )
        Text(stringResource(LocR.string.settings_language_title), style = MaterialTheme.typography.titleSmall)
      }
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        AppLanguage.supportedLanguages.forEach { lang ->
          FilterChip(
            selected = prefs.language == lang,
            onClick = { onLanguageChange(lang) },
            label = { Text(lang.nativeName) },
            modifier = Modifier.testTag("lang_chip_${lang.tag}"),
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Column {
          Text(stringResource(LocR.string.settings_temp_unit), style = MaterialTheme.typography.titleSmall)
          Text(
            text =
              if (prefs.useFahrenheit) stringResource(LocR.string.settings_unit_f)
              else stringResource(LocR.string.settings_unit_c),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
        Switch(
          checked = prefs.useFahrenheit,
          onCheckedChange = onToggleFahrenheit,
          modifier = Modifier.testTag("unit_fahrenheit_switch"),
        )
      }

      Text(stringResource(LocR.string.settings_distance_threshold), style = MaterialTheme.typography.titleSmall)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(0.5f, 2.0f, 5.0f, 10.0f).forEach { km ->
          FilterChip(
            selected = prefs.distanceThresholdKm == km,
            onClick = { onDistanceThresholdChange(km) },
            label = {
              Text(
                if (km < 1f) stringResource(LocR.string.fmt_meters, (km * 1000).toInt())
                else stringResource(LocR.string.fmt_km, km.toInt())
              )
            },
          )
        }
      }

      Text(stringResource(LocR.string.settings_refresh_interval), style = MaterialTheme.typography.titleSmall)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        listOf(10, 15, 30, 60).forEach { min ->
          FilterChip(
            selected = prefs.refreshIntervalMinutes == min,
            onClick = { onRefreshIntervalChange(min) },
            label = { Text(stringResource(LocR.string.fmt_minutes_short, min)) },
          )
        }
      }

      Text(stringResource(LocR.string.settings_calendar_system), style = MaterialTheme.typography.titleSmall)
      FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        BengaliCalendarMode.entries.forEach { mode ->
          FilterChip(
            selected = prefs.calendarMode == mode,
            onClick = { onCalendarModeChange(mode) },
            label = { Text(mode.localizedName(context)) },
          )
        }
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          stringResource(LocR.string.settings_regional_numerals),
          style = MaterialTheme.typography.titleSmall,
          modifier = Modifier.weight(1f),
        )
        Switch(checked = prefs.useBengaliNumerals, onCheckedChange = onToggleNumerals)
      }

      Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        Text(
          stringResource(LocR.string.settings_dynamic_color),
          style = MaterialTheme.typography.titleSmall,
          modifier = Modifier.weight(1f),
        )
        Switch(checked = prefs.useDynamicColor, onCheckedChange = onToggleDynamicColor)
      }

      // backup and restore
      Text(stringResource(LocR.string.settings_backup_title), style = MaterialTheme.typography.titleSmall)
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        OutlinedButton(
          onClick = onExportBackup,
          modifier = Modifier.weight(1f).testTag("export_backup_button"),
        ) {
          Icon(Icons.Rounded.Download, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(LocR.string.settings_export_json))
        }
        OutlinedButton(
          onClick = onImportBackup,
          modifier = Modifier.weight(1f).testTag("import_backup_button"),
        ) {
          Icon(Icons.Rounded.UploadFile, contentDescription = null, modifier = Modifier.size(16.dp))
          Spacer(Modifier.width(6.dp))
          Text(stringResource(LocR.string.settings_import_json))
        }
      }
      backupStatusMessage?.let { msg ->
        Text(
          text = msg,
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
        )
      }
    }
  }
}
