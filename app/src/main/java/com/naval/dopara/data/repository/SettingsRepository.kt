package com.naval.dopara.data.repository

import com.dopara.data.local.database.dao.BlockedAppDao
import com.dopara.data.local.database.dao.TimerConfigDao
import com.dopara.data.local.database.entities.TimerConfigEntity
import com.dopara.data.local.preferences.PreferencesManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for app-level settings.
 */
@Singleton
class SettingsRepository @Inject constructor(
    private val timerConfigDao: TimerConfigDao,
    private val blockedAppDao: BlockedAppDao,
    private val preferencesManager: PreferencesManager
) {

    /**
     * Returns the current timer configuration as a Flow.
     */
    fun getTimerConfig(): Flow<TimerConfigEntity?> {
        return timerConfigDao.getTimerConfig()
    }

    /**
     * Returns the timer config once (non-Flow).
     */
    suspend fun getTimerConfigOnce(): TimerConfigEntity? {
        return timerConfigDao.getTimerConfigOnce()
    }

    /**
     * Saves the daily timer limit.
     */
    suspend fun setDailyLimit(dailyLimitMillis: Long) {
        val existing = timerConfigDao.getTimerConfigOnce()
        if (existing != null) {
            timerConfigDao.updateDailyLimit(dailyLimitMillis)
        } else {
            timerConfigDao.insertTimerConfig(
                TimerConfigEntity(
                    id = 1,
                    dailyLimitMillis = dailyLimitMillis
                )
            )
        }
    }

    /**
     * Returns the blocked app count.
     */
    suspend fun getBlockedAppCount(): Int {
        return blockedAppDao.getAllBlockedAppsOnce().size
    }

    /**
     * Returns true if all setup steps are completed.
     */
    fun isSetupCompleted(): Boolean {
        return preferencesManager.isSetupCompleted
    }

    /**
     * Marks setup as completed.
     */
    fun setSetupCompleted() {
        preferencesManager.isSetupCompleted = true
    }

    /**
     * Returns the last completed setup step index.
     */
    fun getLastSetupStep(): Int {
        return preferencesManager.lastSetupStep
    }

    /**
     * Saves the last completed setup step.
     */
    fun setLastSetupStep(step: Int) {
        preferencesManager.lastSetupStep = step
    }

    /**
     * Resets all app data — blocks, timer config, face data, and preferences.
     */
    suspend fun resetAllData() {
        timerConfigDao.deleteAll()
        blockedAppDao.deleteAllApps()
        preferencesManager.clearAll()
    }
}