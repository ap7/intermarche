package com.intermarche.moninter.utils

import com.intermarche.moninter.tools.log.CrashlyticsExceptionReporter
import io.reactivex.exceptions.UndeliverableException
import io.reactivex.plugins.RxJavaPlugins
import timber.log.Timber
import java.io.IOException
import java.net.SocketException

object RxErrorHandlerManager {
    var isHandlerInitialized = false
    fun setHandler() {
        if (!isHandlerInitialized) {
            RxJavaPlugins.setErrorHandler {
                var error = it
                if (error is UndeliverableException) {
                    error = error.cause ?: Throwable("Undefined")
                    CrashlyticsExceptionReporter.reportNotFatalException(
                        error,
                        "Undeliverable exception received",
                    )
                }
                if (error is IOException || error is SocketException) {
                    // fine, irrelevant network problem or API that throws on cancellation
                    return@setErrorHandler
                }
                if (error is InterruptedException) {
                    // fine, some blocking code was interrupted by a dispose call
                    return@setErrorHandler
                }
                if (error is NullPointerException || error is IllegalArgumentException) {
                    // that's likely a bug in the application
                    Thread.currentThread().uncaughtExceptionHandler?.uncaughtException(
                        Thread.currentThread(),
                        error,
                    )
                    return@setErrorHandler
                }
                if (error is IllegalStateException) {
                    // that's a bug in RxJava or in a custom operator
                    Thread.currentThread().uncaughtExceptionHandler?.uncaughtException(
                        Thread.currentThread(),
                        error,
                    )
                    return@setErrorHandler
                }
                Timber.w("RxErrorHandlerManager Unexpected error", error)
            }
            isHandlerInitialized = true
        }
    }
}
