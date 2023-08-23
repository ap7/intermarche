package com.intermarche.moninter.data.network.mkp.seller.offer.data

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.product.search.ProductSearchFilterJson
import com.intermarche.moninter.data.network.product.search.toJson
import com.intermarche.moninter.domain.product.search.Query
import com.intermarche.moninter.domain.product.search.Query.SortCriteria.RELEVANCE

@Keep
data class SellerOffersRequestJson(
    @SerializedName("page")
    val page: Int,
    @SerializedName("size")
    val pageSize: Int?,
    @SerializedName("tri")
    val sortCriteria: String?,
    @SerializedName("ordreTri")
    val sortOrder: String?,
    @SerializedName("filters")
    val filters: Collection<ProductSearchFilterJson>,
)

fun Query.toSellerOffersRequestJson(): SellerOffersRequestJson {
    val formattedSortCriteria = sortCriteria.takeUnless { it == RELEVANCE }?.toJson()
    val formattedSortOrder = if (formattedSortCriteria != null) {
        sortOrder.toJson()
    } else {
        null
    }
    return SellerOffersRequestJson(
        filters = filters.map { it.toJson() },
        sortCriteria = formattedSortCriteria,
        sortOrder = formattedSortOrder,
        page = pageIndex,
        pageSize = pageSize,
    )
}
