package com.naval.dopara.data.local.database.entities

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Room entity for storing usage session records.
 */
@Entity(tableName = "usage_sessions")
data class UsageSessionEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    @ColumnInfo(name = "session_start")
    val sessionStart: Long,

    @ColumnInfo(name = "session_end")
    val sessionEnd: Long? = null,

    @ColumnInfo(name = "duration_millis")
    val durationMillis: Long = 0L,

    @ColumnInfo(name = "face_scans_count")
    val faceScansCount: Int = 0,

    @ColumnInfo(name = "failed_scans_count")
    val failedScansCount: Int = 0,

    @ColumnInfo(name = "date")
    val date: String // Format: "yyyy-MM-dd"
)