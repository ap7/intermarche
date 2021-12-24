package com.intermarche.moninter.data.network.product.recommendation

import com.google.gson.annotations.SerializedName

class RecommendationRequestJson(
    @SerializedName("productIds") val productIds: List<String>,
    @SerializedName("scope") val scope: String,
    @SerializedName("userConsent") val userConsent: Boolean
)
