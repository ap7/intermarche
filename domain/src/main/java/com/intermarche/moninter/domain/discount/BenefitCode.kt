package com.intermarche.moninter.domain.discount

import android.os.Parcelable
import androidx.annotation.Keep
import kotlinx.parcelize.Parcelize
import org.threeten.bp.ZonedDateTime

@Keep
sealed class BenefitCode : PaymentBenefit {
    @Parcelize
    @Keep
    data class DiscountBenefit(
        override val code: String,
        override val startDate: ZonedDateTime?,
        override val endDate: ZonedDateTime?,
        override val label: String?,
        override val minCartAmount: Double,
        override val termsOfUse: TermsOfUse,
        override val isImmediate: Boolean,
        val deferredDiscountEndDate: ZonedDateTime?,
        val discountAmount: Double,
        val type: Type,
    ) : BenefitCode()

    @Parcelize
    @Keep
    data class GiftBenefit(
        override val code: String,
        override val startDate: ZonedDateTime?,
        override val endDate: ZonedDateTime?,
        override val label: String?,
        override val minCartAmount: Double,
        override val termsOfUse: TermsOfUse,
        override val isImmediate: Boolean = false,
        val description: String,
    ) : BenefitCode()
}

interface PaymentBenefit : Parcelable {
    val code: String
    val startDate: ZonedDateTime?
    val endDate: ZonedDateTime?
    val label: String?
    val minCartAmount: Double
    val termsOfUse: TermsOfUse
    val isImmediate: Boolean
}

@Parcelize
@Keep
data class TermsOfUse(
    val minAmount: Double? = null,
    val products: String? = null,
    val accessMode: AccessMode,
) : Parcelable {
    @Keep
    enum class AccessMode { ALL, SHIPPING, PICKUP, DRIVE, DRIVELIGHT, DRIVESOLO, DRIVE24 }
}

enum class Type { AMOUNT, PERCENTAGE }

class InvalidBenefitCodeException(val code: String, message: String) : Exception(message)
