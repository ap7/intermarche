package com.intermarche.moninter.data.network.store.shop

import com.google.gson.annotations.SerializedName

data class ShopResponseJson(@SerializedName("boutiques") val shops: List<ShopJson>?)

data class ShopJson(@SerializedName("id") val idShop: String = "",
                    @SerializedName("titre") val title: String = "",
                    @SerializedName("description") val description: String = "",
                    @SerializedName("images") val images: List<String>?)
