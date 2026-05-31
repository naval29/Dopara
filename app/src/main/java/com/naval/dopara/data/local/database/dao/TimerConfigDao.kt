package com.naval.dopara.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.dopara.data.local.database.entities.TimerConfigEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface TimerConfigDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTimerConfig(config: TimerConfigEntity)

    @Update
    suspend fun updateTimerConfig(config: TimerConfigEntity)

    @Query("SELECT * FROM timer_config WHERE id = 1")
    fun getTimerConfig(): Flow<TimerConfigEntity?>

    @Query("SELECT * FROM timer_config WHERE id = 1")
    suspend fun getTimerConfigOnce(): TimerConfigEntity?

    @Query("UPDATE timer_config SET elapsed_time_millis = :elapsed WHERE id = 1")
    suspend fun updateElapsedTime(elapsed: Long)

    @Query("UPDATE timer_config SET is_paused = :isPaused WHERE id = 1")
    suspend fun updatePausedState(isPaused: Boolean)

    @Query("UPDATE timer_config SET elapsed_time_millis = 0, last_reset_time = :resetTime WHERE id = 1")
    suspend fun resetTimer(resetTime: Long = System.currentTimeMillis())

    @Query("UPDATE timer_config SET daily_limit_millis = :newLimit WHERE id = 1")
    suspend fun updateDailyLimit(newLimit: Long)

    @Query("DELETE FROM timer_config")
    suspend fun deleteAll()
}