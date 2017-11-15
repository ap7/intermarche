package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import io.reactivex.Observable

interface ShoppingCartSyncer {
    fun observeSynchronizedItems(): Observable<Collection<Item>>
    fun observeLastSynchronizedItems(): Observable<Collection<Item>>
    fun newEvent(event: SyncerEvent)

    sealed class SyncerEvent {
        object TriggerSyncEvent : SyncerEvent()
        data class ShoppingCartEvent(val shoppingCartEvent: Event) : SyncerEvent()
    }

}