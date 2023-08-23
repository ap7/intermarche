package com.intermarche.moninter.domain.recommendation

import com.intermarche.moninter.domain.product.Product
import io.reactivex.Single

interface RecommendationRepository {
    fun getRecommendationByProduct(
        productIds: List<String>,
        scope: RecommendationScope,
        storeId: String,
        userConsent: Boolean,
        excludeFromResponse: List<String>?,
    ): Single<List<Product>>
}
