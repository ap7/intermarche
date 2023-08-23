package com.intermarche.moninter.domain.cart

import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.checkout.TotalCommand
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.category.ProductCategory
import com.intermarche.moninter.domain.product.category.ProductCategoryRepository
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import kotlinx.coroutines.rx2.awaitFirst

class ShoppingCartsUseCase(
    private val shoppingCartRepository: ShoppingCartRepository,
    private val cartsSyncerJobsRepository: CartsSyncerJobsRepository,
    private val onlinePreferences: OnlinePreferences,
    private val serverCartsRepository: ServerCartsRepository,
    private val productCategoryRepository: ProductCategoryRepository,
    private val backgroundDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    fun popExceededQuantities(): List<ShoppingCart.Item> =
        shoppingCartRepository.popExceededQuantities()

    fun addOrUpdateComment(product: Product, comment: String) {
        shoppingCartRepository.addOrUpdateComment(product = product, comment = comment)
    }

    fun getStockChangedItems(): List<ShoppingCart.Item> {
        val productIds = onlinePreferences.getStockChanged()
        if (productIds.isEmpty()) return emptyList()
        return productIds.mapNotNull {
            shoppingCartRepository.get(idProduct = it)
        }
    }

    suspend fun clearSellerCart(sellerId: String): Result<List<ShoppingCart.Item>> {
        val deletedItems = shoppingCartRepository.getAllCartItems()
            .entries.firstOrNull { (seller, _) -> seller.id == sellerId }?.value ?: emptyList()

        val res = if (onlinePreferences.containsAccount()) {
            val rcId = onlinePreferences.getAuthProfile()?.accountId ?: ""
            serverCartsRepository.deleteCarts(rcId = rcId, sellerId = sellerId)
        } else if (shoppingCartRepository.isAnonymousCartEnabled) {
            shoppingCartRepository.anonymousCartId?.let {
                serverCartsRepository.deleteAnonymousCarts(it, sellerId)
            } ?: Result.success(Unit)
        } else {
            Result.success(Unit)
        }

        return res.mapCatching {
            shoppingCartRepository.clearSellerCart(sellerId)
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

    suspend fun syncCarts(): Result<Pair<SynchronizedItems.FilledSynchronizedItems, List<ProductCategory>>> {
        return cartsSyncerJobsRepository.runSync(valuationNeeded = true).mapCatching { filledCart ->
            sortItems(filledCart) to productCategoryRepository.observeUniverses().awaitFirst()
        }
    }

    fun getTotalCommand(carts: SynchronizedItems.FilledSynchronizedItems?): TotalCommand {
        return (carts ?: shoppingCartRepository.carts)?.let { filledCart ->
            val balance = filledCart.amount
            val savings = filledCart.carts?.sumOf { it.valorization?.totalDiscount ?: 0.0 } ?: 0.0
            TotalCommand(
                balance = balance,
                itemsCount = filledCart.itemsCount,
                total = balance + savings,
                savings = -savings,
            )
        } ?: TotalCommand()
    }

    private fun sortItems(
        filledCart: SynchronizedItems.FilledSynchronizedItems,
    ): SynchronizedItems.FilledSynchronizedItems {
        return if (!FeatureFlippingConfig.isAnonymousCartEnabled()) {
            val localItemsOrderBySellerId = shoppingCartRepository.getAllCartItems().entries.map {
                it.key.id to it.value.map { it.product.itemId }
            }.toMap()

            filledCart.copy(
                carts = filledCart.carts?.map { cart ->
                    val localItemsOrder = localItemsOrderBySellerId.get(cart.seller.id)
                        ?: emptyList()

                    cart.copy(
                        items = cart.items.sortedWith { p0, p1 ->
                            val index0 = localItemsOrder.indexOf(p0.product.itemId)
                            val index1 = localItemsOrder.indexOf(p1.product.itemId)

                            when {
                                index0 == -1 -> 1
                                index1 == -1 -> -1
                                else -> index0 - index1
                            }
                        },
                    )
                },
            )
        } else {
            filledCart
        }
    }

    suspend fun synchronizeCartBeforeCheckout() {
        if (shoppingCartRepository.getCartsEvents().isNotEmpty()) {
            cartsSyncerJobsRepository.runSync()
        }
    }

    fun getItemsByIds(itemIds: List<String>): List<ShoppingCart.Item> {
        return shoppingCartRepository.getAll(CartType.ALL).filter { it.product.itemId in itemIds }
    }
}
