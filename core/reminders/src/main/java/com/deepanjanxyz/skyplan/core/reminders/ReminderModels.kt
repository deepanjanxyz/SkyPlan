package com.deepanjanxyz.skyplan.core.reminders

import android.content.Context
import androidx.annotation.StringRes
import androidx.room.Entity
import androidx.room.PrimaryKey
import com.deepanjanxyz.skyplan.core.calendar.GregorianDate
import com.deepanjanxyz.skyplan.core.localization.LanguageStore
import com.deepanjanxyz.skyplan.core.localization.LocalizedNumerals
import com.deepanjanxyz.skyplan.core.localization.R as LocR
import java.util.Calendar
import java.util.Locale
import kotlinx.serialization.Serializable

enum class ReminderCategory(
  val label: String,
  @StringRes val labelRes: Int,
  val isOutdoorSensitive: Boolean,
) {
  PERSONAL("Personal", LocR.string.cat_personal, false),
  OUTDOOR_TRAVEL("Outdoor & Travel", LocR.string.cat_outdoor, true),
  CULTURAL("Puja & Cultural", LocR.string.cat_cultural, true),
  WORK("Work", LocR.string.cat_work, false),
  HEALTH("Health", LocR.string.cat_health, false),
}

enum class SnoozeOption(val label: String, @StringRes val labelRes: Int) {
  TEN_MINUTES("+10m", LocR.string.snooze_10m),
  FIFTEEN_MINUTES("+15m", LocR.string.snooze_15m),
  ONE_HOUR("+1h", LocR.string.snooze_1h),
  TOMORROW_MORNING("Tomorrow 8 AM", LocR.string.snooze_tomorrow_8am);

  fun computeTargetMillis(nowMillis: Long = System.currentTimeMillis()): Long {
    return when (this) {
      TEN_MINUTES -> nowMillis + 10 * 60_000L
      FIFTEEN_MINUTES -> nowMillis + 15 * 60_000L
      ONE_HOUR -> nowMillis + 60 * 60_000L
      TOMORROW_MORNING -> {
        val cal = Calendar.getInstance().apply {
          timeInMillis = nowMillis
          add(Calendar.DAY_OF_YEAR, 1)
          set(Calendar.HOUR_OF_DAY, 8)
          set(Calendar.MINUTE, 0)
          set(Calendar.SECOND, 0)
          set(Calendar.MILLISECOND, 0)
        }
        cal.timeInMillis
      }
    }
  }
}

@Serializable
@Entity(tableName = "reminders")
data class ReminderEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val notes: String = "",
  val dateIso: String,
  val hour: Int,
  val minute: Int,
  val triggerAtMillis: Long,
  val category: String = ReminderCategory.PERSONAL.name,
  val isCompleted: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

@Serializable
@Entity(tableName = "custom_calendar_events")
data class CustomCalendarEventEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val title: String,
  val dateIso: String,
  val note: String = "",
  val repeatAnnually: Boolean = false,
  val createdAtMillis: Long = System.currentTimeMillis(),
)

data class CustomCalendarEvent(
  val id: Long,
  val title: String,
  val date: GregorianDate,
  val note: String,
  val repeatAnnually: Boolean,
)

data class ReminderItem(
  val id: Long,
  val title: String,
  val notes: String,
  val date: GregorianDate,
  val hour: Int,
  val minute: Int,
  val triggerAtMillis: Long,
  val category: ReminderCategory,
  val isCompleted: Boolean,
  val createdAtMillis: Long,
) {
  fun formattedTime(): String {
    val amPm = if (hour < 12) "AM" else "PM"
    val h12 =
      when {
        hour == 0 -> 12
        hour > 12 -> hour - 12
        else -> hour
      }
    return String.format(Locale.US, "%d:%02d %s", h12, minute, amPm)
  }

  fun formattedTime(context: Context): String = formattedTime(context, false)

  fun formattedTime(context: Context, useRegionalNumerals: Boolean): String =
    LocalizedNumerals.formatHourMinute(
      context,
      hour,
      minute,
      LanguageStore.getLanguage(context).numeralScript(useRegionalNumerals),
    )

  fun isSnoozedFromScheduled(): Boolean {
    val scheduled = date.toEpochMillisAt(hour, minute)
    return !isCompleted && kotlin.math.abs(triggerAtMillis - scheduled) > 60_000L
  }

  fun isOutdoorOrTravelHint(): Boolean {
    if (category.isOutdoorSensitive) return true
    val combined = "$title $notes".lowercase(Locale.US)
    return listOf("travel", "commute", "walk", "trip", "flight", "train", "outdoor", "picnic", "market", "puja", "drive", "run", "bike")
      .any { combined.contains(it) }
  }
}

internal fun ReminderEntity.toDomain(): ReminderItem =
  ReminderItem(
    id = id,
    title = title,
    notes = notes,
    date = GregorianDate.parseIso(dateIso),
    hour = hour,
    minute = minute,
    triggerAtMillis = triggerAtMillis,
    category =
      runCatching { ReminderCategory.valueOf(category) }
        .getOrDefault(ReminderCategory.PERSONAL),
    isCompleted = isCompleted,
    createdAtMillis = createdAtMillis,
  )

internal fun CustomCalendarEventEntity.toDomain(): CustomCalendarEvent =
  CustomCalendarEvent(
    id = id,
    title = title,
    date = GregorianDate.parseIso(dateIso),
    note = note,
    repeatAnnually = repeatAnnually,
  )
