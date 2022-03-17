package com.intermarche.moninter.data.network.offers

import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface CustomOffersApi {

    @GET("/avantages/v1/customers/{userId}/loyalty_card/{cardId}/offers")
    suspend fun getCustomOffers(
        @Path("userId") userId: String,
        @Path("cardId") cardId: String
    ): Response<CustomOfferResponseJson>
}
