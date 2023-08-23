package com.intermarche.moninter.data.network.loyalty.loyaltyRequest

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class IssueCardRequestJson(
    @SerializedName("loyaltyCardId") val cardNumber: String?,
    @SerializedName("termsOfServices") val tosJson: List<TosJson>?,
)

@Keep
data class TosJson(
    @SerializedName("code") val code: String,
    @SerializedName("versionId") val versionId: String,
    @SerializedName("agreementDate") val agreementDate: String,
)
