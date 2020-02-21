package com.intermarche.moninter.app

import io.reactivex.subjects.BehaviorSubject

object NeedReLoggingManager {
    val needReLoggingExceptionListener: ((String?) -> Unit) = {
        needReLoggingBehaviorSubject.onNext(Pair(false, it))
    }
    val needReLoggingBehaviorSubject = BehaviorSubject.createDefault<Pair<Boolean, String?>>(Pair(false, null))
}
