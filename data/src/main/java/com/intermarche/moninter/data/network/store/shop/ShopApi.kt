package com.intermarche.moninter.data.network.store.shop

import io.reactivex.Single
import retrofit2.http.GET
import retrofit2.http.Path


interface ShopApi {

    @GET("v1/pdvs/{storeId}/boutiques")
    fun storeDetails(@Path("storeId") storeId: String): Single<ShopResponseJson>

}
