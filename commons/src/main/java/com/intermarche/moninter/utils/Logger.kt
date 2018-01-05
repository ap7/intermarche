package com.intermarche.moninter.utils

import android.util.Log
import com.intermarche.moninter.commons.BuildConfig

/**
 * Logger class that will log data when debug mode is on.
 */
object Logger {

    const val DEFAULT_TAG = "INTERMARCHE"

    inline fun v(e: Throwable? = null, tag: String = DEFAULT_TAG, message: () -> String) {
        if (BuildConfig.USE_LOGCAT) {
            if (e != null) {
                Log.v(tag, message(), e)
            } else {
                Log.v(tag, message())
            }
        }
    }

    inline fun d(e: Throwable? = null, tag: String = DEFAULT_TAG, message: () -> String) {
        if (BuildConfig.USE_LOGCAT) {
            if (e != null) {
                Log.d(tag, message(), e)
            } else {
                Log.d(tag, message())
            }
        }
    }

    inline fun i(e: Throwable? = null, tag: String = DEFAULT_TAG, message: () -> String) {
        if (BuildConfig.USE_LOGCAT) {
            if (e != null) {
                Log.i(tag, message(), e)
            } else {
                Log.i(tag, message())
            }
        }
    }

    inline fun w(e: Throwable? = null, tag: String = DEFAULT_TAG, message: () -> String) {
        if (BuildConfig.USE_LOGCAT) {
            if (e != null) {
                Log.w(tag, message(), e)
            } else {
                Log.w(tag, message())
            }
        }
    }

    inline fun e(e: Throwable? = null, tag: String = DEFAULT_TAG, message: () -> String) {
        if (BuildConfig.USE_LOGCAT) {
            if (e != null) {
                Log.e(tag, message(), e)
            } else {
                Log.e(tag, message())
            }
        }
    }

    inline fun wtf(e: Throwable? = null, tag: String = DEFAULT_TAG, message: () -> String) {
        if (BuildConfig.USE_LOGCAT) {
            if (e != null) {
                Log.wtf(tag, message(), e)
            } else {
                Log.wtf(tag, message())
            }
        }
    }

}