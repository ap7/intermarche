package com.intermarche.moninter.domain.product

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import org.threeten.bp.ZonedDateTime

interface Benefit : Parcelable {

    val isDiscount: Boolean
        get() = false
}

interface Discount : Benefit {

    override val isDiscount: Boolean
        get() = true

    val amount: Double
}

@Parcelize
data class LoyaltyCardBenefit(val type: BenefitType,
                              val value: Double,
                              val amount: Double,
                              val expirationDate: ZonedDateTime) : Benefit

@Parcelize
data class ImmediateReduction constructor(val type: BenefitType,
                                          val value: Double,
                                          override val amount: Double,
                                          val expirationDate: ZonedDateTime) : Discount

enum class BenefitType { AMOUNT, PERCENTAGE }
