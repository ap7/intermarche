package com.intermarche.moninter.domain.advantages

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevel

interface AdvantagesRepository {

    suspend fun getCustomOffers(
        userId: String,
        cardId: String,
        page: Long,
        favorite: Boolean,
    ): Result<CustomOfferResponse>

    suspend fun getCustomOfferProducts(
        userId: String,
        offerId: String,
        storeId: String,
        scoreLevels: List<ScoreLevel>,
    ): Result<List<Product>>

    suspend fun favOffer(userId: String, body: CustomOffer): Result<Unit>

    suspend fun unfavOffer(userId: String, offerId: String): Result<Unit>

    suspend fun getBenefits(userId: String): Result<BenefitsAdvantages>
}
