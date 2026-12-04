package com.deepanjanxyz.weather.core.reminders

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface ReminderDao {
  @Query("SELECT * FROM reminders ORDER BY isCompleted ASC, triggerAtMillis ASC")
  fun observeAll(): Flow<List<ReminderEntity>>

  @Query("SELECT * FROM reminders WHERE dateIso = :dateIso ORDER BY isCompleted ASC, hour ASC, minute ASC")
  fun observeByDate(dateIso: String): Flow<List<ReminderEntity>>

  @Query("SELECT * FROM reminders ORDER BY triggerAtMillis ASC")
  suspend fun getAllSync(): List<ReminderEntity>

  @Query("SELECT * FROM reminders WHERE isCompleted = 0 ORDER BY triggerAtMillis ASC")
  suspend fun getActiveRemindersSync(): List<ReminderEntity>

  @Query("SELECT * FROM reminders WHERE id = :id LIMIT 1")
  suspend fun getById(id: Long): ReminderEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(entity: ReminderEntity): Long

  @Update
  suspend fun update(entity: ReminderEntity)

  @Query("DELETE FROM reminders WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM reminders")
  suspend fun deleteAll()
}

@Dao
interface CustomEventDao {
  @Query("SELECT * FROM custom_calendar_events ORDER BY dateIso ASC")
  fun observeAll(): Flow<List<CustomCalendarEventEntity>>

  @Query("SELECT * FROM custom_calendar_events ORDER BY dateIso ASC")
  suspend fun getAllSync(): List<CustomCalendarEventEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(entity: CustomCalendarEventEntity): Long

  @Query("DELETE FROM custom_calendar_events WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM custom_calendar_events")
  suspend fun deleteAll()
}

@Database(
  entities = [ReminderEntity::class, CustomCalendarEventEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class RemindersDatabase : RoomDatabase() {
  abstract fun reminderDao(): ReminderDao
  abstract fun customEventDao(): CustomEventDao

  companion object {
    @Volatile private var instance: RemindersDatabase? = null

    fun getInstance(context: Context): RemindersDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                RemindersDatabase::class.java,
                "bangadin_reminders.db",
              )
              .fallbackToDestructiveMigration(dropAllTables = true)
              .build()
              .also { instance = it }
        }
    }
  }
}
