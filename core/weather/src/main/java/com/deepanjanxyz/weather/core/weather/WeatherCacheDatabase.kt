package com.deepanjanxyz.weather.core.weather

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.Serializable

@Entity(tableName = "weather_cache")
data class WeatherCacheEntity(
  @PrimaryKey val id: Int = 1,
  val payloadJson: String,
  val latitude: Double,
  val longitude: Double,
  val updatedAtMillis: Long,
)

@Serializable
@Entity(tableName = "saved_places")
data class SavedPlaceEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0L,
  val name: String,
  val latitude: Double,
  val longitude: Double,
  val isPinned: Boolean = false,
  val isGpsHistory: Boolean = false,
  val lastUsedMillis: Long = System.currentTimeMillis(),
)

@Dao
interface WeatherCacheDao {
  @Query("SELECT * FROM weather_cache WHERE id = 1 LIMIT 1")
  fun observeCached(): Flow<WeatherCacheEntity?>

  @Query("SELECT * FROM weather_cache WHERE id = 1 LIMIT 1")
  suspend fun getCachedSync(): WeatherCacheEntity?

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun save(entity: WeatherCacheEntity)
}

@Dao
interface SavedPlaceDao {
  @Query("SELECT * FROM saved_places ORDER BY isPinned DESC, lastUsedMillis DESC LIMIT 20")
  fun observeAll(): Flow<List<SavedPlaceEntity>>

  @Query("SELECT * FROM saved_places ORDER BY isPinned DESC, lastUsedMillis DESC")
  suspend fun getAllSync(): List<SavedPlaceEntity>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insert(place: SavedPlaceEntity): Long

  @Query("UPDATE saved_places SET isPinned = :pinned WHERE id = :id")
  suspend fun setPinned(id: Long, pinned: Boolean)

  @Query("DELETE FROM saved_places WHERE id = :id")
  suspend fun deleteById(id: Long)

  @Query("DELETE FROM saved_places")
  suspend fun deleteAll()
}

@Database(
  entities = [WeatherCacheEntity::class, SavedPlaceEntity::class],
  version = 2,
  exportSchema = false,
)
abstract class WeatherDatabase : RoomDatabase() {
  abstract fun weatherCacheDao(): WeatherCacheDao
  abstract fun savedPlaceDao(): SavedPlaceDao

  companion object {
    @Volatile private var instance: WeatherDatabase? = null

    fun getInstance(context: Context): WeatherDatabase {
      return instance
        ?: synchronized(this) {
          instance
            ?: Room.databaseBuilder(
                context.applicationContext,
                WeatherDatabase::class.java,
                "bangadin_weather_cache.db",
              )
              .fallbackToDestructiveMigration(dropAllTables = true)
              .build()
              .also { instance = it }
        }
    }
  }
}
