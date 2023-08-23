package com.intermarche.moninter.domain.recommendation

import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.MapProductsToCartQuantityDelegate
import com.intermarche.moninter.domain.cart.ShoppingCartRepository
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single
import kotlinx.coroutines.rx2.await

class RecommendationUseCase(
    private val userStoresManager: UserStoresManager,
    private val recommendationRepository: RecommendationRepository,
    private val recommendationParamsRepository: RecommendationParamsRepository,
    private val shoppingCartRepository: ShoppingCartRepository,
) {
    private val mapProductsToCartQuantityDelegate =
        MapProductsToCartQuantityDelegate(shoppingCartRepository)

    suspend fun getRecommendationForITMCart(consent: Boolean): List<Product> {
        return kotlin.runCatching {
            getRecommendationByProduct(
                productIds = getItmCartItemIds(),
                scope = RecommendationScope.CART,
                consent = consent,
            ).await()
        }.getOrElse { emptyList() }
    }

    fun getRecommendationByProduct(
        productIds: List<String>,
        scope: RecommendationScope,
        consent: Boolean,
    ): Single<List<Product>> {
        if (scope == RecommendationScope.CART &&
            !recommendationParamsRepository.isShouldShowCartRecommendation()
        ) {
            return Single.just(
                emptyList(),
            )
        }
        return userStoresManager.getStoreOrError()
            .flatMap { store ->
                recommendationRepository.getRecommendationByProduct(
                    productIds,
                    scope,
                    storeId = store.id,
                    excludeFromResponse = getItmCartItemIds(),
                    userConsent = consent,
                )
            }
    }

    fun resetShouldShowCartRecommendation() {
        recommendationParamsRepository.updateShouldShowCartRecommendation(false)
    }

    fun updateShouldShowCartRecommendation(showed: Boolean) {
        recommendationParamsRepository.updateShouldShowCartRecommendation(showed)
    }

    private fun getItmCartItemIds(): List<String> {
        return shoppingCartRepository.getAll(CartType.ITM).mapNotNull { it.product.itemId }
    }

    fun mapProductsToUpToDateItems(products: List<Product>) =
        mapProductsToCartQuantityDelegate.toItems(products = products)
}
