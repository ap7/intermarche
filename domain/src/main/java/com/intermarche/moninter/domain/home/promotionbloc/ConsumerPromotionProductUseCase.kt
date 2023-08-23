package com.intermarche.moninter.domain.home.promotionbloc

import com.intermarche.moninter.domain.UserProfile
import com.intermarche.moninter.domain.UserSession

class ConsumerPromotionProductUseCase(
    private val repository: ConsumerPromotionProductRepository,
    private val userProfile: UserProfile,
    private val userSession: UserSession,
) {
    suspend fun getConsumerPromotionProducts(): Result<ConsumerPromotionProduct> {
        return if (userSession.isSignedIn()) {
            userProfile.getAuthProfile()?.accountId?.let { consumerId ->
                repository.getConsumerPromotionProduct(consumerId)
            } ?: Result.success(ConsumerPromotionProduct(emptyList()))
        } else {
            Result.success(ConsumerPromotionProduct(emptyList()))
        }
    }
}
