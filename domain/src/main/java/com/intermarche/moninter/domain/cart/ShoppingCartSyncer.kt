package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.cart.ShoppingCart.Item
import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import io.reactivex.Observable

interface ShoppingCartSyncer {
    fun observeSynchronizedItems(): Observable<Collection<Item>>
    fun newEvent(event: Event)
    fun newLifecycleEvent(event: Any)
}