package com.intermarche.moninter.domain

import io.reactivex.Observable
import io.reactivex.subjects.PublishSubject

class RxBus {

    private val publisher = PublishSubject.create<BusEvent>()

    fun publish(event: BusEvent) {
        publisher.onNext(event)
    }

    fun <T> observe(eventType: Class<T>): Observable<T> = publisher.ofType(eventType)

}

sealed class BusEvent {
    class SigninEvent : BusEvent()
    class SignoutEvent : BusEvent()
    class StartupEvent : BusEvent()
}

