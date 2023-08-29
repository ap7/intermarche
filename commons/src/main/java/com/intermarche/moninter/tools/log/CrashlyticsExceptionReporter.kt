package com.intermarche.moninter.tools.log

import com.google.firebase.crashlytics.FirebaseCrashlytics
import com.intermarche.moninter.utils.BuildConfig
import timber.log.Timber

class CrashlyticsExceptionReporter : ExceptionReporter {

    companion object {
        fun reportNotFatalException(throwable: Throwable, errorTag: String? = null) {
            if (BuildConfig.DEBUG && BuildConfig.BUILD_TYPE !in arrayOf("rc", "ct")) {
                Timber.wtf(throwable, "Unexpected error will be sent to Crashlytics")
            } else {
                val instance = FirebaseCrashlytics.getInstance()
                errorTag?.let { instance.log(it) }
                instance.recordException(throwable)
            }
        }
    }

    init {
        ExceptionReporter.defaultReporter = this
    }

    override fun reportError(error: String) {
        reportNotFatalException(Throwable(error), null)
    }

    override fun reportException(throwable: Throwable, log: String?) {
        reportNotFatalException(throwable, log)
    }
}
