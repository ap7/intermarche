package com.intermarche.moninter.tools.log

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.intermarche.moninter.BuildConfig
import timber.log.Timber

class CrashlyticsExceptionReporter : ExceptionReporter {

    companion object {
        fun reportNotFatalException(throwable: Throwable, errorTag: String) {
            if (BuildConfig.DEBUG && BuildConfig.BUILD_TYPE !in arrayOf("rc", "ct")) {
                Timber.wtf(throwable, "Unexpected error will be sent to Crashlytics")
            } else {
                FirebaseCrashlytics.getInstance().recordException(Exception(errorTag, throwable))
            }
        }
    }

    override fun reportError(error: String) {
        if (BuildConfig.DEBUG && BuildConfig.BUILD_TYPE !in arrayOf("rc", "ct")) {
            Timber.wtf(error)
        } else {
            FirebaseCrashlytics.getInstance().log(error)
        }
    }

    override fun reportException(throwable: Throwable) {
        if (BuildConfig.DEBUG && BuildConfig.BUILD_TYPE !in arrayOf("rc", "ct")) {
            Timber.wtf(throwable, "Unexpected error will be sent to Crashlytics")
        } else {
            FirebaseCrashlytics.getInstance().recordException(throwable)
        }
    }

}
