package com.naval.dopara.ui.timersetup

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dopara.data.repository.TimerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class TimerSetupViewModel @Inject constructor(
    private val timerRepository: TimerRepository
) : ViewModel() {

    private var selectedMinutes: Int = 60 // Default: 1 hour

    fun setSelectedMinutes(minutes: Int) {
        selectedMinutes = minutes
    }

    fun getSelectedMinutes(): Int = selectedMinutes

    fun saveTimerLimit(minutes: Int) {
        viewModelScope.launch {
            val millis = TimeUnit.MINUTES.toMillis(minutes.toLong())
            timerRepository.saveTimerConfig(millis)
        }
    }
}