package com.naval.dopara.util.permission

import android.Manifest
import android.app.AppOpsManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Process
import android.provider.Settings
import android.net.Uri
import androidx.core.content.ContextCompat

/**
 * Manages all permission requests and checks for the Dopara app.
 */
object PermissionManager {

    /**
     * All runtime permissions required by the app.
     */
    val requiredPermissions: List<String>
        get() {
            val perms = mutableListOf(
                Manifest.permission.CAMERA,
                Manifest.permission.POST_NOTIFICATIONS
            )
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                perms.add(Manifest.permission.POST_NOTIFICATIONS)
            }
            return perms
        }

    /**
     * Checks if a standard runtime permission is granted.
     */
    fun isPermissionGranted(context: Context, permission: String): Boolean {
        return ContextCompat.checkSelfPermission(context, permission) ==
                PackageManager.PERMISSION_GRANTED
    }

    /**
     * Checks if all required runtime permissions are granted.
     */
    fun areAllPermissionsGranted(context: Context): Boolean {
        return requiredPermissions.all { isPermissionGranted(context, it) }
    }

    /**
     * Opens system settings for the app so the user can grant permissions manually.
     */
    fun openAppSettings(context: Context) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", context.packageName, null)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    /**
     * Returns a human-readable label for a given permission.
     */
    fun getPermissionLabel(permission: String): String {
        return when (permission) {
            Manifest.permission.CAMERA -> "Camera"
            Manifest.permission.POST_NOTIFICATIONS -> "Notifications"
            else -> permission.substringAfterLast(".")
        }
    }

    /**
     * Returns a human-readable description for a given permission.
     */
    fun getPermissionDescription(permission: String): String {
        return when (permission) {
            Manifest.permission.CAMERA ->
                "Needed to scan your face for screen time enforcement"
            Manifest.permission.POST_NOTIFICATIONS ->
                "Needed to show timer and alert notifications"
            else -> "Required for app functionality"
        }
    }
}