package com.intermarche.moninter.tools.log

import com.crashlytics.android.Crashlytics
import com.intermarche.moninter.BuildConfig
import timber.log.Timber

class CrashlyticsExceptionReporter : ExceptionReporter {

    override fun reportError(error: String) {
        if (BuildConfig.DEBUG) {
            Timber.wtf(error)
        } else {
            Crashlytics.log(error)
        }
    }

    override fun reportException(throwable: Throwable) {
        if (BuildConfig.DEBUG) {
            Timber.wtf(throwable, "Unexpected error will be sent to Crashlytics")
        } else {
            Crashlytics.logException(throwable)
        }
    }

}
