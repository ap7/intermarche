package com.intermarche.moninter.data.network.cart

import com.intermarche.moninter.data.network.cart.Catalogue.MKP
import com.intermarche.moninter.data.network.cart.Catalogue.PDV
import io.reactivex.Completable
import io.reactivex.Single
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface ShoppingCartApi {
    @POST("panier/v3/paniers/{storeId}/synchronize")
    fun synchronize(
        @Path("storeId") storeId: String,
        @Query("actions") actions: List<String>,
        @Body shoppingCart: ShoppingCartSynchronizeRequestJson,
        @Query("catalog") catalogue: List<String> = listOf(MKP.value, PDV.value)
    ): Single<ShoppingCartSynchronizeResponseJson.ShoppingCartJson>

    @DELETE("panier/v3/consommateurs/{accountId}/panier")
    fun clear(@Path("accountId") accountId: String): Completable
}

enum class Catalogue(val value: String, val typeEvent: String = "", val cart: String = "") {
    MKP("MKP", cart = "MKP", typeEvent = "QUANTITY_MKP"), PDV("PDV")
}
