package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import io.reactivex.Observable
import org.threeten.bp.LocalDateTime

interface ShoppingCartSyncer {
    fun observeSynchronizedItems(): Observable<SynchronizedItems.FilledSynchronizedItems>
    fun observeLastSynchronizedItems(): Observable<SynchronizedItems.FilledSynchronizedItems>
    fun sync()
    fun newShoppingCartEvent(event: ShoppingCartEvent)

    data class ShoppingCartEvent(val shoppingCartEvent: Event)
    sealed class SynchronizedItems {
        object Empty : SynchronizedItems()

        data class FilledSynchronizedItems(
                val lastSynchronizedDateTime: LocalDateTime,
                val items: Collection<ShoppingCart.Item>) : SynchronizedItems()
    }
}