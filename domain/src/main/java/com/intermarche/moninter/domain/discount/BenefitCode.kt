package com.intermarche.moninter.domain.discount

import org.threeten.bp.ZonedDateTime

sealed class BenefitCode {
    data class DiscountBenefit(override val id: Int,
                               override val code: String,
                               override val startDate: ZonedDateTime?,
                               override val endDate: ZonedDateTime?,
                               override val label: String?,
                               override val minCartAmount: Double,
                               override val termsOfUse: TermsOfUse,
                               override val isImmediate: Boolean,
                               val deferredDiscountEndDate: ZonedDateTime?,
                               val discountAmount: Double,
                               val type: Type) : BenefitCode(), PaymentBenefit

    data class GiftBenefit(override val id: Int,
                           override val code: String,
                           override val startDate: ZonedDateTime?,
                           override val endDate: ZonedDateTime?,
                           override val label: String?,
                           override val minCartAmount: Double,
                           override val termsOfUse: TermsOfUse,
                           override val isImmediate: Boolean = false,
                           val description: String) : BenefitCode(), PaymentBenefit
}


interface PaymentBenefit {
    val id: Int
    val code: String
    val startDate: ZonedDateTime?
    val endDate: ZonedDateTime?
    val label: String?
    val minCartAmount: Double
    val termsOfUse: TermsOfUse
    val isImmediate: Boolean
}

data class TermsOfUse(
        val minAmount: Double? = null,
        val products: String? = null,
        val accessMode: AccessMode) {

    enum class AccessMode { ALL, SHIPPING, PICKUP, DRIVE, DRIVELIGHT, DRIVESOLO, DRIVE24 }
}

enum class Type { AMOUNT, PERCENTAGE }

class InvalidBenefitCodeException(val code: String, message: String) : Exception(message)