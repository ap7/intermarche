package com.intermarche.moninter.tools.log

import com.crashlytics.android.Crashlytics
import com.intermarche.moninter.BuildConfig
import timber.log.Timber

class CrashlyticsExceptionReporter : ExceptionReporter {

    companion object {
        fun reportNotFatalException(throwable: Throwable, errorTag: String) {
            if (BuildConfig.DEBUG && BuildConfig.BUILD_TYPE != "rc") {
                Timber.wtf(throwable, "Unexpected error will be sent to Crashlytics")
            } else {
                Crashlytics.logException(Exception(errorTag, throwable))
            }
        }
    }

    override fun reportError(error: String) {
        if (BuildConfig.DEBUG && BuildConfig.BUILD_TYPE != "rc") {
            Timber.wtf(error)
        } else {
            Crashlytics.log(error)
        }
    }

    override fun reportException(throwable: Throwable) {
        if (BuildConfig.DEBUG && BuildConfig.BUILD_TYPE != "rc") {
            Timber.wtf(throwable, "Unexpected error will be sent to Crashlytics")
        } else {
            Crashlytics.logException(throwable)
        }
    }

}
