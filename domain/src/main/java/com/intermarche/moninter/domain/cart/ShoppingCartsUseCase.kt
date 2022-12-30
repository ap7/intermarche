package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.OnlinePreferences
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.awaitFirst

class ShoppingCartsUseCase(
    private val shoppingCartRepository: ShoppingCartRepository,
    private val onlinePreferences: OnlinePreferences,
    private val serverCartsRepository: ServerCartsRepository,
    private val cartsSyncerJobsRepository: CartsSyncerJobsRepository,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    suspend fun clearSellerCart(sellerId: String): Result<List<ShoppingCart.Item>> {
        val deletedItems = shoppingCartRepository.getAllCartItems()
            .entries.firstOrNull { (seller, items) -> seller.id == sellerId }?.value ?: emptyList()

        val res = if (onlinePreferences.containsAccount()) {
            val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""
            serverCartsRepository.deleteCarts(rcId = rcId, sellerId = sellerId)
        } else if (shoppingCartRepository.isAnonymousCartEnabled) {
            shoppingCartRepository.serverCartId?.let {
                serverCartsRepository.deleteAnonymousCarts(it, sellerId)
            } ?: Result.success(Unit)
        } else Result.success(Unit)

        return res.mapCatching {
            shoppingCartRepository.clearSellerCart(sellerId)
            cartsSyncerJobsRepository.runSync()
        }.map {
            deletedItems
        }
    }

    fun doOnNextCartsChange(scope: CoroutineScope, action: () -> Unit): Job {
        return scope.launch(backgroundDispatcher) {
            shoppingCartRepository.changes.awaitFirst()
            action()
        }
    }
}
