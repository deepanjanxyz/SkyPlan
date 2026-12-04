package com.deepanjanxyz.weather.core.reminders

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.deepanjanxyz.weather.core.calendar.BengaliCalendarEngine
import com.deepanjanxyz.weather.core.calendar.localizedDayMonth
import com.deepanjanxyz.weather.core.calendar.localizedShort
import com.deepanjanxyz.weather.core.localization.AppLanguage
import com.deepanjanxyz.weather.core.localization.LanguageStore
import com.deepanjanxyz.weather.core.localization.R as LocR
import com.deepanjanxyz.weather.core.localization.localized
import com.deepanjanxyz.weather.core.weather.RainForecastStatus
import com.deepanjanxyz.weather.core.weather.WeatherDatabase
import com.deepanjanxyz.weather.core.weather.WeatherSnapshot
import com.deepanjanxyz.weather.core.weather.localizedNotificationSummary
import kotlinx.serialization.json.Json

object ReminderNotificationHelper {
  const val CHANNEL_ID = "bangadin_reminders_channel"
  const val EXTRA_REMINDER_ID = "extra_reminder_id"

  const val ACTION_TRIGGER = "com.deepanjanxyz.weather.ACTION_REMINDER_TRIGGER"
  const val ACTION_SNOOZE_15M = "com.deepanjanxyz.weather.ACTION_SNOOZE_15M"
  const val ACTION_SNOOZE_1H = "com.deepanjanxyz.weather.ACTION_SNOOZE_1H"
  const val ACTION_SNOOZE_TOMORROW = "com.deepanjanxyz.weather.ACTION_SNOOZE_TOMORROW"
  const val ACTION_COMPLETE = "com.deepanjanxyz.weather.ACTION_COMPLETE"

  private val json = Json { ignoreUnknownKeys = true }

  fun ensureChannel(context: Context) {
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
      val lCtx = context.localized()
      val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
      val channel =
        NotificationChannel(
          CHANNEL_ID,
          lCtx.getString(LocR.string.notif_channel_name),
          NotificationManager.IMPORTANCE_HIGH,
        ).apply {
          description = lCtx.getString(LocR.string.notif_channel_desc)
          enableVibration(true)
        }
      manager.createNotificationChannel(channel)
    }
  }

  fun hasNotificationPermission(context: Context): Boolean {
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
      ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) ==
        PackageManager.PERMISSION_GRANTED
    } else {
      NotificationManagerCompat.from(context).areNotificationsEnabled()
    }
  }

  suspend fun loadRainLineForReminder(context: Context, reminder: ReminderItem): String? {
    val lCtx = context.localized()
    val cached =
      runCatching {
        WeatherDatabase.getInstance(context).weatherCacheDao().getCachedSync()
      }.getOrNull() ?: return null
    val snapshot =
      runCatching { json.decodeFromString<WeatherSnapshot>(cached.payloadJson) }.getOrNull()
        ?: return null
    return when (val status = snapshot.rainForecastFor(reminder.date.toIsoString(), reminder.hour)) {
      is RainForecastStatus.Available -> status.summary.localizedNotificationSummary(lCtx)
      is RainForecastStatus.Unavailable -> null
    }
  }

  // Guarded by hasNotificationPermission() below; notify() still needs the
  // permission at the API level, which lint cannot infer across functions.
  @SuppressLint("MissingPermission")
  fun showReminderNotification(
    context: Context,
    reminder: ReminderItem,
    rainSummaryLine: String? = null,
  ) {
    if (!hasNotificationPermission(context)) return
    val lCtx = context.localized()
    ensureChannel(lCtx)
    if (!hasNotificationPermission(context)) return

    val lang = LanguageStore.getLanguage(lCtx)
    val useRegional = lang != AppLanguage.ENGLISH
    val bengali = BengaliCalendarEngine.convert(reminder.date)
    val headerLine =
      "${reminder.formattedTime(lCtx)} · ${reminder.date.localizedShort(lCtx, useRegional)} (${bengali.localizedDayMonth(lCtx, useRegional)})"
    val compactText =
      if (rainSummaryLine != null) "$headerLine · $rainSummaryLine" else headerLine
    val expandedText =
      buildString {
        append(headerLine)
        if (rainSummaryLine != null) {
          append("\n")
          append(rainSummaryLine)
        }
        if (reminder.notes.isNotBlank()) {
          append("\n")
          append(reminder.notes)
        }
      }

    val launchIntent =
      context.packageManager.getLaunchIntentForPackage(context.packageName)?.apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        putExtra(EXTRA_REMINDER_ID, reminder.id)
      }
    val contentPendingIntent =
      launchIntent?.let {
        PendingIntent.getActivity(
          context,
          reminder.id.toInt(),
          it,
          PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
      }

    val builder =
      NotificationCompat.Builder(lCtx, CHANNEL_ID)
        .setSmallIcon(android.R.drawable.ic_popup_reminder)
        .setContentTitle(reminder.title)
        .setContentText(compactText)
        .setStyle(NotificationCompat.BigTextStyle().bigText(expandedText))
        .setPriority(NotificationCompat.PRIORITY_HIGH)
        .setCategory(NotificationCompat.CATEGORY_REMINDER)
        .setAutoCancel(true)
        .setContentIntent(contentPendingIntent)
        .addAction(
          0,
          lCtx.getString(LocR.string.notif_action_done),
          buildActionPendingIntent(context, reminder.id, ACTION_COMPLETE, 1),
        )
        .addAction(
          0,
          lCtx.getString(LocR.string.notif_action_snooze_15m),
          buildActionPendingIntent(context, reminder.id, ACTION_SNOOZE_15M, 2),
        )
        .addAction(
          0,
          lCtx.getString(LocR.string.notif_action_snooze_1h),
          buildActionPendingIntent(context, reminder.id, ACTION_SNOOZE_1H, 3),
        )

    try {
      NotificationManagerCompat.from(context).notify(reminder.id.toInt(), builder.build())
    } catch (_: SecurityException) {
      // permission revoked mid-flight
    }
  }

  fun cancelNotification(context: Context, reminderId: Long) {
    NotificationManagerCompat.from(context).cancel(reminderId.toInt())
  }

  private fun buildActionPendingIntent(
    context: Context,
    reminderId: Long,
    action: String,
    salt: Int,
  ): PendingIntent {
    val intent =
      Intent(context, ReminderAlarmReceiver::class.java).apply {
        this.action = action
        putExtra(EXTRA_REMINDER_ID, reminderId)
      }
    val requestCode = (reminderId * 10 + salt).toInt()
    return PendingIntent.getBroadcast(
      context,
      requestCode,
      intent,
      PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
  }
}
