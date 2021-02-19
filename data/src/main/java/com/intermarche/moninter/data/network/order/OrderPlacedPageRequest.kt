package com.intermarche.moninter.data.network.order

import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.cart.CatalogType
import com.intermarche.moninter.domain.cart.PreOrderStatus

data class OrderPlacedPageRequest (
    @SerializedName("catalogs") val catalogTypes : List<CatalogType>,
    @SerializedName("page") val page:Int,
    @SerializedName("size") val size :Int,
    @SerializedName("orderStatus") val orderStatus: List<String>?
)