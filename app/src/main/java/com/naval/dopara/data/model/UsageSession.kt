package com.naval.dopara.data.model

/**
 * Domain model representing a single usage session.
 */
data class UsageSession(
    val id: Long = 0,
    val sessionStart: Long,
    val sessionEnd: Long? = null,
    val durationMillis: Long = 0L,
    val faceScansCount: Int = 0,
    val failedScansCount: Int = 0,
    val date: String // Format: "yyyy-MM-dd"
) {
    /**
     * Returns true if this session is still active (no end time).
     */
    val isActive: Boolean
        get() = sessionEnd == null
}