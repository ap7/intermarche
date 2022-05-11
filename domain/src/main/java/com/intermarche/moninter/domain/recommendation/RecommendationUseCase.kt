package com.intermarche.moninter.domain.recommendation

import com.intermarche.moninter.domain.cart.CartType
import com.intermarche.moninter.domain.cart.ShoppingCart
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single

class RecommendationUseCase(
    private val userStoresManager: UserStoresManager,
    private val recommendationRepository: RecommendationRepository,
    private val recommendationParamsRepository: RecommendationParamsRepository,
    private val shoppingCart: ShoppingCart
) {
    fun getRecommendationByProduct(
        productIds: List<String>,
        scope: RecommendationScope,
        userConsent: Boolean
    ): Single<List<Product>> {
        if (scope == RecommendationScope.CART &&
            !recommendationParamsRepository.isShouldShowCartRecommendation()
        ) return Single.just(
            emptyList()
        )
        return userStoresManager.getStoreOrError()
            .flatMap { store ->
                recommendationRepository.getRecommendationByProduct(
                    productIds,
                    scope,
                    storeId = store.id,
                    excludeFromResponse = shoppingCart.getItems(CartType.ITM).mapNotNull {
                        it.product.itemId
                    },
                    userConsent = userConsent
                )
            }
    }

    fun updateShouldShowCartRecommendation(showed: Boolean) {
        recommendationParamsRepository.updateShouldShowCartRecommendation(showed)
    }
}
