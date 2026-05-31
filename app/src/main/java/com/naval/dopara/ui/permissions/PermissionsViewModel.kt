package com.naval.dopara.ui.permissions

import android.Manifest
import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.dopara.util.permission.PermissionChecker
import com.dopara.util.permission.PermissionManager
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class PermissionsViewModel @Inject constructor() : ViewModel() {

    private val _permissions = MutableLiveData<List<PermissionItem>>()
    val permissions: LiveData<List<PermissionItem>> = _permissions

    init {
        _permissions.value = getPermissionsList()
    }

    fun getPermissionsList(): List<PermissionItem> = listOf(
        PermissionItem(
            key = "camera",
            name = "Camera",
            description = "Needed to scan your face for screen time enforcement",
            isSpecialPermission = false
        ),
        PermissionItem(
            key = "accessibility",
            name = "Accessibility Service",
            description = "Needed to detect when blocked apps are launched",
            isSpecialPermission = true
        ),
        PermissionItem(
            key = "usage",
            name = "Usage Access",
            description = "Needed to monitor your app usage patterns",
            isSpecialPermission = true
        ),
        PermissionItem(
            key = "overlay",
            name = "Display Over Other Apps",
            description = "Needed to show the overtime blocking overlay",
            isSpecialPermission = true
        )
    )

    fun refreshPermissions() {
        _permissions.value = _permissions.value?.map { item ->
            item.copy(isGranted = checkPermission(item))
        }
    }

    fun areAllPermissionsGranted(): Boolean {
        return _permissions.value?.all { it.isGranted } ?: false
    }

    fun requestPermission(context: Context, item: PermissionItem) {
        when (item.key) {
            "camera" -> {
                // Camera is handled by standard ActivityResultContracts in Activities
            }
            "accessibility" -> {
                PermissionChecker.openAccessibilitySettings(context)
            }
            "usage" -> {
                PermissionChecker.openUsageAccessSettings(context)
            }
            "overlay" -> {
                PermissionChecker.openOverlaySettings(context)
            }
        }
    }

    private fun checkPermission(item: PermissionItem, context: Context? = null): Boolean {
        // For checking without context (after refresh), we need a context reference
        // This will be refreshed in onResume of the activity
        return item.isGranted
    }
}