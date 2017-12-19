package com.intermarche.moninter.data.network.product.search

import com.google.gson.annotations.SerializedName

class ProductSearchRequest(
        @SerializedName("tri") val sortCriteria: String,
        @SerializedName("ordreTri") val sortOrder: String,
        @SerializedName("filtres") val filters: Collection<ProductSearchFilterJson>) {
}