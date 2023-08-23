package com.intermarche.moninter.data.network.loyalty

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class IssueLoyaltyCardResponseJson(
    @SerializedName("cardNumber") val cardNumber: String?,
)
