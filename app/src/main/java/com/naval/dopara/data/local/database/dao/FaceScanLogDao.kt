package com.naval.dopara.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dopara.data.local.database.entities.FaceScanLogEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface FaceScanLogDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLog(log: FaceScanLogEntity): Long

    @Query("SELECT * FROM face_scan_logs WHERE session_id = :sessionId ORDER BY scan_time DESC")
    fun getLogsBySessionId(sessionId: Long): Flow<List<FaceScanLogEntity>>

    @Query("SELECT COUNT(*) FROM face_scan_logs WHERE scan_time > :sinceTime AND is_verified = 1")
    suspend fun getVerifiedScanCountSince(sinceTime: Long): Int

    @Query("SELECT COUNT(*) FROM face_scan_logs WHERE scan_time > :sinceTime AND is_verified = 0")
    suspend fun getFailedScanCountSince(sinceTime: Long): Int

    @Query("SELECT COUNT(*) FROM face_scan_logs WHERE scan_time > :sinceTime")
    suspend fun getTotalScanCountSince(sinceTime: Long): Int

    @Query("DELETE FROM face_scan_logs WHERE scan_time < :beforeTime")
    suspend fun deleteOldLogs(beforeTime: Long)

    @Query("DELETE FROM face_scan_logs")
    suspend fun deleteAll()
}