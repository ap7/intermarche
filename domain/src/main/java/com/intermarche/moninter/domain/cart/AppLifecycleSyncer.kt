package com.intermarche.moninter.domain.cart

import io.reactivex.Observable

/**
 * @deprecated stop using global routers for app events : it brings too much complexity to understand what event
 * triggers what consequence.
 * Main goal of DDD is to define clearItm rules, understandable at the place where they are written. This
 * AppLifecycleSyncer pattern defers the understanding of rules to a higher level.
 * Instead, directly call named components in order to have clearItm rules readable in each
 * responsibility.
 */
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