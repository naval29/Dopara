package com.naval.dopara.data.local.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for storing timer configuration (single row).
 */
@Entity(tableName = "timer_config")
data class TimerConfigEntity(
    @PrimaryKey
    val id: Int = 1, // Single row — always id=1

    @ColumnInfo(name = "daily_limit_millis")
    val dailyLimitMillis: Long,

    @ColumnInfo(name = "elapsed_time_millis")
    val elapsedTimeMillis: Long = 0L,

    @ColumnInfo(name = "is_paused")
    val isPaused: Boolean = false,

    @ColumnInfo(name = "timer_start_time")
    val timerStartTime: Long? = null,

    @ColumnInfo(name = "last_reset_time")
    val lastResetTime: Long = System.currentTimeMillis(),

    @ColumnInfo(name = "auto_reset_hour")
    val autoResetHour: Int = 0 // Midnight (hour of day, 0-23)
)