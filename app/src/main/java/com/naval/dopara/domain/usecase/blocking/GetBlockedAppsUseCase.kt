package com.naval.dopara.domain.usecase.blocking

import com.dopara.data.model.BlockedApp
import com.dopara.data.repository.AppBlockingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetBlockedAppsUseCase @Inject constructor(
    private val repository: AppBlockingRepository
) {
    operator fun invoke(): Flow<List<BlockedApp>> {
        return repository.getBlockedApps()
    }
}