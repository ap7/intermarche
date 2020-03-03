package com.intermarche.moninter.app

import io.reactivex.subjects.BehaviorSubject

object NeedReLoggingManager {
    val needReLoggingExceptionListener: ((String?, Exception?) -> Unit) = { traceId, exception ->
        needReLoggingBehaviorSubject.onNext(Triple(true, second = traceId, third = exception))
    }
    var needReLoggingBehaviorSubject: BehaviorSubject<Triple<Boolean, String?, Exception?>> = BehaviorSubject.createDefault<Triple<Boolean, String?, Exception?>>(Triple(false, null, null))
    fun reset() {
        needReLoggingBehaviorSubject = BehaviorSubject.createDefault<Triple<Boolean, String?, Exception?>>(Triple(false, null, null))
    }
}
