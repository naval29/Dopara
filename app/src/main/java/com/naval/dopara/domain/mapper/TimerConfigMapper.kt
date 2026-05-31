package com.naval.dopara.domain.mapper

import com.dopara.data.local.database.entities.TimerConfigEntity
import com.dopara.data.model.TimerConfig

object TimerConfigMapper {

    fun toDomain(entity: TimerConfigEntity): TimerConfig {
        return TimerConfig(
            id = entity.id,
            dailyLimitMillis = entity.dailyLimitMillis,
            elapsedTimeMillis = entity.elapsedTimeMillis,
            isPaused = entity.isPaused,
            timerStartTime = entity.timerStartTime,
            lastResetTime = entity.lastResetTime,
            autoResetHour = entity.autoResetHour
        )
    }

    fun toEntity(domain: TimerConfig): TimerConfigEntity {
        return TimerConfigEntity(
            id = domain.id,
            dailyLimitMillis = domain.dailyLimitMillis,
            elapsedTimeMillis = domain.elapsedTimeMillis,
            isPaused = domain.isPaused,
            timerStartTime = domain.timerStartTime,
            lastResetTime = domain.lastResetTime,
            autoResetHour = domain.autoResetHour
        )
    }
}