package com.naval.dopara.domain.usecase.apps

import com.dopara.data.model.AppInfo

class FilterSystemAppsUseCase {
    operator fun invoke(apps: List<AppInfo>): List<AppInfo> {
        return apps.filter { !it.isSystemApp }
    }
}