package com.deepanjanxyz.weather.features.widgets

import android.app.AlarmManager
import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.deepanjanxyz.weather.core.location.LocationProviderSource
import com.deepanjanxyz.weather.core.location.LocationTracker
import com.deepanjanxyz.weather.core.reminders.ReminderRepositoryProvider
import com.deepanjanxyz.weather.core.weather.AppPreferencesRepository
import com.deepanjanxyz.weather.core.weather.LocationMode
import com.deepanjanxyz.weather.core.weather.WeatherRepository
import java.util.Calendar
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

object WidgetDeepLinks {
  const val EXTRA_TARGET_TAB = "extra_target_tab"
  const val EXTRA_OPEN_QUICK_ADD = "extra_open_quick_add"
  const val EXTRA_OPEN_CALENDAR_CHOOSER = "extra_open_calendar_chooser"
  const val EXTRA_PREFILL_HOUR = "extra_prefill_hour"
  const val EXTRA_PREFILL_MINUTE = "extra_prefill_minute"

  fun launchAppIntent(
    context: Context,
    targetTab: String = "today",
    openQuickAdd: Boolean = false,
    openCalendarChooser: Boolean = false,
    prefillHour: Int? = null,
    prefillMinute: Int? = null,
  ): Intent {
    return Intent().apply {
      setClassName(context.packageName, "com.deepanjanxyz.weather.MainActivity")
      flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
      putExtra(EXTRA_TARGET_TAB, targetTab)
      putExtra(EXTRA_OPEN_QUICK_ADD, openQuickAdd)
      putExtra(EXTRA_OPEN_CALENDAR_CHOOSER, openCalendarChooser)
      if (prefillHour != null) putExtra(EXTRA_PREFILL_HOUR, prefillHour)
      if (prefillMinute != null) putExtra(EXTRA_PREFILL_MINUTE, prefillMinute)
    }
  }

  fun launchCalendarChooserIntent(context: Context): Intent =
    launchAppIntent(
      context = context,
      targetTab = "calendar",
      openCalendarChooser = true,
    )

  fun configureWidgetIntent(context: Context, appWidgetId: Int): Intent {
    return Intent(context, WidgetConfigureActivity::class.java).apply {
      action = AppWidgetManager.ACTION_APPWIDGET_CONFIGURE
      putExtra(AppWidgetManager.EXTRA_APPWIDGET_ID, appWidgetId)
      flags = Intent.FLAG_ACTIVITY_NEW_TASK
    }
  }
}

object MidnightWidgetRolloverScheduler {
  const val ACTION_MIDNIGHT_ROLLOVER = "com.deepanjanxyz.weather.ACTION_MIDNIGHT_ROLLOVER"
  private const val REQUEST_CODE = 88421

  fun nextMidnightTriggerMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    val cal =
      Calendar.getInstance().apply {
        timeInMillis = nowMillis
        add(Calendar.DAY_OF_YEAR, 1)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 2)
        set(Calendar.MILLISECOND, 0)
      }
    return cal.timeInMillis
  }

  fun scheduleNextMidnight(context: Context) {
    val appCtx = context.applicationContext
    val alarmManager = appCtx.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
    val intent =
      Intent(appCtx, WidgetDataChangedReceiver::class.java).apply {
        action = ACTION_MIDNIGHT_ROLLOVER
      }
    val pi =
      PendingIntent.getBroadcast(
        appCtx,
        REQUEST_CODE,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
      )
    val triggerAt = nextMidnightTriggerMillis()
    val canExact =
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        alarmManager.canScheduleExactAlarms()
      } else {
        true
      }
    runCatching {
      if (canExact) {
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
      } else {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pi)
      }
    }
  }
}

object WidgetUpdateCoordinator {
  private const val PERIODIC_WORK_NAME = "bangadin_periodic_widget_sync"

  fun ensurePeriodicSync(context: Context) {
    val appCtx = context.applicationContext
    val constraints =
      Constraints.Builder().setRequiredNetworkType(NetworkType.NOT_REQUIRED).build()
    val request =
      PeriodicWorkRequestBuilder<WidgetSyncWorker>(15, TimeUnit.MINUTES)
        .setConstraints(constraints)
        .build()
    WorkManager.getInstance(appCtx)
      .enqueueUniquePeriodicWork(
        PERIODIC_WORK_NAME,
        ExistingPeriodicWorkPolicy.KEEP,
        request,
      )
    MidnightWidgetRolloverScheduler.scheduleNextMidnight(appCtx)
  }

  suspend fun updateAllWidgets(context: Context) {
    val appCtx = context.applicationContext
    runCatching { WeatherGlanceWidget().updateAll(appCtx) }
    runCatching { ClockDateGlanceWidget().updateAll(appCtx) }
    runCatching { RemindersGlanceWidget().updateAll(appCtx) }
    runCatching { QuickSetGlanceWidget().updateAll(appCtx) }
    runCatching { CalendarGridGlanceWidget().updateAll(appCtx) }
    runCatching { CalendarAgendaGlanceWidget().updateAll(appCtx) }
  }
}

