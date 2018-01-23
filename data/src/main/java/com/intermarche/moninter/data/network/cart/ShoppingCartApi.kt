package com.intermarche.moninter.data.network.cart

import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST

interface ShoppingCartApi {

    @POST("panier/v2/paniers/synchronize")
    fun synchronize(@Body shoppingCart: ShoppingCartSynchronizeRequestJson): Single<ShoppingCartSynchronizeResponseJson.ShoppingCartJson>
}
