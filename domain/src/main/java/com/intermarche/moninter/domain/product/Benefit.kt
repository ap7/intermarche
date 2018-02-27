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

    val unitAmount: Double
        get() = 0.0
}

// Avantage Carte
@Parcelize
data class LoyaltyCardBenefit(val type: BenefitType,
                              val value: Double,
                              val amount: Double,
                              val expirationDate: ZonedDateTime) : Benefit

// Réduction Immédiate
@Parcelize
data class ImmediateReduction(val type: BenefitType,
                              val value: Double,
                              val amount: Double,
                              val expirationDate: ZonedDateTime) : Discount {
    @Transient
    override val unitAmount = amount
}

// Lot Virtuel Homogène
@Parcelize
data class BundleDiscount(val type: Type,
                          val value: Double,
                          val amount: Double,
                          val bundleSize: Int,
                          val expirationDate: ZonedDateTime) : Discount {
    enum class Type { AMOUNT, PERCENTAGE, UNIT }
}

enum class BenefitType { AMOUNT, PERCENTAGE }
