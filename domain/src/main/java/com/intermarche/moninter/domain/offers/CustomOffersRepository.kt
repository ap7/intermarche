package com.intermarche.moninter.domain.offers

import com.intermarche.moninter.domain.product.Product
import com.intermarche.moninter.domain.product.ScoreLevel

interface CustomOffersRepository {

    suspend fun getCustomOffers(
        userId: String,
        cardId: String,
        page: Long,
        favorite: Boolean
    ): Result<CustomOfferResponse>

    suspend fun getCustomOfferProducts(
        offerId: String,
        storeId: String,
        scoreLevels: List<ScoreLevel>
    ): Result<List<Product>>

    suspend fun favOffer(userId: String, body: CustomOffer): Result<Boolean>

    suspend fun unfavOffer(userId: String, offerId: String): Result<Boolean>
}
