package com.intermarche.moninter.data.network.loyalty

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class LoyaltyActivationResponse(
    @SerializedName("code") val code: String,
    @SerializedName("message") val message: String,
)
