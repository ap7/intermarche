package com.intermarche.moninter.data.network.loyalty.loyaltyRequest

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.data.network.loyalty.loyaltyRequest.ShareStickersRequestJson.ShareStickersBodyJson

@Keep
data class ShareStickersRequestJson(
    @SerializedName("header") val header: ShareStickersHeaderJson = ShareStickersHeaderJson(),
    @SerializedName("body") val body: ShareStickersBodyJson,
) {
    @Keep
    data class ShareStickersBodyJson(
        @SerializedName("senderCardNumber") val senderCardNumber: String,
        @SerializedName("recipientCardNumber") val recipientCardNumber: String,
        @SerializedName("stickersQty") val stickersQty: Int,
        @SerializedName("recipientOptIn") val recipientOptIn: Boolean,
    )

    @Keep
    data class ShareStickersHeaderJson(
        @SerializedName("loyaltyCode") val loyaltyCode: String = "IF",
        @SerializedName("language") val language: String = "FR",
        @SerializedName("channel") val channel: String = "WEB",
    )
}

internal fun createShareStickersRequest(
    senderCardNumber: String,
    recipientCardNumber: String,
    stickersQty: Int,
    recipientOptIn: Boolean,
) = ShareStickersRequestJson(
    body = ShareStickersBodyJson(
        senderCardNumber = senderCardNumber,
        recipientCardNumber = recipientCardNumber,
        stickersQty = stickersQty,
        recipientOptIn = recipientOptIn,
    ),
)
