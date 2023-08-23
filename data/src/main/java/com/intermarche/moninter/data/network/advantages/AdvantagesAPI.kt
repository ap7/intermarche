package com.intermarche.moninter.data.network.advantages

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface AdvantagesAPI {

    @POST("/avantages/v1/customers/{userId}/loyalty_card/{cardId}/offers")
    suspend fun getCustomOffers(
        @Path("userId") userId: String,
        @Path("cardId") cardId: String,
        @Body body: CustomOfferRequestJson,
    ): Response<CustomOfferResponseJson>

    @GET("/avantages/v1/customers/{userId}/offers/{offerId}/store/{storeId}/products")
    suspend fun getCustomOfferProducts(
        @Path("userId") userId: String,
        @Path("offerId") offerId: String,
        @Path("storeId") storeId: String,
    ): Response<ProductsResponseJson>

    @POST("/avantages/v1/customers/{userId}/favorite_offer")
    suspend fun favOffer(
        @Path("userId") userId: String,
        @Body body: CustomOfferFavJson,
    ): Response<Unit>

    @DELETE("/avantages/v1/customers/{userId}/offers/{offerId}/favorite_offer")
    suspend fun unfavOffer(
        @Path("userId") userId: String,
        @Path("offerId") offerId: String,
    ): Response<Unit>

    @GET("/avantages/v1/customers/{userId}/benefits")
    suspend fun getBenefits(
        @Path("userId") userId: String,
    ): Response<BenefitsResponseJson>
}
