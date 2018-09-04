package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.cart.ShoppingCartEventRepository.Event
import io.reactivex.Completable
import io.reactivex.Observable
import org.threeten.bp.LocalDateTime

interface ShoppingCartSyncer {
    fun newShoppingCartEvent(event: ShoppingCartEvent)
    fun newShoppingCartEvents(events: List<ShoppingCartEvent>)
    fun observeSynchronizedItems(): Observable<SynchronizedItems.FilledSynchronizedItems>
    fun clearShoppingCart(accountId: String): Completable

    data class ShoppingCartEvent(val shoppingCartEvent: Event)

    sealed class SynchronizedItems {
        object Empty : SynchronizedItems()

        data class FilledSynchronizedItems(
                val lastSynchronizedDateTime: LocalDateTime,
                val items: List<ShoppingCart.Item>,
                val totalLoyaltyCardBenefit: Double?,
                val totalDiscount: Double?,
                val acceptsSubstitution: Boolean?) : SynchronizedItems()
    }
}