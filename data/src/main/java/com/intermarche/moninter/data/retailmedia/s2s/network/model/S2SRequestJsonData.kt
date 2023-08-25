package com.intermarche.moninter.data.retailmedia.s2s.network.model

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.retailmedia.getDeviceBrandName
import com.intermarche.moninter.data.retailmedia.getDeviceModelName

@Keep
data class SearchAdsRequestJson(
    @SerializedName("placements")
    val placements: List<AdsPlacementJson>? = null,
    @SerializedName("query")
    val query: AdsQueryJson? = null,
    @SerializedName("device")
    val device: AdsDeviceJson? = null,
)

@Keep
data class AdsDeviceJson(
    @SerializedName("brand")
    val brand: String? = getDeviceBrandName(),
    @SerializedName("model")
    val model: String? = getDeviceModelName(),
    @SerializedName("os")
    val os: String? = "android",
    @SerializedName("ifa")
    val ifa: String? = null,
)

@Keep
data class AdsQueryJson(
    @SerializedName("keyword")
    val keyword: String? = null,
    @SerializedName("universeId")
    val universeId: String? = null,
    @SerializedName("departmentId")
    val departmentId: String? = null,
    @SerializedName("familyId")
    val familyId: String? = null,
    @SerializedName("filterId")
    val filterId: String? = null,
)

@Keep
data class AdsPlacementJson(
    @SerializedName("id")
    val id: String,
    @SerializedName("showShop")
    val showShop: Boolean = false,
)
