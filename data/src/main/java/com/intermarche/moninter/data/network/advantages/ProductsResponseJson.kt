package com.intermarche.moninter.data.network.advantages

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson

@Keep
data class ProductsResponseJson(
    @SerializedName("products") val products: List<ProductJson>,
)
