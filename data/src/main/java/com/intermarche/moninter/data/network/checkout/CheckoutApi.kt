package com.intermarche.moninter.data.network.checkout

import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST
import retrofit2.http.PUT

interface CheckoutApi {

    @POST("tunnelachat/v1/tunnelAchat/etape1RecuperationCreneaux")
    fun getDeliveryMethods(@Body request: CheckoutRequestJson): Single<CheckoutResponseJson>

    @PUT("tunnelachat/v1/tunnelAchat/etape2TransformationPanierCommande")
    fun placeOrder(@Body request: OrderRequestJson): Single<OrderResponseJson>
}