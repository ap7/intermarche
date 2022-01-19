package com.intermarche.moninter.data.network.checkout

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CheckoutTunnelApi {
    @POST("tunnelachat/v1/tunnels/{customerId}/deliveries")
    fun getDeliveries(
        @Path("customerId") customerId: String,
        @Body request: CheckoutRequestJson,
        @Query("externalLad") lad: Boolean? = if (FeatureFlippingConfig.isLadEnabled())
            true else null
    ): Single<SynchronizeCartResponseJson.ShoppingCartJson>

    @POST("tunnelachat/v1/tunnels/{customerId}/validate")
    fun validateOrder(
        @Path("customerId") customerId: String,
        @Body orderValidationRequestBody: OrderValidationRequestBody,
        @Query("retry") isRetry: Boolean
    ): Single<OrderValidationJson>

    @POST("tunnelachat/v1/tunnels/{customerId}/order")
    fun placeOrder(
        @Path("customerId") customerId: String,
        @Body request: CheckoutRequestJson,
        @Query("fallback") isFallback: Boolean,
        @Query("retry") isRetry: Boolean
    ): Single<OrderResponseJson>
}

data class OrderValidationRequestBody(@SerializedName("token") val token: String)
