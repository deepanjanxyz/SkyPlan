package com.deepanjanxyz.weather.core.reminders

import android.content.Context
import android.net.Uri
import com.deepanjanxyz.weather.core.calendar.BengaliCalendarMode
import com.deepanjanxyz.weather.core.calendar.WidgetRefreshSignals
import com.deepanjanxyz.weather.core.weather.AppPreferencesRepository
import com.deepanjanxyz.weather.core.weather.LocationMode
import com.deepanjanxyz.weather.core.weather.SavedPlaceEntity
import com.deepanjanxyz.weather.core.weather.WeatherRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupSettingsPayload(
  val useFahrenheit: Boolean = false,
  val distanceThresholdKm: Float = 2.0f,
  val refreshIntervalMinutes: Int = 15,
  val locationMode: String = LocationMode.LIVE_GPS.name,
  val manualCityName: String? = null,
  val manualLatitude: Double? = null,
  val manualLongitude: Double? = null,
  val useBengaliNumerals: Boolean = true,
  val calendarMode: String = BengaliCalendarMode.DRIK_PANJIKA.name,
  val useDynamicColor: Boolean = false,
)

@Serializable
data class BangaDinBackupPayload(
  val schemaVersion: Int = 1,
  val exportedAtMillis: Long = System.currentTimeMillis(),
  val reminders: List<ReminderEntity> = emptyList(),
  val customEvents: List<CustomCalendarEventEntity> = emptyList(),
  val savedPlaces: List<SavedPlaceEntity> = emptyList(),
  val settings: BackupSettingsPayload = BackupSettingsPayload(),
)

data class BackupImportSummary(
  val remindersCount: Int,
  val eventsCount: Int,
  val placesCount: Int,
)

class BackupManager(
  private val context: Context,
  private val remindersDb: RemindersDatabase,
  private val reminderRepository: ReminderRepository,
  private val weatherRepository: WeatherRepository,
  private val preferencesRepository: AppPreferencesRepository,
) {
  private val json = Json {
    prettyPrint = true
    ignoreUnknownKeys = true
    encodeDefaults = true
  }

  suspend fun exportToUri(uri: Uri): Result<BackupImportSummary> =
    withContext(Dispatchers.IO) {
      runCatching {
        val reminders = remindersDb.reminderDao().getAllSync()
        val events = remindersDb.customEventDao().getAllSync()
        val places = weatherRepository.getSavedPlacesSync()
        val prefs = preferencesRepository.preferencesFlow.first()

        val payload =
          BangaDinBackupPayload(
            reminders = reminders,
            customEvents = events,
            savedPlaces = places,
            settings =
              BackupSettingsPayload(
                useFahrenheit = prefs.useFahrenheit,
                distanceThresholdKm = prefs.distanceThresholdKm,
                refreshIntervalMinutes = prefs.refreshIntervalMinutes,
                locationMode = prefs.locationMode.name,
                manualCityName = prefs.manualCityName,
                manualLatitude = prefs.manualLatitude,
                manualLongitude = prefs.manualLongitude,
                useBengaliNumerals = prefs.useBengaliNumerals,
                calendarMode = prefs.calendarMode.name,
                useDynamicColor = prefs.useDynamicColor,
              ),
          )

        val encoded = json.encodeToString(payload)
        context.contentResolver.openOutputStream(uri)?.use { stream ->
          stream.write(encoded.toByteArray(Charsets.UTF_8))
          stream.flush()
        } ?: error("Unable to open destination file for writing.")

        BackupImportSummary(
          remindersCount = reminders.size,
          eventsCount = events.size,
          placesCount = places.size,
        )
      }
    }

  suspend fun importFromUri(uri: Uri): Result<BackupImportSummary> =
    withContext(Dispatchers.IO) {
      runCatching {
        val raw =
          context.contentResolver.openInputStream(uri)?.use { stream ->
            stream.bufferedReader(Charsets.UTF_8).readText()
          } ?: error("Unable to open backup file.")

        val payload = json.decodeFromString<BangaDinBackupPayload>(raw)

        // reminders
        val existingReminders = remindersDb.reminderDao().getAllSync()
        val scheduler = ReminderScheduler(context.applicationContext)
        existingReminders.forEach { scheduler.cancel(it.id) }
        remindersDb.reminderDao().deleteAll()
        payload.reminders.forEach { r ->
          remindersDb.reminderDao().insert(r.copy(id = 0L))
        }
        reminderRepository.rescheduleAllActive()

        // custom events
        remindersDb.customEventDao().deleteAll()
        payload.customEvents.forEach { e ->
          remindersDb.customEventDao().insert(e.copy(id = 0L))
        }

        // saved places
        weatherRepository.replaceSavedPlaces(payload.savedPlaces)

        // preferences
        val s = payload.settings
        preferencesRepository.setUseFahrenheit(s.useFahrenheit)
        preferencesRepository.setDistanceThresholdKm(s.distanceThresholdKm)
        preferencesRepository.setRefreshIntervalMinutes(s.refreshIntervalMinutes)
        preferencesRepository.setUseBengaliNumerals(s.useBengaliNumerals)
        preferencesRepository.setUseDynamicColor(s.useDynamicColor)
        runCatching { BengaliCalendarMode.valueOf(s.calendarMode) }
          .getOrNull()
          ?.let { preferencesRepository.setCalendarMode(it) }
        if (
          s.locationMode == LocationMode.MANUAL_CITY.name &&
            s.manualCityName != null &&
            s.manualLatitude != null &&
            s.manualLongitude != null
        ) {
          preferencesRepository.setManualCity(s.manualCityName, s.manualLatitude, s.manualLongitude)
        } else {
          preferencesRepository.enableLiveGps()
        }

        WidgetRefreshSignals.notify(context)

        BackupImportSummary(
          remindersCount = payload.reminders.size,
          eventsCount = payload.customEvents.size,
          placesCount = payload.savedPlaces.size,
        )
      }
    }
}
