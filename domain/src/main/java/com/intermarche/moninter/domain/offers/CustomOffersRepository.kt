package com.intermarche.moninter.domain.offers

import com.intermarche.moninter.domain.product.Product

interface CustomOffersRepository {

    suspend fun getCustomOffers(userId: String, cardId: String): Result<CustomOfferResponse>

    suspend fun getCustomOfferProducts(offerId: String, storeId: String): Result<List<Product>>
}
