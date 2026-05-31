package com.naval.dopara.ui.splash

import androidx.lifecycle.ViewModel
import com.dopara.data.local.preferences.PreferencesManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SplashViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    fun isSetupCompleted(): Boolean = preferencesManager.isSetupCompleted

    fun getLastSetupStep(): Int = preferencesManager.lastSetupStep
}