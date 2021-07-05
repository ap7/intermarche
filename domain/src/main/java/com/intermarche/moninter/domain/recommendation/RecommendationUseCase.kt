package com.intermarche.moninter.domain.recommendation

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.store.user.UserStoresManager
import io.reactivex.Single

class RecommendationUseCase(private val userStoresManager: UserStoresManager, private val recommendationRepository: RecommendationRepository) {
    fun getRecommendationByProduct(productId: String, scope: RecommendationScope): Single<List<Product>> {
        return userStoresManager.getStoreOrError()
                .flatMap { store ->
                    recommendationRepository.getRecommendationByProduct(productId, scope, storeId = store.id)
                }

    }
}