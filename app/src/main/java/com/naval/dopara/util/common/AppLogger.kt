package com.naval.dopara.util.common

import timber.log.Timber

/**
 * Logger wrapper using Timber for consistent logging across the app.
 * All logging is kept on the default Timber tree; callers can just use Timber directly,
 * but this class provides convenience methods with auto-tagging.
 */
object AppLogger {

    fun d(message: String, tag: String = "Dopara") {
        Timber.tag(tag).d(message)
    }

    fun i(message: String, tag: String = "Dopara") {
        Timber.tag(tag).i(message)
    }

    fun w(message: String, tag: String = "Dopara") {
        Timber.tag(tag).w(message)
    }

    fun e(message: String, throwable: Throwable? = null, tag: String = "Dopara") {
        if (throwable != null) {
            Timber.tag(tag).e(throwable, message)
        } else {
            Timber.tag(tag).e(message)
        }
    }
}