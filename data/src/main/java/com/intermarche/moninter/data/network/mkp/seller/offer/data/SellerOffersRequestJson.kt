package com.intermarche.moninter.data.network.mkp.seller.offer.data

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.search.ProductSearchFilterJson
import com.intermarche.moninter.data.network.product.search.toJson
import com.intermarche.moninter.domain.product.search.Query

@Keep
data class SellerOffersRequestJson(
    @SerializedName("page")
    val page: Int,
    @SerializedName("size")
    val pageSize: Int?,
    @SerializedName("tri")
    val sortCriteria: String,
    @SerializedName("ordreTri")
    val sortOrder: String,
    @SerializedName("filters")
    val filters: Collection<ProductSearchFilterJson>
)

fun Query.toSellerOffersRequestJson() = SellerOffersRequestJson(
    filters = filters.map { it.toJson() },
    sortCriteria = sortCriteria.toJson(),
    sortOrder = sortOrder.toJson(),
    page = pageIndex,
    pageSize = pageSize
)
