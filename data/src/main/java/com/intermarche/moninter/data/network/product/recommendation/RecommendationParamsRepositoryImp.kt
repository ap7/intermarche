package com.intermarche.moninter.data.network.product.recommendation

import com.intermarche.moninter.domain.recommendation.RecommendationParamsRepository

class RecommendationParamsRepositoryImp : RecommendationParamsRepository {
    private var shouldShowCartRecommendation: Boolean = true
    override fun updateShouldShowCartRecommendation(showed: Boolean) {
        shouldShowCartRecommendation = !showed
    }

    override fun isShouldShowCartRecommendation(): Boolean {
        return shouldShowCartRecommendation
    }
}
