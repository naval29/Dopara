package com.naval.dopara.ui.appselection

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dopara.data.model.AppInfo
import com.dopara.domain.usecase.apps.GetInstalledAppsUseCase
import com.dopara.domain.usecase.apps.SaveSelectedAppsUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class AppSelectionViewModel @Inject constructor(
    private val getInstalledAppsUseCase: GetInstalledAppsUseCase,
    private val saveSelectedAppsUseCase: SaveSelectedAppsUseCase
) : ViewModel() {

    private val _apps = MutableLiveData<List<AppInfo>>()
    val apps: LiveData<List<AppInfo>> = _apps

    private val _selectedCount = MutableLiveData(0)
    val selectedCount: LiveData<Int> = _selectedCount

    private val allApps = mutableListOf<AppInfo>()

    fun loadInstalledApps() {
        viewModelScope.launch {
            allApps.clear()
            allApps.addAll(getInstalledAppsUseCase())
            _apps.value = allApps.toList()
        }
    }

    fun toggleAppSelection(app: AppInfo) {
        val index = allApps.indexOfFirst { it.packageName == app.packageName }
        if (index >= 0) {
            val updated = allApps[index].copy(isSelected = !allApps[index].isSelected)
            allApps[index] = updated
            _apps.value = allApps.toList()
            _selectedCount.value = allApps.count { it.isSelected }
        }
    }

    fun saveSelectedApps() {
        viewModelScope.launch {
            val selected = allApps.filter { it.isSelected }
            saveSelectedAppsUseCase(selected)
        }
    }
}