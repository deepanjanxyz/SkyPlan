package com.example

import android.app.Application
import com.bangadin.core.localization.LanguageStore
import com.bangadin.core.localization.localized
import com.bangadin.core.location.LocationTracker
import com.bangadin.core.reminders.BackupManager
import com.bangadin.core.reminders.ReminderNotificationHelper
import com.bangadin.core.reminders.ReminderRepository
import com.bangadin.core.reminders.ReminderRepositoryProvider
import com.bangadin.core.reminders.RemindersDatabase
import com.bangadin.core.weather.AppPreferencesRepository
import com.bangadin.core.weather.LiveWeatherSyncController
import com.bangadin.core.weather.WeatherRepository
import com.bangadin.features.widgets.MidnightWidgetRolloverScheduler
import com.bangadin.features.widgets.WidgetUpdateCoordinator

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
