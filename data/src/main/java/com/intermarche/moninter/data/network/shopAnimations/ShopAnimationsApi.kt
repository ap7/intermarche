package com.intermarche.moninter.data.network.shopAnimations

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path

interface ShopAnimationsApi {

    @GET("/animations-commerciales/v1/pdvs/{idStore}/animations")
    fun getHomeShopAnimations(@Path("idStore") id: String): Single<ShopAnimationsJson>

    @GET("/animations-commerciales/v1/commandes/{orderId}/animations?actions=TENSION_COMMERCIALE")
    fun getOrderRecapAnimations(@Path("orderId") orderId: String): Single<ShopAnimationsJson>
}
