package com.naval.dopara.data.repository

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import com.dopara.data.local.database.dao.BlockedAppDao
import com.dopara.data.local.database.entities.BlockedAppEntity
import com.dopara.data.model.AppInfo
import com.dopara.data.model.BlockedApp
import com.dopara.util.common.AppLogger
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for managing blocked apps and app listing.
 */
@Singleton
class AppBlockingRepository @Inject constructor(
    private val blockedAppDao: BlockedAppDao,
    private val timerRepository: TimerRepository,
    @ApplicationContext private val context: Context
) {

    private val packageManager: PackageManager
        get() = context.packageManager

    /**
     * Returns all installed (non-system) apps.
     */
    suspend fun getInstalledApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        try {
            packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
                .filter { !isSystemApp(it) }
                .filter { it.packageName != context.packageName } // Exclude Dopara itself
                .map { appInfo ->
                    AppInfo(
                        packageName = appInfo.packageName,
                        appName = packageManager.getApplicationLabel(appInfo).toString(),
                        icon = packageManager.getApplicationIcon(appInfo),
                        isSystemApp = false
                    )
                }
                .sortedBy { it.appName.lowercase() }
        } catch (e: Exception) {
            AppLogger.e("Failed to get installed apps", e)
            emptyList()
        }
    }

    /**
     * Returns only system apps (for filtering purposes).
     */
    suspend fun getSystemApps(): List<AppInfo> = withContext(Dispatchers.IO) {
        try {
            packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
                .filter { isSystemApp(it) }
                .map { appInfo ->
                    AppInfo(
                        packageName = appInfo.packageName,
                        appName = packageManager.getApplicationLabel(appInfo).toString(),
                        icon = packageManager.getApplicationIcon(appInfo),
                        isSystemApp = true
                    )
                }
                .sortedBy { it.appName.lowercase() }
        } catch (e: Exception) {
            AppLogger.e("Failed to get system apps", e)
            emptyList()
        }
    }

    /**
     * Saves the list of apps selected to be blocked.
     */
    suspend fun saveBlockedApps(apps: List<AppInfo>) {
        val entities = apps.map { app ->
            val existingIcon = blockedAppDao.getAppByPackage(app.packageName)?.iconBytes
            BlockedAppEntity(
                packageName = app.packageName,
                appName = app.appName,
                iconBytes = existingIcon, // Preserve existing icon data
                isBlocked = false,
                category = app.category
            )
        }
        blockedAppDao.insertApps(entities)
        AppLogger.d("Saved ${entities.size} blocked apps")
    }

    /**
     * Checks whether a specific app should be blocked based on timer state and block list.
     */
    suspend fun shouldBlockApp(packageName: String): Boolean {
        // Check emergency unlock
        val isTimerExpired = timerRepository.isTimerExpired()
        val isAppInBlockList = blockedAppDao.isAppInList(packageName)

        AppLogger.d("shouldBlockApp($packageName): timerExpired=$isTimerExpired, inBlockList=$isAppInBlockList")
        return isTimerExpired && isAppInBlockList
    }

    /**
     * Returns all blocked apps as a Flow.
     */
    fun getBlockedApps(): Flow<List<BlockedApp>> {
        return blockedAppDao.getAllBlockedApps().map { entities ->
            entities.map { entity ->
                BlockedApp(
                    packageName = entity.packageName,
                    appName = entity.appName,
                    iconBytes = entity.iconBytes,
                    isBlocked = entity.isBlocked,
                    category = entity.category,
                    addedAt = entity.addedAt
                )
            }
        }
    }

    /**
     * Activates blocking for all apps in the block list.
     */
    suspend fun activateBlocking() {
        blockedAppDao.updateAllAppsBlockedState(true)
        AppLogger.d("Blocking activated for all apps")
    }

    /**
     * Deactivates blocking for all apps.
     */
    suspend fun deactivateBlocking() {
        blockedAppDao.updateAllAppsBlockedState(false)
        AppLogger.d("Blocking deactivated for all apps")
    }

    /**
     * Returns true if the given app info corresponds to a system app.
     */
    private fun isSystemApp(appInfo: ApplicationInfo): Boolean {
        return (appInfo.flags and ApplicationInfo.FLAG_SYSTEM) != 0
    }
}