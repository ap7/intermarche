package com.intermarche.moninter.data.network.loyalty.loyaltyRequest

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class LoyaltyRequestJson(
    @SerializedName("header") val header: HeaderJsonContract,
    @SerializedName("identClient") val clientIdentification: ClientIdentificationContract,
)
