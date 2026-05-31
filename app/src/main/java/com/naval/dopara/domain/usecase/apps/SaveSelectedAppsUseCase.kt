package com.naval.dopara.domain.usecase.apps

import com.dopara.data.model.AppInfo
import com.dopara.data.repository.AppBlockingRepository
import javax.inject.Inject

class SaveSelectedAppsUseCase @Inject constructor(
    private val repository: AppBlockingRepository
) {
    suspend operator fun invoke(apps: List<AppInfo>) {
        repository.saveBlockedApps(apps)
    }
}