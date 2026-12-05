package com.deepanjanxyz.skyplan.core.reminders

import android.content.Context
import com.deepanjanxyz.skyplan.core.calendar.GregorianDate
import com.deepanjanxyz.skyplan.core.calendar.WidgetRefreshSignals
import java.util.Calendar
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class ReminderRepository(
  private val appContext: Context,
  private val dao: ReminderDao,
  private val customEventDao: CustomEventDao,
  private val scheduler: ReminderScheduler,
) {
  fun observeAll(): Flow<List<ReminderItem>> =
    dao.observeAll().map { entities -> entities.map { it.toDomain() } }

  fun observeByDate(date: GregorianDate): Flow<List<ReminderItem>> =
    dao.observeByDate(date.toIsoString()).map { entities -> entities.map { it.toDomain() } }

  fun observeCustomEvents(): Flow<List<CustomCalendarEvent>> =
    customEventDao.observeAll().map { list -> list.map { it.toDomain() } }

  suspend fun getById(id: Long): ReminderItem? = dao.getById(id)?.toDomain()

  fun canScheduleExactAlarms(): Boolean = scheduler.canScheduleExactAlarms()

  suspend fun saveReminder(
    existingId: Long? = null,
    title: String,
    notes: String,
    date: GregorianDate,
    hour: Int,
    minute: Int,
    category: ReminderCategory,
  ): Long {
    val triggerAt = date.toEpochMillisAt(hour, minute)
    val entity =
      if (existingId != null && existingId > 0L) {
        val current = dao.getById(existingId)
        ReminderEntity(
          id = existingId,
          title = title.trim(),
          notes = notes.trim(),
          dateIso = date.toIsoString(),
          hour = hour,
          minute = minute,
          triggerAtMillis = triggerAt,
          category = category.name,
          isCompleted = current?.isCompleted ?: false,
          createdAtMillis = current?.createdAtMillis ?: System.currentTimeMillis(),
        )
      } else {
        ReminderEntity(
          title = title.trim(),
          notes = notes.trim(),
          dateIso = date.toIsoString(),
          hour = hour,
          minute = minute,
          triggerAtMillis = triggerAt,
          category = category.name,
          isCompleted = false,
        )
      }
    val id = dao.insert(entity)
    val saved = entity.copy(id = id).toDomain()
    scheduler.schedule(saved)
    WidgetRefreshSignals.notify(appContext)
    return id
  }

  suspend fun setCompleted(id: Long, completed: Boolean) {
    val entity = dao.getById(id) ?: return
    val updated = entity.copy(isCompleted = completed)
    dao.update(updated)
    if (completed) {
      scheduler.cancel(id)
    } else {
      scheduler.schedule(updated.toDomain())
    }
    WidgetRefreshSignals.notify(appContext)
  }

  suspend fun snoozeReminder(id: Long, option: SnoozeOption) {
    val entity = dao.getById(id) ?: return
    val newTriggerMillis = option.computeTargetMillis()
    val cal = Calendar.getInstance().apply { timeInMillis = newTriggerMillis }
    val newDate = GregorianDate.fromEpochMillis(newTriggerMillis)
    val updated =
      entity.copy(
        dateIso = newDate.toIsoString(),
        hour = cal.get(Calendar.HOUR_OF_DAY),
        minute = cal.get(Calendar.MINUTE),
        triggerAtMillis = newTriggerMillis,
        isCompleted = false,
      )
    dao.update(updated)
    scheduler.cancel(id)
    scheduler.schedule(updated.toDomain())
    WidgetRefreshSignals.notify(appContext)
  }

  suspend fun deleteReminder(id: Long) {
    scheduler.cancel(id)
    dao.deleteById(id)
    WidgetRefreshSignals.notify(appContext)
  }

  suspend fun addCustomEvent(
    title: String,
    date: GregorianDate,
    note: String,
    repeatAnnually: Boolean,
  ): Long {
    return customEventDao.insert(
      CustomCalendarEventEntity(
        title = title.trim(),
        dateIso = date.toIsoString(),
        note = note.trim(),
        repeatAnnually = repeatAnnually,
      )
    )
  }

  suspend fun deleteCustomEvent(id: Long) {
    customEventDao.deleteById(id)
  }

  suspend fun rescheduleAllActive() {
    val active = dao.getActiveRemindersSync()
    for (entity in active) {
      scheduler.schedule(entity.toDomain())
    }
  }
}

object ReminderRepositoryProvider {
  @Volatile private var instance: ReminderRepository? = null

  fun get(context: Context): ReminderRepository {
    return instance
      ?: synchronized(this) {
        instance
          ?: run {
            val appCtx = context.applicationContext
            val db = RemindersDatabase.getInstance(appCtx)
            ReminderRepository(
              appContext = appCtx,
              dao = db.reminderDao(),
              customEventDao = db.customEventDao(),
              scheduler = ReminderScheduler(appCtx),
            )
          }
            .also { instance = it }
      }
  }
}
