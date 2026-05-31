package com.naval.dopara.ui.overtime

import android.graphics.drawable.Drawable
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dopara.data.local.preferences.PreferencesManager
import com.dopara.util.common.BiometricUtil
import com.dopara.util.common.Constants
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit
import javax.inject.Inject

@HiltViewModel
class OvertimeViewModel @Inject constructor(
    private val preferencesManager: PreferencesManager
) : ViewModel() {

    private val _blockedAppName = MutableLiveData("")
    val blockedAppName: LiveData<String> = _blockedAppName

    private val _blockedAppIcon = MutableLiveData<Drawable?>(null)
    val blockedAppIcon: LiveData<Drawable?> = _blockedAppIcon

    /**
     * Loads information about the blocked app being launched.
     */
    fun loadBlockedAppInfo(packageName: String) {
        // In a full implementation, we'd load from PackageManager.
        // For now, display the package name.
        _blockedAppName.value = packageName.substringAfterLast(".")
    }

    /**
     * Performs emergency unlock — grants 15 minutes of unblocked access.
     */
    fun performEmergencyUnlock() {
        val unlockUntil = System.currentTimeMillis() +
                TimeUnit.MINUTES.toMillis(Constants.EMERGENCY_UNLOCK_DURATION_MINUTES)
        preferencesManager.emergencyUnlockUntil = unlockUntil
    }
}