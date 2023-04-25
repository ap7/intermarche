package com.intermarche.moninter.data.product.endcap

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson

data class EndCapProductJson(
    @SerializedName("title") val title: String?,
    @SerializedName("blockProduct") val blockProduct: ProductJson
)
