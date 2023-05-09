package com.intermarche.moninter.domain.advantages

import androidx.annotation.Keep

@Keep
data class BenefitsAdvantages(
    val loyaltyCardBalance: Int?,
    val savingsBalance: Double?,
    val voucherBalance: Double?,
    val voucher: Boolean,
    val discountCodes: Boolean,
    val operationSticker: Boolean,
    val personalizedOffers: Boolean,
)
