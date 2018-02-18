package com.intermarche.moninter.domain.product

import android.os.Parcelable
import kotlinx.android.parcel.Parcelize
import android.os.Parcel as androidParcel

interface Benefit : Parcelable {
    val discountedPrice: Double
        get() = 0.0

    val isDiscount: Boolean
        get() = false
}

interface Discount : Benefit {
    override val isDiscount: Boolean
        get() = true
}

@Parcelize
data class ImmediateReduction constructor(val type: Type,
                                          val value: Double,
                                          private val initialPrice: Double,
                                          private val discount: Double) : Discount {
    @Transient
    override val discountedPrice = initialPrice - discount

    enum class Type { AMOUNT, PERCENTAGE }
}
