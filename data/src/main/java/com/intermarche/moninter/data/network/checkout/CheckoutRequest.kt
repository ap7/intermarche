package com.intermarche.moninter.data.network.checkout

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.cart.EventJson
import com.intermarche.moninter.data.network.cart.LastSynchronizedShoppingCartJson

data class CheckoutRequest(@SerializedName("panier") val shoppingCart: ShoppingCartJson,
                           @SerializedName("pdv") val storeId: String)

data class ShoppingCartJson(
        @SerializedName("lastSynchronizedPanier") val cartSnapshot: LastSynchronizedShoppingCartJson?,
        @SerializedName("events") val events: List<EventJson>)