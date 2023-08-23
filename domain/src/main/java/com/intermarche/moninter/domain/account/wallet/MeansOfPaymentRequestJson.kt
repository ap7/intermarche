package com.intermarche.moninter.domain.account.wallet

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class MeansOfPaymentRequestJson(
    @SerializedName("lastName") val lastName: String,
    @SerializedName("firstName") val firstName: String,
    @SerializedName("storeId") val storeId: String,
    @SerializedName("walletId") val walletId: String,
)
