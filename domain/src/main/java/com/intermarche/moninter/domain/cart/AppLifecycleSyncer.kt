package com.intermarche.moninter.domain.cart

import io.reactivex.Observable

interface AppLifecycleSyncer {
    fun observeLifecycleEventResult(): Observable<Event>
    fun processLifecycleEvent(event: Event)

    sealed class Event {

        var isDone: Boolean = false
            private set(value) {
                field = value
            }

        fun consumeEvent() {
            isDone = true
        }

        class SignIn : Event()
        class SignOut : Event()
        class ShoppingCartOpening : Event()
        class StoreUpdated : Event()
        class NetworkIsBack : Event()
        class OrderPlaced : Event()
        object IdleEvent : Event()
    }

}