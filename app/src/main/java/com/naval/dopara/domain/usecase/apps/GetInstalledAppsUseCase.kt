package com.naval.dopara.domain.usecase.apps

import com.dopara.data.model.AppInfo
import com.dopara.data.repository.AppBlockingRepository
import javax.inject.Inject

class GetInstalledAppsUseCase @Inject constructor(
    private val repository: AppBlockingRepository,
    private val filterSystemAppsUseCase: FilterSystemAppsUseCase
) {
    suspend operator fun invoke(includeSystemApps: Boolean = false): List<AppInfo> {
        return if (includeSystemApps) {
            repository.getInstalledApps() + repository.getSystemApps()
        } else {
            filterSystemAppsUseCase(repository.getInstalledApps())
        }
    }
}