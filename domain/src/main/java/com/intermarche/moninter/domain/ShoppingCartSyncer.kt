package com.intermarche.moninter.domain

import com.intermarche.moninter.domain.ShoppingCart.Item
import com.intermarche.moninter.domain.ShoppingCartEventRepository.Event
import io.reactivex.Observable

interface ShoppingCartSyncer {
    fun observeSynchronizedItems(): Observable<Collection<Item>>
    fun newEvent(event: Event)
}