package com.naval.dopara.domain.usecase.timer

import com.dopara.data.model.TimerState
import com.dopara.data.repository.TimerRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetTimerStateUseCase @Inject constructor(
    private val repository: TimerRepository
) {
    operator fun invoke(): Flow<TimerState> {
        return repository.getTimerState()
    }
}