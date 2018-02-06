package com.intermarche.moninter.tools.log

import com.crashlytics.android.Crashlytics

fun reportException(throwable: Throwable) {
    Crashlytics.logException(throwable)
}
