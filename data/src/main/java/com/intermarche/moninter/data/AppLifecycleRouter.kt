package com.intermarche.moninter.data

import com.intermarche.moninter.domain.cart.AppLifecycleSyncer
import com.intermarche.moninter.domain.cart.AppLifecycleSyncer.Event
import io.reactivex.Observable
import io.reactivex.subjects.PublishSubject

class AppLifecycleRouter : AppLifecycleSyncer {

    private val events = PublishSubject.create<Event>()

    override fun observeLifecycleEventResult(): Observable<Event> = events

    override fun processLifecycleEvent(event: Event) {
        events.onNext(event)
    }
}
