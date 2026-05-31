package com.naval.dopara.domain.mapper

import com.dopara.data.local.database.entities.BlockedAppEntity
import com.dopara.data.model.BlockedApp

object BlockedAppMapper {

    fun toDomain(entity: BlockedAppEntity): BlockedApp {
        return BlockedApp(
            packageName = entity.packageName,
            appName = entity.appName,
            iconBytes = entity.iconBytes,
            isBlocked = entity.isBlocked,
            category = entity.category,
            addedAt = entity.addedAt
        )
    }

    fun toEntity(domain: BlockedApp): BlockedAppEntity {
        return BlockedAppEntity(
            packageName = domain.packageName,
            appName = domain.appName,
            iconBytes = domain.iconBytes,
            isBlocked = domain.isBlocked,
            category = domain.category,
            addedAt = domain.addedAt
        )
    }
}