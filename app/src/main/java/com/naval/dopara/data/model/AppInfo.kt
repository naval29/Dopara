package com.naval.dopara.data.model

import android.graphics.drawable.Drawable

/**
 * Domain model for installed app information displayed in selection UI.
 */
data class AppInfo(
    val packageName: String,
    val appName: String,
    val icon: Drawable? = null,
    val isSystemApp: Boolean = false,
    val category: String? = null,
    val isSelected: Boolean = false
)