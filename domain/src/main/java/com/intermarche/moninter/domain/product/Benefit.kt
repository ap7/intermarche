package com.intermarche.moninter.domain.product

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import org.threeten.bp.ZonedDateTime

interface Benefit : Parcelable {

    val isDiscount: Boolean
        get() = false

    val maxAllowedProductCount: Int?
        get() = null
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
                              private val maxAllowedCount: Int?,
                              val expirationDate: ZonedDateTime) : Benefit {
    override val maxAllowedProductCount: Int?
        get() = maxAllowedCount
}

// Réduction Immédiate
@Parcelize
data class ImmediateReduction(val type: BenefitType,
                              val value: Double,
                              val amount: Double,
                              private val maxAllowedCount: Int?,
                              val expirationDate: ZonedDateTime) : Discount {
    override val maxAllowedProductCount: Int?
        get() = maxAllowedCount

    @Transient
    override val unitAmount = amount
}

// Lot Virtuel Homogène
@Parcelize
data class BundleDiscount(val type: Type,
                          val value: Double,
                          val amount: Double,
                          val bundleSize: Int,
                          private val maxAllowedCount: Int?,
                          val expirationDate: ZonedDateTime) : Discount {

    override val maxAllowedProductCount: Int?
        get() = if (maxAllowedCount == null) null else maxAllowedCount * bundleSize

    enum class Type { AMOUNT, PERCENTAGE, UNIT }
}

enum class BenefitType { AMOUNT, PERCENTAGE }
