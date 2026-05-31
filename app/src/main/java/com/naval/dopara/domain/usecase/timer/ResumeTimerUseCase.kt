package com.naval.dopara.domain.usecase.timer

import com.dopara.data.repository.TimerRepository
import javax.inject.Inject

class ResumeTimerUseCase @Inject constructor(
    private val repository: TimerRepository
) {
    suspend operator fun invoke() {
        repository.resumeTimer()
    }
}