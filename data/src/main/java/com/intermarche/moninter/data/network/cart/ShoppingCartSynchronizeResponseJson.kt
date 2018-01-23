package com.intermarche.moninter.data.network.cart

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson

class ShoppingCartSynchronizeResponseJson {

    data class ShoppingCartJson(
            @SerializedName("lastSynchronizedDate") val lastSynchronizedDate: String,
            @SerializedName("products") val products: List<ItemJson>) {

        data class ItemJson(
                @SerializedName("product") val product: ProductJson,
                @SerializedName("quantity") val quantity: Int)
    }
}
