package com.intermarche.moninter.domain.bilanconso

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize

@Parcelize
data class BilanConsoSavings(
        val totalSavedAmount: Double,
        val loyaltyCardSpentAmount: Double?,
        val immediateDiscountAmount: Double,
        val loyaltyCardTotalAmount: Double,
        val loyaltyCardLimitedAmount: Double?,
        val loyaltyCardLimitedAmountEndDate: Long?,
        val loyaltyCardAmountCalculDate: Long) : Parcelable

