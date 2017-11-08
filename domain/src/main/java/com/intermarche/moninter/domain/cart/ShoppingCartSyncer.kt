package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import io.reactivex.Observable

interface ShoppingCartSyncer {
    fun observeSynchronizedItems(): Observable<Collection<Item>>
    fun newEvent(event: SyncerEvent)

    sealed class SyncerEvent {
        class TriggerSyncEvent(val flush: Boolean) : SyncerEvent()
        class ShoppingCartEvent(val shoppingCartEvent: Event) : SyncerEvent()
    }

}