package com.intermarche.moninter.data.remote.cart

import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.POST

interface ShoppingCartApi {

    @POST("panier/v1/paniers/synchronize")
    fun synchronize(@Body shoppingCart: ShoppingCartSynchronizeRequest): Single<ShoppingCartSynchronizeResponse.ShoppingCartJson>
}
