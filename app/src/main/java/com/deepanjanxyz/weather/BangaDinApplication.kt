package com.deepanjanxyz.weather

import android.app.Application
import com.deepanjanxyz.weather.core.localization.LanguageStore
import com.deepanjanxyz.weather.core.localization.localized
import com.deepanjanxyz.weather.core.location.LocationTracker
import com.deepanjanxyz.weather.core.reminders.BackupManager
import com.deepanjanxyz.weather.core.reminders.ReminderNotificationHelper
import com.deepanjanxyz.weather.core.reminders.ReminderRepository
import com.deepanjanxyz.weather.core.reminders.ReminderRepositoryProvider
import com.deepanjanxyz.weather.core.reminders.RemindersDatabase
import com.deepanjanxyz.weather.core.weather.AppPreferencesRepository
import com.deepanjanxyz.weather.core.weather.LiveWeatherSyncController
import com.deepanjanxyz.weather.core.weather.WeatherRepository
import com.deepanjanxyz.weather.features.widgets.MidnightWidgetRolloverScheduler
import com.deepanjanxyz.weather.features.widgets.WidgetUpdateCoordinator

class AppContainer(application: Application) {
  val locationTracker: LocationTracker by lazy { LocationTracker(application) }
  val preferencesRepository: AppPreferencesRepository by lazy {
    AppPreferencesRepository(application)
  }
  val weatherRepository: WeatherRepository by lazy {
    WeatherRepository.create(application, locationTracker)
  }
  val liveWeatherSyncController: LiveWeatherSyncController by lazy {
    LiveWeatherSyncController(
      locationTracker = locationTracker,
      weatherRepository = weatherRepository,
      preferencesRepository = preferencesRepository,
    )
  }
  val reminderRepository: ReminderRepository by lazy {
    ReminderRepositoryProvider.get(application)
  }
  val backupManager: BackupManager by lazy {
    BackupManager(
      context = application,
      remindersDb = RemindersDatabase.getInstance(application),
      reminderRepository = reminderRepository,
      weatherRepository = weatherRepository,
      preferencesRepository = preferencesRepository,
    )
  }
}

class BangaDinApplication : Application() {
  lateinit var container: AppContainer
    private set

  override fun onCreate() {
    super.onCreate()
    LanguageStore.getLanguage(this)
    container = AppContainer(this)
    ReminderNotificationHelper.ensureChannel(this.localized())
    WidgetUpdateCoordinator.ensurePeriodicSync(this)
    MidnightWidgetRolloverScheduler.scheduleNextMidnight(this)
    container.liveWeatherSyncController.startOrRefreshPipeline()
  }
}
