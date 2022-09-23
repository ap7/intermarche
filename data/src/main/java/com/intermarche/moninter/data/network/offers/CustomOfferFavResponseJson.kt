package com.intermarche.moninter.data.network.offers

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class CustomOfferFavResponseJson(
    @SerializedName("updated") val updated: Boolean,
)
