package com.deepanjanxyz.skyplan.core.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.work.CoroutineWorker
import androidx.work.Data
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import java.util.concurrent.TimeUnit

class ReminderScheduler(private val context: Context) {

  private val alarmManager: AlarmManager
    get() = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

  fun canScheduleExactAlarms(): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      alarmManager.canScheduleExactAlarms()
    } else {
      true
    }
  }

  fun schedule(reminder: ReminderItem) {
    if (reminder.isCompleted) {
      cancel(reminder.id)
      return
    }
    val now = System.currentTimeMillis()
    if (reminder.triggerAtMillis <= now - 60_000L) {
      // past reminders must not fire unless just snoozed
      return
    }
    val triggerAt = reminder.triggerAtMillis.coerceAtLeast(now + 2_000L)
    val pendingIntent = buildAlarmPendingIntent(reminder.id)

    try {
      if (canScheduleExactAlarms()) {
        alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      } else {
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
      }
    } catch (_: SecurityException) {
      alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pendingIntent)
    }

    // WorkManager fallback when exact alarms are restricted
    val delayMs = (triggerAt - now).coerceAtLeast(1_000L)
    val input = Data.Builder().putLong(ReminderNotificationHelper.EXTRA_REMINDER_ID, reminder.id).build()
    val work =
      OneTimeWorkRequestBuilder<ReminderBackupWorker>()
        .setInitialDelay(delayMs, TimeUnit.MILLISECONDS)
        .setInputData(input)
        .build()
    WorkManager.getInstance(context)
      .enqueueUniqueWork("reminder_${reminder.id}", ExistingWorkPolicy.REPLACE, work)
  }

  fun cancel(reminderId: Long) {
    alarmManager.cancel(buildAlarmPendingIntent(reminderId))
    WorkManager.getInstance(context).cancelUniqueWork("reminder_$reminderId")
    ReminderNotificationHelper.cancelNotification(context, reminderId)
  }

  private fun buildAlarmPendingIntent(reminderId: Long): PendingIntent {
    val intent =
      Intent(context, ReminderAlarmReceiver::class.java).apply {
        action = ReminderNotificationHelper.ACTION_TRIGGER
        putExtra(ReminderNotificationHelper.EXTRA_REMINDER_ID, reminderId)
      }
    return PendingIntent.getBroadcast(
      context,
      reminderId.toInt(),
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }
}

class ReminderBackupWorker(
  appContext: Context,
  params: WorkerParameters,
) : CoroutineWorker(appContext, params) {
  override suspend fun doWork(): Result {
    val reminderId = inputData.getLong(ReminderNotificationHelper.EXTRA_REMINDER_ID, -1L)
    if (reminderId <= 0L) return Result.success()
    val repo = ReminderRepositoryProvider.get(applicationContext)
    val reminder = repo.getById(reminderId) ?: return Result.success()
    val now = System.currentTimeMillis()
    if (!reminder.isCompleted && reminder.triggerAtMillis <= now + 30_000L) {
      val rainLine = ReminderNotificationHelper.loadRainLineForReminder(applicationContext, reminder)
      ReminderNotificationHelper.showReminderNotification(applicationContext, reminder, rainLine)
    }
    return Result.success()
  }
}
