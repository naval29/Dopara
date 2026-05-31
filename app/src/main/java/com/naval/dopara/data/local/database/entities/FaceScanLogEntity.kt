package com.naval.dopara.data.local.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for logging individual face scan results.
 */
@Entity(tableName = "face_scan_logs")
data class FaceScanLogEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "scan_time")
    val scanTime: Long,

    @ColumnInfo(name = "is_verified")
    val isVerified: Boolean,

    @ColumnInfo(name = "confidence_score")
    val confidenceScore: Float,

    @ColumnInfo(name = "scan_type")
    val scanType: String, // "INITIAL", "PERIODIC", "MANUAL"

    @ColumnInfo(name = "session_id")
    val sessionId: Long
)