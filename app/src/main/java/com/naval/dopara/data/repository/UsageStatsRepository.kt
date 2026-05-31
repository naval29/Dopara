package com.naval.dopara.data.repository

import com.dopara.data.local.database.dao.FaceScanLogDao
import com.dopara.data.local.database.dao.UsageSessionDao
import com.dopara.data.local.database.dao.DailyTotal
import com.dopara.data.local.database.entities.FaceScanLogEntity
import com.dopara.data.local.database.entities.UsageSessionEntity
import com.dopara.data.model.UsageSession
import com.dopara.util.common.DateTimeUtil
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repository for usage statistics and session tracking.
 */
@Singleton
class UsageStatsRepository @Inject constructor(
    private val usageSessionDao: UsageSessionDao,
    private val faceScanLogDao: FaceScanLogDao
) {

    /**
     * Returns all sessions for today.
     */
    fun getTodaySessions(): Flow<List<UsageSession>> {
        val today = DateTimeUtil.getCurrentDateString()
        return usageSessionDao.getSessionsByDate(today).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    /**
     * Returns recent sessions.
     */
    fun getRecentSessions(limit: Int = 50): Flow<List<UsageSession>> {
        return usageSessionDao.getRecentSessions(limit).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    /**
     * Returns the total screen time for today in milliseconds.
     */
    suspend fun getTodayTotalDuration(): Long {
        val today = DateTimeUtil.getCurrentDateString()
        return usageSessionDao.getTotalDurationForDate(today)
    }

    /**
     * Returns daily totals for the past N days.
     */
    fun getDailyTotals(days: Int = 7): Flow<List<DailyTotal>> {
        return usageSessionDao.getDailyTotals(days)
    }

    /**
     * Returns the current active session.
     */
    suspend fun getCurrentSession(): UsageSession? {
        return usageSessionDao.getCurrentSession()?.toDomainModel()
    }

    /**
     * Logs a face scan result.
     */
    suspend fun logFaceScan(
        isVerified: Boolean,
        confidenceScore: Float,
        scanType: String = "PERIODIC"
    ) {
        val currentSession = usageSessionDao.getCurrentSession()
        currentSession?.let { session ->
            val log = FaceScanLogEntity(
                scanTime = System.currentTimeMillis(),
                isVerified = isVerified,
                confidenceScore = confidenceScore,
                scanType = scanType,
                sessionId = session.id
            )
            faceScanLogDao.insertLog(log)

            if (isVerified) {
                usageSessionDao.incrementFaceScansCount(session.id)
            } else {
                usageSessionDao.incrementFailedScansCount(session.id)
            }
        }
    }

    /**
     * Returns the number of face scans today.
     */
    suspend fun getTodayScanCounts(): Pair<Int, Int> {
        val todayStart = DateTimeUtil.getStartOfTodayMillis()
        val verified = faceScanLogDao.getVerifiedScanCountSince(todayStart)
        val failed = faceScanLogDao.getFailedScanCountSince(todayStart)
        return Pair(verified, failed)
    }

    /**
     * Converts an entity to a domain model.
     */
    private fun UsageSessionEntity.toDomainModel(): UsageSession {
        return UsageSession(
            id = id,
            sessionStart = sessionStart,
            sessionEnd = sessionEnd,
            durationMillis = durationMillis,
            faceScansCount = faceScansCount,
            failedScansCount = failedScansCount,
            date = date
        )
    }
}