package com.intermarche.moninter.data.network.product.search

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.cart.Catalogue.MKP
import com.intermarche.moninter.data.network.cart.Catalogue.PDV

data class ProductSearchRequestJson(
        @SerializedName("keyword") val keyword: String?,
        @SerializedName("category") val category: Int?,
        @SerializedName("page") val page: Int,
        @SerializedName("size") val pageSize: Int?,
        @SerializedName("tri") val sortCriteria: String,
        @SerializedName("ordreTri") val sortOrder: String,
        @SerializedName("filtres") val filters: Collection<ProductSearchFilterJson>,
        @SerializedName("catalog") val catalog: List<String> = listOf(PDV.value, MKP.value))


