package com.intermarche.moninter.data.network.product.search

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class RetrieveByIdsRequestJson(
    @SerializedName("items") val items: List<ProductItemJson>,
) {
    data class ProductItemJson(
        @SerializedName("id") val id: String,
        @SerializedName("parentId") val parentId: String?,
        @SerializedName("catalog") val catalog: String,
    )
}
