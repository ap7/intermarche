package com.intermarche.moninter.domain.product

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import org.threeten.bp.ZonedDateTime

interface Benefit : Parcelable {
    val discountedPrice: Double
        get() = 0.0

    val isDiscount: Boolean
        get() = false
}

interface Discount : Benefit {
    override val isDiscount: Boolean
        get() = true

    val expirationDate: ZonedDateTime
}

@Parcelize
data class ImmediateReduction constructor(val type: Type,
                                          val value: Double,
                                          private val initialPrice: Double,
                                          private val discount: Double,
                                          override val expirationDate: ZonedDateTime) : Discount {
    @Transient
    override val discountedPrice = initialPrice - discount

    enum class Type { AMOUNT, PERCENTAGE }
}
