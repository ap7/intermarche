package com.intermarche.moninter.data.network.loyalty

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class LoyaltyWalletResponse(
    @SerializedName("redirectUrl") val redirectUrl: String,
    @SerializedName("saveUrl") val saveUrl: String,
)
