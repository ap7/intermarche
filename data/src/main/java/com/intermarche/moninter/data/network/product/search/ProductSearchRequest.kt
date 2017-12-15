package com.intermarche.moninter.data.network.product.search

import com.google.gson.annotations.SerializedName

class ProductSearchRequest(
        @SerializedName("tri") val sortCriteria: String? = null,
        @SerializedName("ordreTri") val sortOrder: String? = null,
        @SerializedName("filtres") val filters: Collection<ProductSearchFilterJson>? = null) {
}