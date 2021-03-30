package com.intermarche.moninter.data.network.bilanconso

import com.google.gson.annotations.SerializedName

data class BilanConsoSavingsJson(
        @SerializedName("totalSavedAmount") val totalSavedAmount: Double,
        @SerializedName("loyaltyCardEarnedAmount") val loyaltyCardEarnedAmount: Double?,
        @SerializedName("immediateDiscountAmount") val immediateDiscountAmount: Double)



