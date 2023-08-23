package com.intermarche.moninter.data.network.product.recommendation

import com.intermarche.moninter.data.network.product.search.ProductSearchApi
import com.intermarche.moninter.data.network.product.toProducts
import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevelsRepository
import com.intermarche.moninter.domain.recommendation.RecommendationRepository
import com.intermarche.moninter.domain.recommendation.RecommendationScope
import io.reactivex.Single

class RecommendationRepositoryImp(
    val api: ProductSearchApi,
    private val scoreLevelsRepository: ScoreLevelsRepository,
) : RecommendationRepository {
    override fun getRecommendationByProduct(
        productIds: List<String>,
        scope: RecommendationScope,
        storeId: String,
        userConsent: Boolean,
        excludeFromResponse: List<String>?,
    ): Single<List<Product>> {
        return scoreLevelsRepository.getScoreLevels()
            .onErrorReturn { emptyList() }
            .flatMap { scoreLevels ->
                api.getRecommendation(
                    storeId,
                    RecommendationRequestJson(
                        productIds = productIds,
                        scope = scope.name,
                        scopePrediggo = scope.name,
                        excludeFromResponse = excludeFromResponse,
                        userConsent = userConsent,
                    ),
                )
                    .map {
                        it.toProducts(scoreLevels = scoreLevels)
                    }
            }
    }
}
