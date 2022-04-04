package com.intermarche.moninter.data.network.offers

import com.intermarche.moninter.data.network.product.ProductJson
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path

interface CustomOffersApi {

    @GET("/avantages/v1/customers/{userId}/loyalty_card/{cardId}/offers")
    suspend fun getCustomOffers(
        @Path("userId") userId: String,
        @Path("cardId") cardId: String
    ): Response<CustomOfferResponseJson>

    @GET("/avantages/v1/offers/{offerId}/store/{storeId}/products")
    suspend fun getCustomOfferProducts(
        @Path("offerId") offerId: String,
        @Path("storeId") storeId: String
    ): Response<List<ProductJson>>
}
