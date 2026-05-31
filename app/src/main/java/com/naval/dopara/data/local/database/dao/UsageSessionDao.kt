package com.naval.dopara.data.local.database.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.dopara.data.local.database.entities.UsageSessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageSessionDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSession(session: UsageSessionEntity): Long

    @Query("SELECT * FROM usage_sessions WHERE session_end IS NULL LIMIT 1")
    suspend fun getCurrentSession(): UsageSessionEntity?

    @Query("UPDATE usage_sessions SET session_end = :endTime, duration_millis = :endTime - session_start WHERE id = :sessionId")
    suspend fun endSession(sessionId: Long, endTime: Long = System.currentTimeMillis())

    @Query("UPDATE usage_sessions SET session_end = :endTime WHERE session_end IS NULL")
    suspend fun endCurrentSession(endTime: Long = System.currentTimeMillis())

    @Query("SELECT * FROM usage_sessions WHERE date = :date ORDER BY session_start DESC")
    fun getSessionsByDate(date: String): Flow<List<UsageSessionEntity>>

    @Query("SELECT * FROM usage_sessions ORDER BY session_start DESC LIMIT :limit")
    fun getRecentSessions(limit: Int = 50): Flow<List<UsageSessionEntity>>

    @Query("SELECT SUM(duration_millis) FROM usage_sessions WHERE date = :date")
    suspend fun getTotalDurationForDate(date: String): Long

    @Query("SELECT date, SUM(duration_millis) as total FROM usage_sessions GROUP BY date ORDER BY date DESC LIMIT :days")
    fun getDailyTotals(days: Int = 7): Flow<List<DailyTotal>>

    @Query("SELECT COUNT(*) FROM usage_sessions WHERE date = :date")
    suspend fun getSessionCountForDate(date: String): Int

    @Query("UPDATE usage_sessions SET face_scans_count = face_scans_count + 1 WHERE id = :sessionId")
    suspend fun incrementFaceScansCount(sessionId: Long)

    @Query("UPDATE usage_sessions SET failed_scans_count = failed_scans_count + 1 WHERE id = :sessionId")
    suspend fun incrementFailedScansCount(sessionId: Long)
}

/**
 * Data class for aggregated daily totals query.
 */
data class DailyTotal(
    val date: String,
    val total: Long
)