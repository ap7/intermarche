package com.intermarche.moninter.data.network.cart

import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path

interface ShoppingCartApi {

    @POST("panier/v2/paniers/synchronize")
    fun synchronize(@Body shoppingCart: ShoppingCartSynchronizeRequestJson): Single<ShoppingCartSynchronizeResponseJson.ShoppingCartJson>

    @DELETE("panier/v2/consommateurs/{accountId}/panier")
    fun clear(@Path("accountId") accountId: String): Completable
}