private data class SyncTarget(
  val latitude: Double,
  val longitude: Double,
  val explicitLabel: String?,
  val providerSource: LocationProviderSource,
  val recordHistory: Boolean,
)

class WidgetSyncWorker(
  appContext: Context,
  params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
  override suspend fun doWork(): Result {
    val ctx = applicationContext
    val tracker = LocationTracker(ctx)
    val weatherRepo = WeatherRepository.create(ctx, tracker)
    val prefs = AppPreferencesRepository(ctx).preferencesFlow.first()

    val cached = weatherRepo.getCachedWeatherSync()
    val mLat = prefs.manualLatitude
    val mLon = prefs.manualLongitude
    val bestLive = if (prefs.locationMode == LocationMode.LIVE_GPS) tracker.getBestLastKnownCoordinate() else null

    val target =
      when {
        prefs.locationMode == LocationMode.MANUAL_CITY && mLat != null && mLon != null ->
          SyncTarget(mLat, mLon, prefs.manualCityName, LocationProviderSource.MANUAL, false)
        bestLive != null ->
          SyncTarget(bestLive.latitude, bestLive.longitude, null, bestLive.providerSource, true)
        cached != null ->
          SyncTarget(cached.latitude, cached.longitude, cached.locationLabel, LocationProviderSource.NETWORK, false)
        else -> null
      }

    if (target != null) {
      val stale =
        weatherRepo.shouldRefreshForLocation(
          latitude = target.latitude,
          longitude = target.longitude,
          distanceThresholdKm = prefs.distanceThresholdKm,
          refreshIntervalMinutes = prefs.refreshIntervalMinutes,
        )
      if (stale) {
        weatherRepo.fetchWeather(
          latitude = target.latitude,
          longitude = target.longitude,
          explicitLabel = target.explicitLabel,
          providerSource = target.providerSource,
          recordAsGpsHistory = target.recordHistory,
        )
      }
    }

    MidnightWidgetRolloverScheduler.scheduleNextMidnight(ctx)
    WidgetUpdateCoordinator.updateAllWidgets(ctx)
    return Result.success()
  }
}

class WidgetDataChangedReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val pending = goAsync()
    val appCtx = context.applicationContext
    val action = intent.action
    if (
      action == MidnightWidgetRolloverScheduler.ACTION_MIDNIGHT_ROLLOVER ||
        action == Intent.ACTION_DATE_CHANGED ||
        action == Intent.ACTION_TIME_CHANGED ||
        action == Intent.ACTION_TIMEZONE_CHANGED ||
        action == Intent.ACTION_BOOT_COMPLETED
    ) {
      MidnightWidgetRolloverScheduler.scheduleNextMidnight(appCtx)
    }
    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
      try {
        WidgetUpdateCoordinator.updateAllWidgets(appCtx)
      } finally {
        pending.finish()
      }
    }
  }
}

class RefreshWeatherWidgetAction : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    val ctx = context.applicationContext
    val tracker = LocationTracker(ctx)
    val weatherRepo = WeatherRepository.create(ctx, tracker)
    val prefs = AppPreferencesRepository(ctx).preferencesFlow.first()
    val cached = weatherRepo.getCachedWeatherSync()
    val bestLive = if (prefs.locationMode == LocationMode.LIVE_GPS) tracker.getBestLastKnownCoordinate() else null

    val mLat = prefs.manualLatitude
    val mLon = prefs.manualLongitude
    val target =
      when {
        prefs.locationMode == LocationMode.MANUAL_CITY && mLat != null && mLon != null ->
          SyncTarget(mLat, mLon, prefs.manualCityName, LocationProviderSource.MANUAL, false)
        bestLive != null ->
          SyncTarget(bestLive.latitude, bestLive.longitude, null, bestLive.providerSource, true)
        cached != null ->
          SyncTarget(cached.latitude, cached.longitude, cached.locationLabel, LocationProviderSource.NETWORK, false)
        else -> null
      }

    if (target != null) {
      weatherRepo.fetchWeather(
        latitude = target.latitude,
        longitude = target.longitude,
        explicitLabel = target.explicitLabel,
        providerSource = target.providerSource,
        recordAsGpsHistory = target.recordHistory,
      )
    }
    WidgetUpdateCoordinator.updateAllWidgets(ctx)
  }
}

class ToggleReminderCompleteWidgetAction : ActionCallback {
  override suspend fun onAction(
    context: Context,
    glanceId: GlanceId,
    parameters: ActionParameters,
  ) {
    val id = parameters[KEY_REMINDER_ID] ?: return
    val repo = ReminderRepositoryProvider.get(context.applicationContext)
    val current = repo.getById(id) ?: return
    repo.setCompleted(id, !current.isCompleted)
    WidgetUpdateCoordinator.updateAllWidgets(context.applicationContext)
  }

  companion object {
    val KEY_REMINDER_ID = ActionParameters.Key<Long>("reminder_id")
  }
}
