package com.naval.dopara.service.blocking

import android.content.Context
import android.content.Intent
import com.dopara.data.repository.AppBlockingRepository
import com.dopara.ui.overtime.OvertimeActivity
import com.dopara.util.common.AppLogger
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Coordinates the app blocking flow:
 * 1. Timer expires
 * 2. Activate blocking in repository
 * 3. Show overtime overlay for blocked apps
 */
@Singleton
class AppBlockingCoordinator @Inject constructor(
    private val appBlockingRepository: AppBlockingRepository,
    @ApplicationContext private val context: Context
) {

    /**
     * Activates blocking and launches the overtime overlay for a specific app.
     */
    suspend fun blockApp(packageName: String) {
        AppLogger.d("AppBlockingCoordinator: blocking $packageName")

        // Launch overtime overlay
        val intent = Intent(context, OvertimeActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP)
            putExtra("blocked_package", packageName)
        }
        context.startActivity(intent)
    }

    /**
     * Activates blocking for all selected apps (called when timer expires).
     */
    suspend fun activateAllBlocking() {
        appBlockingRepository.activateBlocking()
        AppLogger.d("All app blocking activated")
    }

    /**
     * Deactivates all app blocking (called on timer reset/midnight).
     */
    suspend fun deactivateAllBlocking() {
        appBlockingRepository.deactivateBlocking()
        AppLogger.d("All app blocking deactivated")
    }
}