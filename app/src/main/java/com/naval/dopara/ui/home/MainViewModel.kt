package com.naval.dopara.ui.home

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dopara.data.model.BlockedApp
import com.dopara.data.model.TimerState
import com.dopara.data.repository.TimerRepository
import com.dopara.data.repository.UsageStatsRepository
import com.dopara.domain.usecase.blocking.GetBlockedAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class MainViewModel @Inject constructor(
    private val timerRepository: TimerRepository,
    private val usageStatsRepository: UsageStatsRepository,
    private val getBlockedAppsUseCase: GetBlockedAppsUseCase
) : ViewModel() {

    private val _timerState = MutableLiveData(TimerState.NotConfigured)
    val timerState: LiveData<TimerState> = _timerState

    private val _blockedApps = MutableLiveData<List<BlockedApp>>(emptyList())
    val blockedApps: LiveData<List<BlockedApp>> = _blockedApps

    private val _todayUsage = MutableLiveData("0m")
    val todayUsage: LiveData<String> = _todayUsage

    private val _todayScans = MutableLiveData("0")
    val todayScans: LiveData<String> = _todayScans

    init {
        observeTimer()
        loadBlockedApps()
        loadStats()
    }

    private fun observeTimer() {
        viewModelScope.launch {
            timerRepository.getTimerState().collect { state ->
                _timerState.postValue(state)
            }
        }
    }

    private fun loadBlockedApps() {
        viewModelScope.launch {
            getBlockedAppsUseCase().collect { apps ->
                _blockedApps.postValue(apps)
            }
        }
    }

    private fun loadStats() {
        viewModelScope.launch {
            val totalMs = usageStatsRepository.getTodayTotalDuration()
            val minutes = TimeUnit.MILLISECONDS.toMinutes(totalMs)
            _todayUsage.postValue("${minutes}m")

            val (verified, failed) = usageStatsRepository.getTodayScanCounts()
            _todayScans.postValue("${verified + failed}")
        }
    }

    fun togglePauseResume() {
        viewModelScope.launch {
            val state = _timerState.value ?: return@launch
            if (state.isExpired) {
                timerRepository.resetTimer()
            } else if (state.isPaused) {
                timerRepository.resumeTimer()
            } else {
                timerRepository.pauseTimer()
            }
        }
    }
}