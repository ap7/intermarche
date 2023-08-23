package com.intermarche.moninter.domain.cart

import androidx.annotation.Keep
import com.intermarche.moninter.domain.store.eCommerceIsAvailable
import com.intermarche.moninter.domain.store.user.StorePresent
import com.intermarche.moninter.domain.store.user.StoreStatusUnknown
import com.intermarche.moninter.domain.store.user.UserStoresManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.rx2.asFlow

class CartsStateUseCase(
    private val shoppingCartRepository: ShoppingCartRepository,
    // TODO 20220902: create a repository with current store as a flow.
    storesManager: UserStoresManager,
    appScope: CoroutineScope,
) {

    val cartsState: StateFlow<CartsState> = storesManager.observeStoreStatus()
        .onErrorReturn { StoreStatusUnknown(it) }.asFlow().flatMapLatest { storeStatus ->
            if ((storeStatus as? StorePresent)?.store?.eCommerceIsAvailable() == true) {
                shoppingCartRepository.changes.asFlow().map {}.onStart { emit(Unit) }
                    .map { computeEcomCartsState() }
            } else {
                flowOf(CartsState.UnavailableCart)
            }
        }.stateIn(
            scope = appScope,
            started = SharingStarted.Lazily,
            initialValue = CartsState.EmptyCart,
        )

    private fun computeEcomCartsState(): CartsState {
        val itemsCount = shoppingCartRepository.getTotalItems()
        return if (itemsCount == 0) {
            CartsState.EmptyCart
        } else {
            CartsState.FilledCart(balance = computeBalance(), itemsCount = itemsCount)
        }
    }

    private fun computeBalance(): Double {
        val snapshotPrice = shoppingCartRepository.snapshot?.price ?: 0.0
        val notSynchronizedBalance = computeNotSynchronizedBalance(
            currentItems = shoppingCartRepository.getAll(CartType.ALL)
                .filter {
                    it.product.stock > 0 && it.quantityIncrementCount > 0
                },
            syncedItems = shoppingCartRepository.snapshot?.syncedItems ?: emptyList(),
        )
        return snapshotPrice + notSynchronizedBalance
    }

    private fun computeNotSynchronizedBalance(
        currentItems: List<ShoppingCart.Item>,
        syncedItems: List<SnapshotItem>,
    ): Double {
        return currentItems.sumOf { item: ShoppingCart.Item ->
            val syncedItem = syncedItems.firstOrNull { it.itemId == item.product.itemId }
            when {
                syncedItem != null && syncedItem.quantity == item.quantityIncrementCount -> 0.0
                else -> item.price - (syncedItem?.price ?: 0.0)
            }
        }
    }
}

@Keep
sealed class CartsState {
    @Keep
    object EmptyCart : CartsState()

    @Keep
    object UnavailableCart : CartsState()

    @Keep
    data class FilledCart(val balance: Double, val itemsCount: Int) : CartsState()
}
