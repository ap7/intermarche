package com.intermarche.moninter.domain.bilanconso

import android.os.Parcelable
import com.intermarche.moninter.domain.score.SmartConsoPreferencesAnsweredValue
import kotlinx.android.parcel.Parcelize

@Parcelize
data class BilanConsoSavings(
        val totalSavedAmount: Double,
        val loyaltyCardSpentAmount: Double?,
        val immediateDiscountAmount: Double) : Parcelable

