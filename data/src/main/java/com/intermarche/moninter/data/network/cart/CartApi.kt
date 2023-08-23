package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.data.network.cart.newcart.SynchronizeCartRequestJson
import io.reactivex.Single
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CartApi {
    @Suppress("LongParameterList")
    @POST("panier/v1/stores/{storeId}/carts")
    fun synchronizeCart(
        @Path("storeId") storeId: String,
        @Query("actions") actions: List<String>,
        @Body synchronizeCartRequestJson: SynchronizeCartRequestJson,
        @Query("customerId") rcId: String?,
        @Query("isActiveAnonymousPersistence") isActiveAnonymousPersistence: Boolean?,
        @Query("anonymousCartId") anonymousCartId: String?,
    ): Single<SynchronizeCartResponseJson.ShoppingCartJson>

    @Suppress("LongParameterList")
    @POST("panier/v1/stores/{storeId}/carts")
    suspend fun synchronizeCarts(
        @Path("storeId") storeId: String,
        @Query("actions") actions: List<String>,
        @Body synchronizeCartRequestJson: SynchronizeCartRequestJson,
        @Query("customerId") rcId: String?,
        @Query("anonymousCartId") anonymousCartId: String?,
        @Query("isActiveAnonymousPersistence") isActiveAnonymousPersistence: Boolean?,
    ): SynchronizeCartResponseJson.ShoppingCartJson

    @POST("panier/v1/stores/{storeId}/merge")
    suspend fun merge(
        @Path("storeId") storeId: String,
        @Query("customerId") rcId: String,
        @Query("anonymousCartId") anonymousCartId: String,
        @Query("keepAuthenticatedCarts") keepAuthenticatedCarts: Boolean,
    ): SynchronizeCartResponseJson.ShoppingCartJson

    @DELETE("panier/v1/customers/{customerId}/carts")
    suspend fun deleteCarts(
        @Path("customerId") accountId: String,
        @Query("sellerId") sellerId: String?,
    ): Response<Unit>

    @DELETE("panier/v1/anonymous_carts/{anonymousCartId}")
    suspend fun deleteAnonymousCarts(
        @Path("anonymousCartId") anonymousCartId: String,
        @Query("sellerId") sellerId: String?,
    ): Response<Unit>
}
