package com.intermarche.moninter.data.network.bilanconso

import androidx.annotation.Keep
import com.google.gson.annotations.SerializedName

@Keep
data class BilanConsoSavingsJson(
    @SerializedName("totalSavedAmount") val totalSavedAmount: Double,
    @SerializedName("loyaltyCardEarnedAmount") val loyaltyCardEarnedAmount: Double?,
    @SerializedName("immediateDiscountAmount") val immediateDiscountAmount: Double,
    @SerializedName("loyaltyCardTotalAmount") val loyaltyCardTotalAmount: Double,
    @SerializedName("loyaltyCardLimitedAmount") val loyaltyCardLimitedAmount: Double?,
    @SerializedName("loyaltyCardLimitedAmountEndDate") val loyaltyCardLimitedAmountEndDate: Long?,
    @SerializedName("loyaltyCardAmountCalculatedDate") val loyaltyCardAmountCalculDate: Long,
)
