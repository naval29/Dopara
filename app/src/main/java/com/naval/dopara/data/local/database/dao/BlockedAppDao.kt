package com.naval.dopara.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dopara.data.local.database.entities.BlockedAppEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface BlockedAppDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApp(entity: BlockedAppEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertApps(entities: List<BlockedAppEntity>)

    @Query("SELECT * FROM blocked_apps ORDER BY app_name ASC")
    fun getAllBlockedApps(): Flow<List<BlockedAppEntity>>

    @Query("SELECT * FROM blocked_apps ORDER BY app_name ASC")
    suspend fun getAllBlockedAppsOnce(): List<BlockedAppEntity>

    @Query("SELECT * FROM blocked_apps WHERE packageName = :packageName LIMIT 1")
    suspend fun getAppByPackage(packageName: String): BlockedAppEntity?

    @Query("SELECT EXISTS(SELECT 1 FROM blocked_apps WHERE packageName = :packageName)")
    suspend fun isAppInList(packageName: String): Boolean

    @Query("UPDATE blocked_apps SET is_blocked = :isBlocked")
    suspend fun updateAllAppsBlockedState(isBlocked: Boolean)

    @Query("UPDATE blocked_apps SET is_blocked = :isBlocked WHERE packageName = :packageName")
    suspend fun updateAppBlockedState(packageName: String, isBlocked: Boolean)

    @Query("DELETE FROM blocked_apps WHERE packageName = :packageName")
    suspend fun deleteApp(packageName: String)

    @Query("DELETE FROM blocked_apps")
    suspend fun deleteAllApps()
}