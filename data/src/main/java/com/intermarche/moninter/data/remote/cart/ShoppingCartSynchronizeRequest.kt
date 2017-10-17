package com.intermarche.moninter.data.remote.cart

import com.google.gson.annotations.SerializedName

data class ShoppingCartSynchronizeRequest(
        @SerializedName("lastSynchronizedPanier") val shoppingCart: ShoppingCartJson?,
        @SerializedName("events") val events: List<EventJson>) {

    data class ShoppingCartJson(
            @SerializedName("lastSynchronizedDate") val lastSynchronizedDate: String?,
            @SerializedName("products") val products: List<ItemJson>) {

        data class ItemJson(
                @SerializedName("product") val product: ProductJson,
                @SerializedName("quantity") val quantity: Int) {

            data class ProductJson(
                    @SerializedName("productId") val productId: String,
                    @SerializedName("privateData") val privateData: String?)
        }
    }

    data class EventJson(
            @SerializedName("product") val productId: ProductJson,
            @SerializedName("quantity") val quantityDiff: Int) {

        data class ProductJson(
                @SerializedName("productId") val productId: String,
                @SerializedName("privateData") val privateData: String?,
                @SerializedName("modificationDate") val modificationDate: String)
    }
}






