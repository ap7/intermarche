package com.intermarche.moninter.domain.home.promotionbloc

interface ConsumerPromotionProductRepository {
    suspend fun getConsumerPromotionProduct(
        customerId: String,
    ): Result<ConsumerPromotionProduct>
}
