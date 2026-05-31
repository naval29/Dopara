package com.naval.dopara.domain.usecase.blocking

import com.dopara.data.repository.AppBlockingRepository
import javax.inject.Inject

class UnblockAppsUseCase @Inject constructor(
    private val repository: AppBlockingRepository
) {
    suspend operator fun invoke() {
        repository.deactivateBlocking()
    }
}