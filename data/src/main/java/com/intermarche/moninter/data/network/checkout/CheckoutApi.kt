package com.intermarche.moninter.data.network.checkout

import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST

interface CheckoutApi {

    @POST("tunnelachat/v1/tunnelAchat/etape1RecuperationCreneaux")
    fun getDeliveryMethods(@Body request: CheckoutRequest): Single<CheckoutResponse>
}