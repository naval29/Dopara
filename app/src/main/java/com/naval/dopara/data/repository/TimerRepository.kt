package com.naval.dopara.data.repository

import com.dopara.data.local.database.dao.TimerConfigDao
import com.dopara.data.local.database.dao.UsageSessionDao
import com.dopara.data.local.database.entities.TimerConfigEntity
import com.dopara.data.local.database.entities.UsageSessionEntity
import com.dopara.data.local.preferences.PreferencesManager
import com.dopara.data.model.TimerState
import com.dopara.util.common.AppLogger
import com.dopara.util.common.DateTimeUtil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for timer management operations.
 * Centralizes all timer state, elapsed time tracking, and session management.
 */
@Singleton
class TimerRepository @Inject constructor(
    private val timerConfigDao: TimerConfigDao,
    private val usageSessionDao: UsageSessionDao,
    private val preferencesManager: PreferencesManager
) {

    /**
     * Returns the current timer state as a Flow for reactive UI updates.
     */
    fun getTimerState(): Flow<TimerState> = timerConfigDao.getTimerConfig()
        .map { config ->
            config?.let {
                val remaining = (it.dailyLimitMillis - it.elapsedTimeMillis).coerceAtLeast(0)
                TimerState(
                    totalTimeMillis = it.dailyLimitMillis,
                    elapsedTimeMillis = it.elapsedTimeMillis,
                    remainingTimeMillis = remaining,
                    isPaused = it.isPaused,
                    isExpired = remaining <= 0
                )
            } ?: TimerState.NotConfigured
        }

    /**
     * Starts the timer by creating or resuming the timer config and a new session.
     */
    suspend fun startTimer() {
        val config = timerConfigDao.getTimerConfigOnce()
        if (config == null) {
            AppLogger.w("No timer config found. Create one first.")
            return
        }

        val updatedConfig = config.copy(
            timerStartTime = System.currentTimeMillis(),
            isPaused = false
        )
        timerConfigDao.updateTimerConfig(updatedConfig)

        // Create a new usage session
        val session = UsageSessionEntity(
            sessionStart = System.currentTimeMillis(),
            date = DateTimeUtil.getCurrentDateString()
        )
        usageSessionDao.insertSession(session)

        AppLogger.d("Timer started")
    }

    /**
     * Updates the elapsed time by adding the specified milliseconds.
     * Called every second by the TimerForegroundService.
     */
    suspend fun updateElapsedTime(additionalMillis: Long) {
        val config = timerConfigDao.getTimerConfigOnce() ?: return
        val newElapsed = config.elapsedTimeMillis + additionalMillis
        timerConfigDao.updateElapsedTime(newElapsed)
    }

    /**
     * Pauses the timer.
     */
    suspend fun pauseTimer() {
        timerConfigDao.updatePausedState(true)
        AppLogger.d("Timer paused")
    }

    /**
     * Resumes the timer.
     */
    suspend fun resumeTimer() {
        timerConfigDao.updatePausedState(false)
        AppLogger.d("Timer resumed")
    }

    /**
     * Resets the timer (called at midnight or manually).
     */
    suspend fun resetTimer() {
        timerConfigDao.resetTimer()
        // End any active session
        usageSessionDao.endCurrentSession()
        AppLogger.d("Timer reset")
    }

    /**
     * Checks if the timer has expired.
     */
    suspend fun isTimerExpired(): Boolean {
        val config = timerConfigDao.getTimerConfigOnce() ?: return false
        return config.elapsedTimeMillis >= config.dailyLimitMillis
    }

    /**
     * Returns the remaining time in milliseconds.
     */
    suspend fun getRemainingTimeMillis(): Long {
        val config = timerConfigDao.getTimerConfigOnce() ?: return 0L
        return (config.dailyLimitMillis - config.elapsedTimeMillis).coerceAtLeast(0L)
    }

    /**
     * Creates or updates the timer configuration.
     */
    suspend fun saveTimerConfig(dailyLimitMillis: Long) {
        val existing = timerConfigDao.getTimerConfigOnce()
        val config = if (existing != null) {
            existing.copy(dailyLimitMillis = dailyLimitMillis)
        } else {
            TimerConfigEntity(
                id = 1,
                dailyLimitMillis = dailyLimitMillis
            )
        }
        timerConfigDao.insertTimerConfig(config)
        AppLogger.d("Timer config saved: limit=$dailyLimitMillis ms")
    }

    /**
     * Updates the daily limit.
     */
    suspend fun updateDailyLimit(newLimitMillis: Long) {
        timerConfigDao.updateDailyLimit(newLimitMillis)
        AppLogger.d("Daily limit updated: $newLimitMillis ms")
    }
}