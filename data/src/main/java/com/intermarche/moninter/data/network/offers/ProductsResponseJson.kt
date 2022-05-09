package com.intermarche.moninter.data.network.offers

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson

data class ProductsResponseJson(
    @SerializedName("products") val products: List<ProductJson>
)
