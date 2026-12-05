package com.deepanjanxyz.skyplan.core.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ReminderAlarmReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    val reminderId = intent.getLongExtra(ReminderNotificationHelper.EXTRA_REMINDER_ID, -1L)
    if (reminderId <= 0L) return

    val pendingResult = goAsync()
    val appContext = context.applicationContext
    val action = intent.action

    CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
      try {
        val repo = ReminderRepositoryProvider.get(appContext)
        when (action) {
          ReminderNotificationHelper.ACTION_TRIGGER -> {
            val reminder = repo.getById(reminderId)
            if (reminder != null && !reminder.isCompleted) {
              val rainLine = ReminderNotificationHelper.loadRainLineForReminder(appContext, reminder)
              ReminderNotificationHelper.showReminderNotification(appContext, reminder, rainLine)
            }
          }
          ReminderNotificationHelper.ACTION_SNOOZE_15M -> {
            repo.snoozeReminder(reminderId, SnoozeOption.FIFTEEN_MINUTES)
          }
          ReminderNotificationHelper.ACTION_SNOOZE_1H -> {
            repo.snoozeReminder(reminderId, SnoozeOption.ONE_HOUR)
          }
          ReminderNotificationHelper.ACTION_SNOOZE_TOMORROW -> {
            repo.snoozeReminder(reminderId, SnoozeOption.TOMORROW_MORNING)
          }
          ReminderNotificationHelper.ACTION_COMPLETE -> {
            repo.setCompleted(reminderId, true)
          }
        }
      } finally {
        pendingResult.finish()
      }
    }
  }
}

class BootCompletedReceiver : BroadcastReceiver() {
  override fun onReceive(context: Context, intent: Intent) {
    if (
      intent.action == Intent.ACTION_BOOT_COMPLETED ||
        intent.action == Intent.ACTION_MY_PACKAGE_REPLACED
    ) {
      val pendingResult = goAsync()
      val appContext = context.applicationContext
      CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
        try {
          ReminderRepositoryProvider.get(appContext).rescheduleAllActive()
        } finally {
          pendingResult.finish()
        }
      }
    }
  }
}
