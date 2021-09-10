package com.intermarche.moninter.domain.recommendation

interface RecommendationParamsRepository {
    fun updateShouldShowCartRecommendation(showed: Boolean)
    fun isShouldShowCartRecommendation(): Boolean
}
