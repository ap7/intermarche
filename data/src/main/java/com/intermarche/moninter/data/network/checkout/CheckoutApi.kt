package com.intermarche.moninter.data.network.checkout

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path

interface CheckoutApi {

    @GET("creneaux/v1/pdvs/{storeId}/creneaux")
    fun getDeliveryMethods(@Path("storeId") storeId: String): Single<CheckoutResponse>
}