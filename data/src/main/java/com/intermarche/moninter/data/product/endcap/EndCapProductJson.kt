package com.intermarche.moninter.data.product.endcap

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.ProductJson

@Keep
data class EndCapProductJson(
    @SerializedName("title") val title: String?,
    @SerializedName("blockProduct") val blockProduct: ProductJson,
)
