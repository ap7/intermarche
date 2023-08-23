package com.intermarche.moninter.data.network.product.recommendation

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class RecommendationRequestJson(
    @SerializedName("productIds") val productIds: List<String>,
    @SerializedName("scope") val scope: String,
    @SerializedName("scopePrediggo") val scopePrediggo: String,
    @SerializedName("excludeFromResponse") val excludeFromResponse: List<String>?,
    @SerializedName("userConsent") val userConsent: Boolean,
)
