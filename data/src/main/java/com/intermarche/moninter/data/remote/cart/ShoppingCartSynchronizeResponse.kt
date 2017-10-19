package com.intermarche.moninter.data.remote.cart

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.remote.product.ProductJson

class ShoppingCartSynchronizeResponse {

    data class ShoppingCartJson(
            @SerializedName("lastSynchronizedDate") val lastSynchronizedDate: String,
            @SerializedName("products") val products: List<ItemJson>) {

        data class ItemJson(
                @SerializedName("product") val product: ProductJson,
                @SerializedName("quantity") val quantity: Int)

    }
}
