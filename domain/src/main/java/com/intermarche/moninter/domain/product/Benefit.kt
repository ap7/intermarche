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
    val expirationDate: ZonedDateTime
}

@Parcelize
data class ImmediateReduction constructor(val type: Type,
                                          val value: Double,
                                          override val amount: Double,
                                          override val expirationDate: ZonedDateTime) : Discount {
    enum class Type { AMOUNT, PERCENTAGE }
}
