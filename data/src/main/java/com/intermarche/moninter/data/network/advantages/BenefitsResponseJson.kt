package com.intermarche.moninter.data.network.advantages

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName
import com.intermarche.moninter.domain.advantages.BenefitsAdvantages

@Keep
data class BenefitsResponseJson(
    @SerializedName("loyaltyCardBalance") val loyaltyCardBalance: Int?,
    @SerializedName("savingsBalance") val savingsBalance: Double?,
    @SerializedName("voucherBalance") val voucherBalance: Double?,
    @SerializedName("voucher") val voucher: Boolean?,
    @SerializedName("discountCodes") val discountCodes: Boolean?,
    @SerializedName("operationSticker") val operationSticker: Boolean?,
    @SerializedName("personalizedOffers") val personalizedOffers: Boolean?,
)

fun BenefitsResponseJson.toDomain() =
    BenefitsAdvantages(
        loyaltyCardBalance,
        savingsBalance,
        voucherBalance,
        voucher ?: false,
        discountCodes ?: false,
        operationSticker ?: false,
        personalizedOffers ?: false,
    )
