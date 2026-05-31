package com.naval.dopara.util.common

import android.content.Context

/**
 * Utility class for accessing Android resources.
 */
object ResourceUtil {

    /**
     * Returns a string resource by name (useful for dynamic lookups).
     */
    fun getStringByName(context: Context, name: String): String {
        val resId = context.resources.getIdentifier(name, "string", context.packageName)
        return if (resId != 0) context.getString(resId) else name
    }

    /**
     * Returns a color resource value.
     */
    fun getColorById(context: Context, resId: Int): Int {
        return context.getColor(resId)
    }

    /**
     * Converts dp to pixels.
     */
    fun dpToPx(context: Context, dp: Float): Int {
        val density = context.resources.displayMetrics.density
        return (dp * density + 0.5f).toInt()
    }

    /**
     * Converts pixels to dp.
     */
    fun pxToDp(context: Context, px: Float): Float {
        val density = context.resources.displayMetrics.density
        return px / density
    }
}