package com.intermarche.moninter.data.network.loyalty

import com.google.gson.annotations.SerializedName

data class LoyaltyWalletResponse(
    @SerializedName("redirectUrl") val redirectUrl: String,
    @SerializedName("saveUrl") val saveUrl: String
)
