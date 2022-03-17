package com.intermarche.moninter.data.network.offers

import com.intermarche.moninter.data.network.executeSafeApiResponse
import com.intermarche.moninter.domain.offers.CustomOfferResponse
import com.intermarche.moninter.domain.offers.CustomOffersRepository

class CustomOffersRepositoryImpl(private val api: CustomOffersApi) :
    CustomOffersRepository {

    override suspend fun getCustomOffers(
        userId: String,
        cardId: String
    ): Result<CustomOfferResponse> =
        executeSafeApiResponse {
            api.getCustomOffers(
                userId = userId,
                cardId = cardId
            )
        }.map {
            it.toDomain()
        }
}
