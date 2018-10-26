package com.intermarche.moninter.data.network.cart

import com.google.gson.annotations.SerializedName
import org.threeten.bp.ZonedDateTime

data class ShoppingCartSynchronizeRequestJson(
        @SerializedName("lastSynchronizedPanier") val shoppingCart: LastSynchronizedShoppingCartJson?,
        @SerializedName("events") val events: List<EventJson>,
        @SerializedName("valorisation") val valorize: Boolean,
        @SerializedName("accepteSubstitution") val isSubstitutable: Boolean? = null)

data class LastSynchronizedShoppingCartJson(
        @SerializedName("lastSynchronizedDate") val lastSynchronizedDate: ZonedDateTime?,
        @SerializedName("products") val products: List<ItemJson>) {

    data class ItemJson(
            @SerializedName("product") val product: ProductJson,
            @SerializedName("quantity") val quantity: Int,
            @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean) {

        data class ProductJson(
                @SerializedName("idProduit") val productId: String,
                @SerializedName("privateData") val privateData: String?)
    }
}

data class EventJson(
        @SerializedName("productId") val productId: String,
        @SerializedName("privateData") val privateData: String?,
        @SerializedName("modificationDate") val modificationDate: ZonedDateTime,
        @SerializedName("quantity") val quantityDiff: Int?,
        @SerializedName("accepteSubstitution") val acceptsSubstitution: Boolean?)






