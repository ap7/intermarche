package com.intermarche.moninter.data.network.bilanconso

import com.google.gson.annotations.SerializedName

data class BilanConsoSavingsJson(
        @SerializedName("totalSavedAmount") val totalSavedAmount: Double,
        @SerializedName("loyaltyCardEarnedAmount") val loyaltyCardEarnedAmount: Double?,
        @SerializedName("immediateDiscountAmount") val immediateDiscountAmount: Double,
        @SerializedName("loyaltyCardTotalAmount") val loyaltyCardTotalAmount: Double,
        @SerializedName("loyaltyCardUnlimitedAmount") val loyaltyCardUnlimitedAmount: Double?,
        @SerializedName("loyaltyCardLimitedAmount") val loyaltyCardLimitedAmount: Double?,
        @SerializedName("loyaltyCardLimitedAmountEndDate") val loyaltyCardLimitedAmountEndDate: String?,
        @SerializedName("loyaltyCardAmountCalculDate") val loyaltyCardAmountCalculDate: String)



