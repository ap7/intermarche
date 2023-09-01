package com.intermarche.moninter.domain.savings

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize

@Keep
@Parcelize
data class LoyaltySavings(
    val totalSavedAmount: Double,
    val loyaltyCardSpentAmount: Double?,
    val immediateDiscountAmount: Double,
    val loyaltyCardTotalAmount: Double,
    val loyaltyCardLimitedAmount: Double?,
    val loyaltyCardLimitedAmountEndDate: Long?,
    val loyaltyCardAmountCalculDate: Long,
) : Parcelable
