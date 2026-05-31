package com.naval.dopara.receiver

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.dopara.util.common.AppLogger

/**
 * Receiver that detects package installation/uninstallation events.
 * Can be used to refresh the blocked apps list if an app is removed.
 */
class PackageChangeReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        when (intent.action) {
            Intent.ACTION_PACKAGE_REMOVED -> {
                val packageName = intent.data?.schemeSpecificPart
                AppLogger.d("Package removed: $packageName")
                // If a blocked app is uninstalled, it will simply not appear in the list
            }

            Intent.ACTION_PACKAGE_ADDED -> {
                val packageName = intent.data?.schemeSpecificPart
                AppLogger.d("Package added: $packageName")
            }

            Intent.ACTION_PACKAGE_REPLACED -> {
                val packageName = intent.data?.schemeSpecificPart
                AppLogger.d("Package replaced: $packageName")
            }
        }
    }
}