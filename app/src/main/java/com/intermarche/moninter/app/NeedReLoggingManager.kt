package com.intermarche.moninter.app

import io.reactivex.subjects.BehaviorSubject

object NeedReLoggingManager {
    val needReLoggingExceptionListener = {
        needReLoggingBehaviorSubject.onNext(true)
    }
    val needReLoggingBehaviorSubject = BehaviorSubject.createDefault(false)
}