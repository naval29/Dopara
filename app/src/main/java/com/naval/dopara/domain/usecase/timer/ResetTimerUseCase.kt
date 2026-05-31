package com.naval.dopara.domain.usecase.timer

import com.dopara.data.repository.AppBlockingRepository
import com.dopara.data.repository.TimerRepository
import javax.inject.Inject

class ResetTimerUseCase @Inject constructor(
    private val timerRepository: TimerRepository,
    private val appBlockingRepository: AppBlockingRepository
) {
    suspend operator fun invoke() {
        timerRepository.resetTimer()
        appBlockingRepository.deactivateBlocking()
    }
}