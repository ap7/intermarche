package com.intermarche.moninter.domain.cart

import io.reactivex.Observable

interface AppLifecycleSyncer {
    fun observeLifecycleEventResult(): Observable<Event>
    fun processLifecycleEvent(event: Event)

    sealed class Event(var isDone: Boolean = false) {
        class SignIn(isDone: Boolean = false) : Event(isDone)
        class SignOut(isDone: Boolean = false) : Event(isDone)
        class ShoppingCartOpening(isDone: Boolean = false) : Event(isDone)
        class StoreUpdated(isDone: Boolean = false) : Event(isDone)
        class NetworkIsBack(isDone: Boolean = false) : Event(isDone)
        class OrderPlaced(isDone: Boolean = false) : Event(isDone)
        object IdleEvent : Event()
    }

}