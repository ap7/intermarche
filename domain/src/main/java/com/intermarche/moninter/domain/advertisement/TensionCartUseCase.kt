package com.intermarche.moninter.domain.advertisement

import com.intermarche.moninter.domain.DisabledException
import com.intermarche.moninter.domain.NoDataAvailableException
import com.intermarche.moninter.domain.OnlinePreferences
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.cart.SynchronizedItems
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.getIdProduct
import com.intermarche.moninter.domain.product.isAvailable
import com.intermarche.moninter.domain.product.price
import com.intermarche.moninter.domain.product.search.ProductSearchRepository
import com.intermarche.moninter.domain.store.user.UserStoresManager
import com.intermarche.moninter.featureflipping.DidomiFeatureFlipping
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import com.intermarche.moninter.utils.runSuspendCatching
import java.nio.channels.NotYetConnectedException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.rx2.asFlow
import kotlinx.coroutines.rx2.await

class TensionCartUseCase(
    private val repository: LuckyCartRepository,
    private val productSearchRepository: ProductSearchRepository,
    private val onlinePreferences: OnlinePreferences,
    private val userStoreManager: UserStoresManager,
    private val localShoppingCartRepository: ShoppingCartRepository
) {

    companion object {
        private const val GET_DELAY = 1000L
        private const val MIN_PRODUCTS_COUNT = 4
    }

    suspend fun updateBanner(
        carts: SynchronizedItems.FilledSynchronizedItems
    ): Result<Flow<AdvertisementProducts>> = runSuspendCatching {
        if (
            !FeatureFlippingConfig.isLuckycartCartsEnabled() ||
            !DidomiFeatureFlipping.luckyCartEnabled ||
            carts.getITMCart() == null
        ) throw DisabledException()

        val userId = onlinePreferences.getAuthProfile()?.accountId
            ?: throw NotYetConnectedException()
        val store = userStoreManager.getStoreOrError().await()

        repository.sendCart(userId, store.id, carts)
        delay(GET_DELAY)
        val banner = repository.getLastCallExperience(userId).getOrThrow()

        val products = getAvailableProducts(banner.sourceProductIds)
        if (products.size < MIN_PRODUCTS_COUNT) throw NoDataAvailableException()

        mapProductsToUpToDateItems(products).map {
            banner.copy(
                suggestedItems = it,
                isUserConnected = onlinePreferences.getAuthProfile() != null
            )
        }
    }

    private var cachedSuggestedItems: List<Product> = emptyList()
    private suspend fun getAvailableProducts(productIds: List<String>): List<Product> {
        if (productIds.toSet() != cachedSuggestedItems.map { it.itemId }.toSet()) {
            cachedSuggestedItems = rawGetAvailableProducts(productIds)
        }
        return cachedSuggestedItems
    }

    private suspend fun rawGetAvailableProducts(productIds: List<String>): List<Product> {
        val store = runSuspendCatching {
            userStoreManager.getStoreOrError().await()
        }.getOrNull() ?: return emptyList()

        return productSearchRepository.getProductsByIds(
            storeId = store.id,
            ids = productIds
        ).getOrDefault(emptyList()).filter { it.isAvailable }
    }

    private fun mapToItems(products: List<Product>): List<ShoppingCart.Item> {
        return products.map { product ->
            localShoppingCartRepository[product.getIdProduct()] ?: ShoppingCart.Item(
                product = product,
                quantityIncrementCount = 0,
                acceptsSubstitution = true,
                isSynced = false,
                price = product.price
            )
        }
    }

    private fun mapProductsToUpToDateItems(products: List<Product>): Flow<List<ShoppingCart.Item>> {
        return localShoppingCartRepository.changes.asFlow()
            .map {}.onStart { emit(Unit) }
            .map { mapToItems(products) }
    }
}
