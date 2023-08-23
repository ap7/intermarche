package com.intermarche.moninter.data.network.store.prospectus

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class ProspectusIpaperItemJson(
    @SerializedName("name") val title: String?,
    @SerializedName("prospectusCode") val id: String?,
    @SerializedName("prospectusLink") val url: String?,
    @SerializedName("frontCover") val cover: String?,
    @SerializedName("startDate") val startDate: String?,
    @SerializedName("endDate") val endDate: String?,
)

@Keep
data class ProspectusIpaperListJson(
    @SerializedName("prospectus") val items: List<ProspectusIpaperItemJson>? = emptyList(),
)
