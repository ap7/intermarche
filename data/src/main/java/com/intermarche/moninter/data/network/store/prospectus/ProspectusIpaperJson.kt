package com.intermarche.moninter.data.network.store.prospectus

import com.google.gson.annotations.SerializedName

data class ProspectusIpaperItemJson(
    @SerializedName("name") val title: String?,
    @SerializedName("id") val id: String?,
    @SerializedName("url") val url: String?,
    @SerializedName("frontCover") val cover: String?,
    @SerializedName("startDate") val startDate: String?,
    @SerializedName("endDate") val endDate: String?
)

data class ProspectusIpaperListJson(
    @SerializedName("prospectus") val items: List<ProspectusIpaperItemJson>? = emptyList()
)
