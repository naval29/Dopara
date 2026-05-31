package com.naval.dopara.data.model

/**
 * Domain model for a blocked app.
 */
data class BlockedApp(
    val packageName: String,
    val appName: String,
    val iconBytes: ByteArray? = null,
    val isBlocked: Boolean = false,
    val category: String? = null,
    val addedAt: Long = System.currentTimeMillis()
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is BlockedApp) return false
        if (packageName != other.packageName) return false
        return true
    }

    override fun hashCode(): Int {
        return packageName.hashCode()
    }
}