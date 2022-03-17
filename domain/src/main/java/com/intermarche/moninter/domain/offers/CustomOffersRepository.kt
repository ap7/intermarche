package com.intermarche.moninter.domain.offers

interface CustomOffersRepository {

    suspend fun getCustomOffers(userId: String, cardId: String): Result<CustomOfferResponse>
}
