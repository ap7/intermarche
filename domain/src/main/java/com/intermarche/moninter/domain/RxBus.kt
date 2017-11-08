package com.intermarche.moninter.domain

import io.reactivex.Observable
import io.reactivex.subjects.PublishSubject

class RxBus {

    private val publisher = PublishSubject.create<BusEvent>()

    fun publish(event: BusEvent) {
        publisher.onNext(event)
    }

    fun <T> observe(eventType: Class<T>): Observable<T> = publisher.ofType(eventType)
    fun observe(): Observable<BusEvent> = publisher

}

interface BusEvent

class SignInEvent : BusEvent
class SignOutEvent : BusEvent

inline fun <reified T : BusEvent> RxBus.observe() = observe(T::class.java)