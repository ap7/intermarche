package com.intermarche.moninter.data.network.checkout

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.cart.SynchronizeCartResponseJson
import com.intermarche.moninter.data.network.checkout.deliveries.CartDeliveryResponseJson
import com.intermarche.moninter.featureflipping.FeatureFlippingConfig
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface CheckoutTunnelApi {
    @Deprecated("To clean when FF new_timeslots will be ON")
    @POST("tunnelachat/v1/tunnels/{customerId}/deliveries")
    suspend fun getDeliveriesLegacy(
        @Path("customerId") customerId: String,
        @Body request: CheckoutRequestJson,
        @Query("externalLad") lad: Boolean? = if (FeatureFlippingConfig.isLadEnabled()) {
            true
        } else null
    ): SynchronizeCartResponseJson.ShoppingCartJson

    @POST("tunnelachat/v1/tunnels/{customerId}/deliveries")
    suspend fun getDeliveries(
        @Path("customerId") customerId: String,
        @Body request: CheckoutRequestJson,
        @Query("externalLad") lad: Boolean? = if (FeatureFlippingConfig.isLadEnabled()) {
            true
        } else null
    ): CartDeliveryResponseJson

    @POST("tunnelachat/v1/tunnels/{customerId}/order")
    suspend fun offlineOrder(
        @Path("customerId") customerId: String,
        @Body request: CheckoutRequestJson,
        @Query("fallback") isFallback: Boolean,
        @Query("exceptionalFallback") isExceptionalFallback: Boolean
    ): OfflineOrderResponseJson

    @POST("tunnelachat/v1/tunnels/{customerId}/order")
    suspend fun onlineOrder(
        @Path("customerId") customerId: String,
        @Body request: CheckoutRequestJson,
        @Query("retry") isRetry: Boolean
    ): OnlineOrderResponseJson

    @POST("tunnelachat/v1/tunnels/{customerId}/validate")
    suspend fun validateOrder(
        @Path("customerId") customerId: String,
        @Body orderValidationRequestBody: OrderValidationRequestBody,
        @Query("retry") isRetry: Boolean
    ): OrderValidationJson
}

@Keep
data class OrderValidationRequestBody(@SerializedName("token") val token: String)
